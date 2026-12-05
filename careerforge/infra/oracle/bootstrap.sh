#!/usr/bin/env bash
# CareerForge — set up (or update) the API server on an Oracle Cloud Ubuntu 24.04 VM.
#
# Runs as root. Safe to run again: every step checks what is already done. Settings come from
# /etc/careerforge/stack.env (written by the Resource Manager stack's first-boot script, or by hand):
#   CF_REPO_URL  CF_GIT_REF  API_DOMAIN  LETSENCRYPT_EMAIL  CF_FIREBASE_PROJECT_ID  CF_CORS_ORIGINS
#
# What it does:
#   1. OS updates, SSH hardening, automatic security updates, fail2ban, 2 GB swap
#   2. Opens ports 80/443 in the host firewall (Oracle images reject everything except SSH)
#   3. Installs Docker Engine and the Compose plugin from Docker's repository
#   4. Lays out /opt/careerforge, generates the database password and encryption key on the server (once)
#   5. Builds the API image on the server from the checked-out source
#   6. Installs `careerforge-start` (certificate + start) on a 5-minute timer until DNS points here and the stack is
#      up, certificate renewal, and `careerforge-update` (pull the configured branch and redeploy)
# Progress: /var/log/careerforge-bootstrap.log and `journalctl -u careerforge-start`.
set -euo pipefail
umask 022

[ "$(id -u)" = 0 ] || { echo "bootstrap.sh must run as root (sudo)" >&2; exit 1; }
CONF=/etc/careerforge/stack.env
[ -r "$CONF" ] || { echo "missing $CONF" >&2; exit 1; }
# shellcheck disable=SC1090
. "$CONF"
for v in CF_REPO_URL CF_GIT_REF API_DOMAIN LETSENCRYPT_EMAIL CF_FIREBASE_PROJECT_ID CF_CORS_ORIGINS; do
  [ -n "${!v:-}" ] || { echo "$v is not set in $CONF" >&2; exit 1; }
done

APP=/opt/careerforge
SRC=$APP/src/careerforge
export DEBIAN_FRONTEND=noninteractive
APT=(apt-get -o DPkg::Lock::Timeout=900 -o Dpkg::Options::=--force-confdef -o Dpkg::Options::=--force-confold -y -q)
log() { echo "$(date -u +%FT%TZ) bootstrap: $*"; }

[ -f "$SRC/infra/docker/compose.yml" ] || { echo "source checkout not found at $SRC" >&2; exit 1; }

# ---------------------------------------------------------------- 1. base system
log "updating packages"
"${APT[@]}" update
if [ ! -f /var/lib/careerforge/first-upgrade-done ]; then # later updates come from unattended-upgrades
  "${APT[@]}" upgrade
  install -d -m 0755 /var/lib/careerforge && touch /var/lib/careerforge/first-upgrade-done
fi
"${APT[@]}" install ca-certificates curl git openssl unattended-upgrades fail2ban iptables-persistent

log "hardening SSH"
cat > /etc/ssh/sshd_config.d/60-careerforge.conf <<'EOF'
PasswordAuthentication no
KbdInteractiveAuthentication no
PermitRootLogin no
EOF
sshd -t
systemctl try-reload-or-restart ssh || true
systemctl enable --now unattended-upgrades fail2ban >/dev/null 2>&1 || true

if ! swapon --show=NAME --noheadings | grep -qx /swapfile; then
  log "adding 2 GB swap"
  [ -f /swapfile ] || { fallocate -l 2G /swapfile; chmod 600 /swapfile; mkswap /swapfile >/dev/null; }
  swapon /swapfile
  grep -q '^/swapfile ' /etc/fstab || echo '/swapfile none swap sw 0 0' >> /etc/fstab
fi

