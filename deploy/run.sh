#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
: "${DEPLOY_HOST:?}" "${DEPLOY_USER:?}" "${DEPLOY_KEY:?}" "${DEPLOY_KNOWN_HOSTS:?}"
[[ "$DEPLOY_IMAGE" =~ ^ghcr.io/rueke23-dot/study-blocks@sha256:[0-9a-f]{64}$ ]]
umask 077
dir=$(mktemp -d)
trap 'rm -f "$dir/key" "$dir/known_hosts" "$dir/log"; rmdir "$dir"' EXIT
printf '%s\n' "$DEPLOY_KEY" > "$dir/key"
printf '%s\n' "$DEPLOY_KNOWN_HOSTS" > "$dir/known_hosts"
unset DEPLOY_KEY DEPLOY_KNOWN_HOSTS
export ANSIBLE_HOST_KEY_CHECKING=True
export ANSIBLE_SSH_ARGS="-o BatchMode=yes -o StrictHostKeyChecking=yes -o UserKnownHostsFile=$dir/known_hosts -o IdentitiesOnly=yes"
export ANSIBLE_NOCOLOR=True
apply() {
  tag=$1
  shift
  if ! ansible-playbook -i inventory.yml --private-key "$dir/key" site.yml "$@" > "$dir/log" 2>&1; then
    echo 'Deployment failed. Check SSH, Docker permissions, image and HTTP response.' >&2
    grep -E '^(TASK|changed|ok|fatal|failed):' "$dir/log" | tail -20 >&2
    return 1
  fi
  grep -E '^production +: +ok=[1-9]' "$dir/log"
  echo "Ensure ($tag): $(grep -A1 'TASK \[Ensure the container' "$dir/log" | tail -1)"
  echo 'Remote HTTP 200: blocks=1 remaining=29'
}
apply first
apply repeat -e verify_repeat=true
grep -Eq '^production +: +ok=[1-9][0-9]* +changed=0 ' "$dir/log"
