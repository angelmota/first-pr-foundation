#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

echo "Checking secrets hygiene…"

if [[ ! -f .env.example ]]; then
  echo "Missing .env.example template" >&2
  exit 1
fi

if ! grep -qE '^\.env$' .gitignore; then
  echo ".env must be listed in .gitignore" >&2
  exit 1
fi

if git ls-files --error-unmatch .env >/dev/null 2>&1; then
  echo ".env is tracked by git — remove it from the index" >&2
  exit 1
fi

TRACKED_ENV_FILES="$(git ls-files | grep -E '(^|/)\.env$' || true)"
if [[ -n "${TRACKED_ENV_FILES}" ]]; then
  echo "Tracked .env files found (only .env.example should be committed):" >&2
  echo "${TRACKED_ENV_FILES}" >&2
  exit 1
fi

# Block accidental commit of common local secret filenames (not templates).
FORBIDDEN="$(git ls-files | grep -E '(^|/)(credentials\.json|\.pem|id_rsa|\.env\.local)$' || true)"
if [[ -n "${FORBIDDEN}" ]]; then
  echo "Forbidden secret-like files are tracked:" >&2
  echo "${FORBIDDEN}" >&2
  exit 1
fi

echo "Secrets hygiene OK"