# ---------------------------------------------------------------- 2. host firewall
# Oracle's Ubuntu images end the INPUT chain with a REJECT rule. Insert 80/443 before it, both live and in the saved
# rules file (edited directly, so Docker's own rules are never saved into it).
open_port() {
  local port=$1 line
  if ! iptables -C INPUT -p tcp -m state --state NEW -m tcp --dport "$port" -j ACCEPT 2>/dev/null; then
    line=$(iptables -L INPUT --line-numbers -n | awk '$2 == "REJECT" { print $1; exit }')
    if [ -n "$line" ]; then
      iptables -I INPUT "$line" -p tcp -m state --state NEW -m tcp --dport "$port" -j ACCEPT
      log "opened port $port"
    fi
  fi
}
persist_ports() {
  local rules=${1:-/etc/iptables/rules.v4} tmp
  [ -f "$rules" ] || return 0
  grep -q -- '--dport 443 -j ACCEPT' "$rules" && return 0
  grep -q '^-A INPUT -j REJECT' "$rules" || return 0
  tmp=$(mktemp)
  awk '/^-A INPUT -j REJECT/ && !done {
         print "-A INPUT -p tcp -m state --state NEW -m tcp --dport 80 -j ACCEPT"
         print "-A INPUT -p tcp -m state --state NEW -m tcp --dport 443 -j ACCEPT"
         done = 1 }
       { print }' "$rules" > "$tmp"
  cat "$tmp" > "$rules"
  rm -f "$tmp"
}
open_port 80
open_port 443
persist_ports

# ---------------------------------------------------------------- 3. Docker
if ! command -v docker >/dev/null || ! docker compose version >/dev/null 2>&1; then
  log "installing Docker"
  install -m 0755 -d /etc/apt/keyrings
  curl -fsSL https://download.docker.com/linux/ubuntu/gpg -o /etc/apt/keyrings/docker.asc
  chmod a+r /etc/apt/keyrings/docker.asc
  # shellcheck disable=SC1091
  codename=$(. /etc/os-release && echo "$VERSION_CODENAME")
  echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.asc] https://download.docker.com/linux/ubuntu $codename stable" \
    > /etc/apt/sources.list.d/docker.list
  "${APT[@]}" update
  "${APT[@]}" install docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
fi
if [ ! -f /etc/docker/daemon.json ]; then
  echo '{ "log-driver": "json-file", "log-opts": { "max-size": "10m", "max-file": "3" } }' > /etc/docker/daemon.json
  systemctl restart docker
fi
systemctl enable --now docker >/dev/null

# ---------------------------------------------------------------- 4. layout and secrets
log "writing $APP"
install -d -m 0755 "$APP" "$APP/nginx"
install -d -m 0700 "$APP/secrets"
install -m 0644 "$SRC/infra/docker/compose.yml" "$APP/compose.yml"
install -m 0644 "$SRC/infra/nginx/careerforge.conf.template" "$APP/nginx/careerforge.conf.template"
new_secret() { # name, generator command; never overwrites an existing secret
  local f="$APP/secrets/$1"
  if [ ! -s "$f" ]; then
    eval "$2" | tr -d '\n' > "$f"
    log "generated secret $1"
  fi
  chmod 0444 "$f"
}
new_secret db_password 'openssl rand -hex 24'
new_secret key_encryption_key 'openssl rand -base64 32'

# ---------------------------------------------------------------- 5. API image
REV=$(git -C "$APP/src" rev-parse --short=12 HEAD)
IMAGE="careerforge-api:$REV"
if ! docker image inspect "$IMAGE" >/dev/null 2>&1; then
  log "building $IMAGE (several minutes on a small VM)"
  docker build -q -f "$SRC/infra/docker/Dockerfile" -t "$IMAGE" "$SRC/backend" >/dev/null
fi

umask 077
cat > "$APP/.env" <<EOF
CF_API_IMAGE=$IMAGE
API_DOMAIN=$API_DOMAIN
CF_FIREBASE_PROJECT_ID=$CF_FIREBASE_PROJECT_ID
CF_CORS_ORIGINS=$CF_CORS_ORIGINS
EOF
umask 022

