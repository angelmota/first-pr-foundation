#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

echo "Starting Docker stack..."
docker compose up -d --wait

echo "Waiting for API health..."
for _ in $(seq 1 60); do
  if curl -sf http://localhost:8080/actuator/health >/dev/null; then
    break
  fi
  sleep 2
done

echo "Fetching admin token from Keycloak..."
TOKEN="$(curl -s -X POST "http://localhost:8180/realms/first-pr-foundation/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=password" \
  -d "client_id=fpr-admin" \
  -d "username=admin@fpr.demo" \
  -d "password=admin" | python3 -c "import sys,json; print(json.load(sys.stdin)['access_token'])")"

PROGRAM_ID="a1000000-0000-4000-8000-000000000003"
CORR="async-integration-$(date +%s)"

echo "Publishing draft program ${PROGRAM_ID}..."
curl -sf -X POST "http://localhost:8080/api/v1/admin/programs/${PROGRAM_ID}/publish" \
  -H "Authorization: Bearer ${TOKEN}" \
  -H "X-Correlation-Id: ${CORR}" \
  -H "Content-Type: application/json"

echo "Waiting for async audit row..."
for _ in $(seq 1 30); do
  COUNT="$(curl -s -H "Authorization: Bearer ${TOKEN}" \
    "http://localhost:8080/api/v1/admin/audit-events?size=1" | python3 -c "import sys,json; print(json.load(sys.stdin)['totalElements'])")"
  if [[ "${COUNT}" -gt 0 ]]; then
    echo "Audit events present: ${COUNT}"
    exit 0
  fi
  sleep 2
done

echo "Timed out waiting for audit events" >&2
exit 1
