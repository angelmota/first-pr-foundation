#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

echo "==> Building API and worker JARs on host..."
(cd api && mvn -B -ntp package -DskipTests)
(cd worker && mvn -B -ntp package -DskipTests)

echo "==> Staging JARs for Docker..."
mkdir -p api/docker-dist worker/docker-dist
cp api/target/fpr-api-*.jar api/docker-dist/app.jar
cp worker/target/fpr-worker-*.jar worker/docker-dist/app.jar

echo "==> Building images (one at a time)..."
export DOCKER_BUILDKIT=1
export COMPOSE_PARALLEL_LIMIT=1

docker compose -f docker-compose.yml -f docker-compose.local-build.yml build api worker web-public web-admin

echo "==> Starting stack..."
docker compose -f docker-compose.yml -f docker-compose.local-build.yml up -d "$@"

echo "Done. Admin: http://localhost:3001  Public: http://localhost:3000"
