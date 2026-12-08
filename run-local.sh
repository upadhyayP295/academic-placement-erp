#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
: "${GOOGLE_CLIENT_ID:?Export GOOGLE_CLIENT_ID first}"
: "${GOOGLE_CLIENT_SECRET:?Export GOOGLE_CLIENT_SECRET first}"
: "${ADMIN_EMAIL:?Export ADMIN_EMAIL first}"
(cd frontend && npm install && npm run build)
mkdir -p src/main/resources/static
cp -R frontend/dist/. src/main/resources/static/
mvn spring-boot:run
