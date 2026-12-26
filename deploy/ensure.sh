#!/usr/bin/env bash
# Idempotent runner: leaves the container untouched when it already runs DEPLOY_IMAGE.
set -e
cur=$(docker inspect -f '{{.Config.Image}}' study-blocks-api 2>/dev/null || true)
run=$(docker inspect -f '{{.State.Running}}' study-blocks-api 2>/dev/null || echo false)
if test "$cur" = "$DEPLOY_IMAGE" && test "$run" = true; then
  echo unchanged
else
  docker rm -f study-blocks-api >/dev/null 2>&1 || true
  docker run -d --name study-blocks-api --restart unless-stopped \
    -p 127.0.0.1:8080:8080 "$DEPLOY_IMAGE" >/dev/null
  echo changed
fi
