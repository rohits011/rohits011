# Deployment

Two supported topologies. Both serve the web app from **Firebase Hosting** and use **Firebase Auth**; they
differ in where the API and the database run.

| | Plan A (primary) | Plan B |
|---|---|---|
| API | Docker container on an Oracle Cloud Always Free VM, behind nginx (TLS) | Google Cloud Run, same image |
| Database | PostgreSQL 17 container on the same VM | Neon Postgres (or Cloud SQL) |
| API origin | Separate host, e.g. `https://api.example.com` (CORS) | Same origin: Hosting rewrites `/api/**` to Cloud Run |
| Billing account | Not needed | Needed (Blaze plan for the Hosting → Cloud Run rewrite) |

Costs, quotas and the reasoning behind the two plans are in
[07-infrastructure-deployment-cost.md](07-infrastructure-deployment-cost.md).

## What has been verified

Read this before relying on any step below.

| Verified locally (in a container sandbox) | Not yet exercised on real infrastructure |
|---|---|
| Image build (`linux/amd64`); non-root user, read-only root filesystem, `/tmp` tmpfs | An `arm64` build and a run on an Ampere VM |
| `compose.yml` stack: PostgreSQL + API + nginx with a self-signed certificate; secrets as config-tree files (with and without trailing newlines) | Let's Encrypt issuance and renewal with a real domain |
| Browser smoke test across the full chain: Hosting emulator (production build, real CSP) → nginx TLS → API container → PostgreSQL | Oracle VCN security list and host firewall rules |
| nginx: HTTP/2, 301 redirect, TLS 1.1 refused, 413 above 6 MB, `/actuator/*` other than health → 404, CORS preflight accepted only from the configured origin | A real Firebase project: Google sign-in pop-up, real verification e-mails, `firebase deploy` |
| The `prod` profile refuses the Auth-emulator switch, static test keys and private-network AI endpoints | Pushing to GHCR / Artifact Registry |
| `prepare-hosting.mjs` output: `config.json`, CSP additions, Cloud Run rewrite, input validation | Cloud Run, Neon, and the Hosting → Cloud Run rewrite |
| Memory at idle after the smoke test: API ≈ 350–380 MiB, PostgreSQL ≈ 45 MiB, nginx ≈ 7 MiB | Backups and a restore drill (Phase 5) |
| `bootstrap.sh` syntax, and its firewall-rules edit on a copy of Oracle's default rules file | The Resource Manager stack (Terraform was not available here to validate it) and a full `bootstrap.sh` run on a real VM |

## 1. Firebase project (both plans)

1. Create a Firebase project and add a **Web app**. Copy its config (`apiKey`, `authDomain`, `projectId`,
   `appId`; these values are public by design).
2. **Authentication → Sign-in method:** enable **Email/Password** and **Google**.
3. **Authentication → Settings → Authorized domains:** `<project>.web.app` and `<project>.firebaseapp.com` are
   present by default. Add any custom domain you serve the app from.
4. Do not enable Firestore or Storage; the app does not use them. If they are enabled, deploy the deny-all rules
   in `firebase/` with `firebase deploy --only firestore:rules,storage`.
5. Copy `firebase/.firebaserc.example` to `.firebaserc` (in `careerforge/`) and set the project id.

The API needs only the project id (`CF_FIREBASE_PROJECT_ID`). It verifies ID tokens against Google's public keys
and needs no service-account credentials.

## 2. The API image

The image is built from `backend/` with `infra/docker/Dockerfile` (multi-stage; JRE 21, uid 10001, layered jar,
health check on `/actuator/health/readiness`, `SPRING_PROFILES_ACTIVE=prod`). CI builds it on every push but does
not publish it.

**Option 1: build on the VM** (simplest for Plan A; no registry):

```bash
git clone https://github.com/<owner>/<repo>.git && cd <repo>/careerforge
docker build -f infra/docker/Dockerfile -t careerforge-api:$(git rev-parse --short HEAD) backend
```

**Option 2: publish a multi-arch image to GHCR** (from any machine with Docker Buildx):

```bash
docker run --privileged --rm tonistiigi/binfmt --install arm64     # once, on an amd64 machine
docker buildx create --use --name careerforge
echo "$GHCR_TOKEN" | docker login ghcr.io -u <github-user> --password-stdin   # token with write:packages
docker buildx build --platform linux/amd64,linux/arm64 -f infra/docker/Dockerfile \
  -t ghcr.io/<owner>/careerforge-api:<tag> --push backend
```

