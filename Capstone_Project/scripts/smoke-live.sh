#!/usr/bin/env bash
# Read-only API checks using a short-lived token from the project's own auth service.
set -euo pipefail
: "${PAYROLL_ACCESS_TOKEN:?export test user JWT locally}"
base=${API_BASE:-http://localhost:8080/api}
unauthenticated_status=$(curl -sS -o /dev/null -w '%{http_code}' "$base/me")
[[ "$unauthenticated_status" == 401 ]] || { echo "Unexpected unauthenticated status: $unauthenticated_status"; exit 1; }
for route in me employees departments payroll; do
  curl -fsS --oauth2-bearer "$PAYROLL_ACCESS_TOKEN" "$base/$route" -o /dev/null
  echo "PASS: $route"
done
