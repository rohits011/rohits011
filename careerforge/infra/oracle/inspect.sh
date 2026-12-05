#!/usr/bin/env bash
# CareerForge — Oracle VM inspection (READ-ONLY). Not needed with the Resource Manager stack (see docs/deploy.md).
# Run on the Oracle VM:   bash inspect.sh > careerforge-inspect.txt 2>&1
# It changes nothing on the server. Review the output before sharing it:
# it contains hostnames and IP addresses; redact anything you consider sensitive.
set -u

section() { printf '\n===== %s =====\n' "$1"; }
run() { printf '$ %s\n' "$*"; "$@" 2>&1 || echo "(command failed or not available)"; }

section "Timestamp"
date -u +"%Y-%m-%dT%H:%M:%SZ"

section "OS / kernel / architecture"
run cat /etc/os-release
run uname -a
run uname -m

section "CPU"
run nproc
run lscpu

section "Memory and swap"
run free -h
run swapon --show

section "Disks and filesystems"
run lsblk -o NAME,SIZE,TYPE,MOUNTPOINT,FSTYPE
run df -hT -x tmpfs -x devtmpfs -x overlay

section "Network interfaces and listening ports"
run ip -brief address
run ss -tulpn

section "Host firewall (Oracle images block 80/443 by default)"
if command -v iptables >/dev/null; then run sudo -n iptables -S; else echo "iptables not installed"; fi
if command -v ufw >/dev/null; then run sudo -n ufw status verbose; fi
if command -v firewall-cmd >/dev/null; then run sudo -n firewall-cmd --list-all; fi

section "Container runtime"
run docker --version
run docker compose version
run docker info --format '{{.ServerVersion}} {{.Architecture}} {{.MemTotal}}'

section "Load and uptime"
run uptime
run cat /proc/pressure/memory

section "Installed runtimes (informational)"
run java -version
run psql --version
run nginx -v

section "OCI instance metadata (shape, region, AD) — no secrets"
run curl -s -m 3 -H "Authorization: Bearer Oracle" http://169.254.169.254/opc/v2/instance/ \
  | grep -E '"(shape|region|availabilityDomain|faultDomain|canonicalRegionName)"'
run curl -s -m 3 -H "Authorization: Bearer Oracle" http://169.254.169.254/opc/v2/instance/shapeConfig

section "OCI tenancy limits (needs OCI CLI configured; skipped otherwise)"
if command -v oci >/dev/null; then
  TENANCY_OCID="${TENANCY_OCID:-}"
  if [ -z "$TENANCY_OCID" ]; then
    echo "Set TENANCY_OCID=ocid1.tenancy... and re-run to include limits."
  else
    run oci limits value list --compartment-id "$TENANCY_OCID" --service-name compute --all \
      --query "data[?contains(name,'a1') || contains(name,'micro') || contains(name,'standard-a1')]" --output table
    for AD in $(oci iam availability-domain list --compartment-id "$TENANCY_OCID" --query 'data[].name' --raw-output 2>/dev/null | tr -d '[]",'); do
      echo "--- $AD"
      run oci limits resource-availability get --compartment-id "$TENANCY_OCID" --service-name compute \
        --limit-name standard-a1-core-count --availability-domain "$AD"
      run oci limits resource-availability get --compartment-id "$TENANCY_OCID" --service-name compute \
        --limit-name standard-a1-memory-count --availability-domain "$AD"
    done
    run oci limits value list --compartment-id "$TENANCY_OCID" --service-name block-storage --all --output table
  fi
else
  echo "OCI CLI not installed. Alternatively, copy from the console: Governance → Limits, Quotas and Usage"
  echo "(service Compute: 'Standard.A1 cores/memory' and 'VM.Standard.E2.1.Micro'; service Block Storage)."
fi

section "Account type (answer manually)"
echo "Is this tenancy Always Free only, or upgraded to Pay As You Go? (Console → Billing → Upgrade and Manage Payment)"
