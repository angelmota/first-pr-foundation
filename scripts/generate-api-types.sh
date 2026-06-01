#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SPEC="${ROOT}/docs/openapi.json"

if [[ ! -f "${SPEC}" ]]; then
  echo "Missing ${SPEC}. Run OpenApiSnapshotTest with -Dopenapi.update=true or scripts/export-openapi.sh first." >&2
  exit 1
fi

echo "Generating TypeScript types from ${SPEC}…"
npx --yes openapi-typescript "${SPEC}" -o "${ROOT}/web-admin/src/lib/generated/api-types.ts"
echo "Wrote web-admin/src/lib/generated/api-types.ts"