# ---------------------------------------------------------------- 6. start, renew, update
cat > /usr/local/sbin/careerforge-start <<'EOF'
#!/usr/bin/env bash
# Gets the first certificate once DNS for API_DOMAIN reaches this server, then starts (or refreshes) the stack.
set -euo pipefail
. /etc/careerforge/stack.env
cd /opt/careerforge
if [ ! -s "/etc/letsencrypt/live/$API_DOMAIN/fullchain.pem" ]; then
  # A staging dry run proves DNS and ports without spending production rate limits.
  if ! docker compose run --rm -p 80:80 certbot certonly --standalone --dry-run --non-interactive \
       -d "$API_DOMAIN" -m "$LETSENCRYPT_EMAIL" --agree-tos --no-eff-email >/tmp/careerforge-dryrun.log 2>&1; then
    echo "Waiting: $API_DOMAIN does not reach this server on port 80 yet (DNS A record?). Retrying in 5 minutes."
    tail -n 5 /tmp/careerforge-dryrun.log
    exit 0
  fi
  docker compose run --rm -p 80:80 certbot certonly --standalone --non-interactive \
    -d "$API_DOMAIN" -m "$LETSENCRYPT_EMAIL" --agree-tos --no-eff-email
fi
docker compose up -d --remove-orphans
echo "CareerForge is starting: https://$API_DOMAIN/actuator/health"
systemctl disable --now careerforge-start.timer >/dev/null 2>&1 || true
EOF

cat > /usr/local/sbin/careerforge-update <<'EOF'
#!/usr/bin/env bash
# Pulls the configured branch (CF_GIT_REF in /etc/careerforge/stack.env) and redeploys.
set -euo pipefail
. /etc/careerforge/stack.env
git -C /opt/careerforge/src fetch -q --depth 1 origin "$CF_GIT_REF"
git -C /opt/careerforge/src checkout -q --force FETCH_HEAD
exec bash /opt/careerforge/src/careerforge/infra/oracle/bootstrap.sh
EOF
chmod 0755 /usr/local/sbin/careerforge-start /usr/local/sbin/careerforge-update

cat > /etc/systemd/system/careerforge-start.service <<'EOF'
[Unit]
Description=CareerForge: obtain the first certificate and start the stack
After=docker.service network-online.target
Wants=network-online.target
Requires=docker.service

[Service]
Type=oneshot
ExecStart=/usr/local/sbin/careerforge-start
EOF
cat > /etc/systemd/system/careerforge-start.timer <<'EOF'
[Unit]
Description=CareerForge: retry start until DNS points here

[Timer]
OnActiveSec=10s
OnUnitActiveSec=5min

[Install]
WantedBy=timers.target
EOF

cat > /etc/cron.d/careerforge-renew <<'EOF'
# Let's Encrypt renewal (webroot served by nginx), twice a day
17 3,15 * * * root cd /opt/careerforge && docker compose run --rm certbot renew --webroot -w /var/www/certbot --quiet && docker compose exec -T nginx nginx -s reload >/dev/null 2>&1
EOF
chmod 0644 /etc/cron.d/careerforge-renew
systemctl daemon-reload

if [ -s "/etc/letsencrypt/live/$API_DOMAIN/fullchain.pem" ]; then
  log "certificate present; starting the stack"
  /usr/local/sbin/careerforge-start
else
  log "waiting for DNS: create an A record for $API_DOMAIN pointing at this server's public IP"
  systemctl enable --now careerforge-start.timer >/dev/null
fi

# Old API images from earlier deploys (keeps the running one).
docker image ls --format '{{.Repository}}:{{.Tag}}' | grep '^careerforge-api:' | grep -vx "$IMAGE" \
  | xargs -r docker image rm >/dev/null 2>&1 || true
log "done"
