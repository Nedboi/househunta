#!/bin/bash
# ============================================================
# HouseHunt Production Startup Script
# Server: househunta.com.ng
#
# Secrets are read from a gitignored .env.prod file
# (copy .env.prod.example -> .env.prod and fill in real values).
# ============================================================
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ENV_FILE="$SCRIPT_DIR/.env.prod"

if [ -f "$ENV_FILE" ]; then
    set -a
    # shellcheck disable=SC1090
    source "$ENV_FILE"
    set +a
fi

# Fail fast if required secrets are missing
: "${DB_USERNAME:?DB_USERNAME is not set (see .env.prod.example)}"
: "${DB_PASSWORD:?DB_PASSWORD is not set (see .env.prod.example)}"
: "${JWT_SECRET:?JWT_SECRET is not set (see .env.prod.example)}"

export SPRING_PROFILES_ACTIVE=prod

# ── Start ─────────────────────────────────────────────────────
JAR=$(ls "$SCRIPT_DIR"/target/househunt-*.jar 2>/dev/null | head -1)
if [ -z "$JAR" ]; then
    echo "ERROR: No JAR found in target/. Run: ./mvnw clean package -DskipTests"
    exit 1
fi

echo "Starting HouseHunt from $JAR ..."
mkdir -p /var/log/househunt
nohup java -Xms256m -Xmx512m \
    -Dspring.profiles.active=prod \
    -jar "$JAR" \
    >> /var/log/househunt/app.log 2>&1 &

echo "Started PID $!"
echo $! > /var/run/househunt.pid