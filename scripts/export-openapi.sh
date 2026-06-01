#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
API_URL="${API_URL:-http://localhost:8080}"
OUT_DIR="${ROOT}/docs"

echo "Exporting OpenAPI from ${API_URL}…"
curl -sf "${API_URL}/v3/api-docs.yaml" -o "${OUT_DIR}/openapi.yaml"
curl -sf "${API_URL}/v3/api-docs" -o "${OUT_DIR}/openapi.json"
echo "Wrote ${OUT_DIR}/openapi.yaml and ${OUT_DIR}/openapi.json"