Pin a specific tag (the commit hash) in production instead of `latest`, so a deploy is repeatable and a rollback is
a one-line change.

## 3. Plan A: Oracle Cloud VM

### 3.0 Automated setup (recommended)

`infra/oracle/careerforge-stack.zip` is an OCI **Resource Manager** stack (Terraform, sources in
`infra/oracle/stack/`). Oracle runs it inside your own account, so no API keys leave Oracle. It creates:

- a VCN with a public subnet, with ports 22, 80 and 443 open;
- one Ampere A1 Ubuntu 24.04 server (1 OCPU, 6 GB and a 50 GB disk by default).

On first boot the server clones this repository and runs `infra/oracle/bootstrap.sh`, which does sections 3.1–3.5
for you:

- OS updates, SSH hardening, fail2ban, automatic security updates and swap;
- opens the host firewall and installs Docker;
- generates the secrets on the server, so they never leave it;
- builds the API image on the server;
- retries every 5 minutes until your domain points at the server, then gets the certificate and starts the stack;
- schedules certificate renewal.

1. Switch the Oracle console to your **home region**; Always Free resources exist only there. Then open
   **Resource Manager → Stacks → Create stack** (<https://cloud.oracle.com/resourcemanager/stacks/create>). Choose
   **My configuration → .zip file**, upload `careerforge-stack.zip`, and click Next.
2. Fill in your SSH public key, the API host name (e.g. `api.example.com`), an e-mail address for Let's Encrypt and
   the Firebase project ID. The defaults are fine for the rest. Tick **Run apply** and click Create.
3. When the job succeeds, its **Outputs** show the server's IP. Create a DNS **A record** for the API host name
   pointing at that IP.
4. Wait 15–25 minutes for the first boot (packages, Docker, image build). The server then picks up DNS within
   5 minutes of it resolving. Follow along with `ssh ubuntu@<ip> sudo tail -f /var/log/careerforge-bootstrap.log`.
   It is done when `https://<api-host>/actuator/health` returns `{"status":"UP"}`.

Later deploys: `ssh ubuntu@<ip> sudo careerforge-update` pulls the configured branch, rebuilds and restarts. Settings
live in `/etc/careerforge/stack.env` on the server; after editing it, run `sudo bash
/opt/careerforge/src/careerforge/infra/oracle/bootstrap.sh`. Changing the stack's variables later does not touch
the running server (the instance ignores metadata changes, so it is never re-created and the database is never lost).
The boot volume is preserved even if the instance is terminated.

If **Apply** fails with *Out of host capacity*, A1 capacity in that availability domain is exhausted. Pick another
availability domain in the stack's variables (Edit stack) or retry later.

After changing anything in `infra/oracle/stack/`, rebuild the zip with `python3 infra/oracle/package-stack.py`.

### 3.1 The VM

- Shape: **VM.Standard.A1.Flex** (Ampere, `arm64`) with at least 1 OCPU and 6 GB RAM. The 1 GB E2.1.Micro is too
  small for the API and PostgreSQL together.
- Image: Ubuntu 24.04. Before installing anything, `infra/oracle/inspect.sh` (read-only) reports the OS,
  architecture, memory, disks, firewall and Docker versions.
- Basic hardening: SSH keys only (`PasswordAuthentication no`, `PermitRootLogin no`), `unattended-upgrades`,
  `fail2ban`.
- Install Docker Engine and the Compose plugin from Docker's apt repository
  (<https://docs.docker.com/engine/install/ubuntu/>). Limit container log size in `/etc/docker/daemon.json`, then
  restart Docker:

  ```json
  { "log-driver": "json-file", "log-opts": { "max-size": "10m", "max-file": "3" } }
  ```

### 3.2 Network

Oracle blocks inbound traffic in **two** places, and both need ports 80 and 443 open:

1. **VCN security list** (or network security group) of the instance's subnet: add stateful ingress rules for TCP
   80 and 443 from `0.0.0.0/0`.
2. **Host firewall.** Oracle's Ubuntu images ship iptables rules that end in a `REJECT`. Insert the new rules
   **before** that line:

   ```bash
   sudo iptables -L INPUT --line-numbers            # find the REJECT rule's number, e.g. 5
   sudo iptables -I INPUT 5 -p tcp -m state --state NEW --dport 80 -j ACCEPT
   sudo iptables -I INPUT 5 -p tcp -m state --state NEW --dport 443 -j ACCEPT
   sudo netfilter-persistent save
   ```

Create a DNS **A record** for the API host (for example `api.example.com`) pointing at the VM's public IP.

### 3.3 Files on the VM

```text
/opt/careerforge/
├── compose.yml                          ← infra/docker/compose.yml
├── .env                                 ← non-secret settings
├── nginx/careerforge.conf.template      ← infra/nginx/careerforge.conf.template
└── secrets/                             ← 0700, owned by root
    ├── db_password                      ← 0444, no trailing newline
    └── key_encryption_key               ← 0444, no trailing newline
```

```bash
sudo install -d -m 0755 /opt/careerforge /opt/careerforge/nginx
sudo install -d -m 0700 /opt/careerforge/secrets
sudo cp infra/docker/compose.yml /opt/careerforge/
sudo cp infra/nginx/careerforge.conf.template /opt/careerforge/nginx/
openssl rand -hex 24      | tr -d '\n' | sudo tee /opt/careerforge/secrets/db_password >/dev/null
openssl rand -base64 32   | tr -d '\n' | sudo tee /opt/careerforge/secrets/key_encryption_key >/dev/null
sudo chmod 0444 /opt/careerforge/secrets/*
```

The secret files are readable inside the containers (PostgreSQL and the API run as different non-root users), and
the 0700 directory keeps other users on the host out.

- `key_encryption_key` encrypts users' own AI provider keys at rest. **Back it up separately from database
  backups.** If it is lost, stored keys can no longer be decrypted and users have to enter them again; if it leaks
  together with a database dump, those keys are exposed.
- `db_password` is applied only when PostgreSQL initialises an empty data volume. To change it later, run
  `ALTER USER careerforge PASSWORD '…'` in the database, then replace the file.

`/opt/careerforge/.env`:

```bash
CF_API_IMAGE=ghcr.io/<owner>/careerforge-api:<tag>      # or careerforge-api:<hash> if built on the VM
API_DOMAIN=api.example.com
CF_FIREBASE_PROJECT_ID=<project-id>
CF_CORS_ORIGINS=https://<project-id>.web.app,https://<project-id>.firebaseapp.com
```

`CF_CORS_ORIGINS` must list every origin the web app is loaded from, custom domains included. If the GHCR package is
private, run `docker login ghcr.io` on the VM with a token that has `read:packages`.

### 3.4 First start

nginx needs a certificate before it can start, so request the first one with certbot's own web server while nothing
else listens on port 80:

```bash
cd /opt/careerforge
docker compose run --rm -p 80:80 certbot certonly --standalone \
  -d api.example.com -m you@example.com --agree-tos --no-eff-email
docker compose up -d
docker compose ps                                   # all three services healthy
curl -fsS https://api.example.com/actuator/health   # {"status":"UP",...}
```

Flyway creates the schema on the API's first start.

### 3.5 Certificate renewal

From then on nginx serves the ACME challenge directory, so renewals use the webroot method (certbot records the
new method for later renewals). Run twice a day, for example from root's crontab:

```cron
17 3,15 * * * cd /opt/careerforge && docker compose run --rm certbot renew --webroot -w /var/www/certbot --quiet && docker compose exec nginx nginx -s reload
```

### 3.6 Updates and rollback

```bash
cd /opt/careerforge
sed -i 's|^CF_API_IMAGE=.*|CF_API_IMAGE=ghcr.io/<owner>/careerforge-api:<new-tag>|' .env
docker compose pull api && docker compose up -d api
docker compose logs -f api
```

The single API instance restarts, which interrupts traffic for roughly 10–20 seconds. Migrations run on start and are
forward-only: rolling back to an older image works only if the newer release added no migration. Background jobs
that were running are requeued automatically after 10 minutes.

### 3.7 Backups (interim)

Automated encrypted backups and a tested restore procedure are Phase 5 work. Until then, take manual dumps and store
them encrypted (they contain personal data):

```bash
docker compose exec -T db pg_dump -U careerforge -Fc careerforge > careerforge-$(date +%F).dump
```

## 4. Web app on Firebase Hosting

```bash
cd web && npm ci && npm run build && cd ..
CF_FIREBASE_CONFIG='{"apiKey":"…","authDomain":"<project>.firebaseapp.com","projectId":"<project>","appId":"…"}' \
CF_API_ORIGIN=https://api.example.com \
  node scripts/prepare-hosting.mjs
firebase deploy --only hosting --config firebase.deploy.json
```

`prepare-hosting.mjs` writes the runtime `config.json` into the build and generates `firebase.deploy.json` from
`firebase.json`, adding the API origin to the CSP `connect-src` and the auth domain to `frame-src`. The same build
works in every environment; only `config.json` differs. `config.json` and `index.html` are served with `no-cache`, and
hashed bundles are cached as immutable.

## 5. Plan B: Cloud Run with Neon

Use this when no VM is available. It needs a billing account; set a budget alert first.

**Database.** Create a Neon project and use the **direct** (not pooled) connection string, because Flyway needs
session-level features. Keep the pool small and let idle connections close, so Neon can suspend:

```text
CF_DB_URL=jdbc:postgresql://<host>/<database>?sslmode=require
SPRING_DATASOURCE_HIKARI_MAXIMUM_POOL_SIZE=4
SPRING_DATASOURCE_HIKARI_MINIMUM_IDLE=0
```

**Image.** Cloud Run pulls from Artifact Registry. Push an `amd64` image there (section 2, with
`--platform linux/amd64` and a `<region>-docker.pkg.dev/<project>/<repo>/careerforge-api:<tag>` name).

**Secrets.** Store `CF_DB_PASSWORD` and `CF_KEY_ENCRYPTION_KEY` in Secret Manager and give the service's runtime
service account `roles/secretmanager.secretAccessor`.

```bash
gcloud run deploy careerforge-api \
  --image <region>-docker.pkg.dev/<project>/<repo>/careerforge-api:<tag> \
  --region <region> --allow-unauthenticated \
  --cpu 1 --memory 1Gi --concurrency 20 --min-instances 0 --max-instances 2 \
  --no-cpu-throttling \
  --set-env-vars CF_DB_URL='jdbc:postgresql://<host>/<database>?sslmode=require',CF_DB_USER=<user>,CF_FIREBASE_PROJECT_ID=<project>,SPRING_DATASOURCE_HIKARI_MAXIMUM_POOL_SIZE=4,SPRING_DATASOURCE_HIKARI_MINIMUM_IDLE=0 \
  --set-secrets CF_DB_PASSWORD=cf-db-password:latest,CF_KEY_ENCRYPTION_KEY=cf-kek:latest
```

- `--allow-unauthenticated` lets Firebase Hosting reach the service. The API authenticates every request itself.
- `--no-cpu-throttling` (instance-based billing): AI work runs in the background job worker inside the API process.
  With request-based billing, Cloud Run throttles the CPU between requests and queued jobs would stall. Instances
  still scale to zero when idle, and jobs left behind by a stopped instance are requeued after 10 minutes.
- `--max-instances 2` caps cost. There is no nginx in this plan, so request limits come from the API's own per-user
  limits only.

**Hosting.** Same as section 4, but route `/api/**` to the service instead of using a separate API origin:

```bash
CF_FIREBASE_CONFIG='{…}' CF_RUN_SERVICE=careerforge-api CF_RUN_REGION=<region> node scripts/prepare-hosting.mjs
firebase deploy --only hosting --config firebase.deploy.json
```

The service must be in the same Google Cloud project as Hosting. Requests through the rewrite time out after
60 seconds. Imports and exports finish well within that, and AI work runs asynchronously.

## 6. Before opening to users

- [ ] `CF_KEY_ENCRYPTION_KEY` backed up somewhere other than the database backups.
- [ ] Billing budget alert (Plan B) and a Cloud Run max-instances cap.
- [ ] Only the Hosting origins in `CF_CORS_ORIGINS` (Plan A).
- [ ] `CF_API_DOCS` / `CF_SWAGGER_UI` left unset (they default to off).
- [ ] `SPRING_PROFILES_ACTIVE=prod` (the image default). Under `prod` the API refuses to start with the Auth-emulator
      switch, static test keys or private-network AI endpoints enabled.
- [ ] Sign-up, e-mail verification, Google sign-in, import, generate, export and account deletion tried once by
      hand against the real deployment.
