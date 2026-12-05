#!/bin/bash
# ============================================================
# HouseHunt Production Startup Script
# Server: househunta.com.ng
# ============================================================

export SPRING_PROFILES_ACTIVE=prod

# ── Database ─────────────────────────────────────────────────
export DB_HOST=localhost
export DB_PORT=3306
export DB_NAME=hsemanag_househunta
export DB_USERNAME=hsemanag_encrease
export DB_PASSWORD='Edudaddy123!?'

# ── JWT (generate a new secure secret for production!) ───────
# To generate: openssl rand -hex 64
export JWT_SECRET="910d40013e3d20386e227dcc843b8186cf29b3ac6eb48470ab301d6570564f72ad90a70828166a08986c80a8387700156e16a7224752ffb5d5feab5769fb3223"

# ── WhatsApp (fill in real credentials when ready) ───────────
export WHATSAPP_PHONE_NUMBER_ID="dev"
export WHATSAPP_ACCESS_TOKEN="dev"
export WHATSAPP_BUSINESS_PHONE="dev"

# ── Google OAuth (fill in real credentials when ready) ───────
export GOOGLE_CLIENT_ID="dev-client-id.apps.googleusercontent.com"
export GOOGLE_CLIENT_SECRET="dev-secret-x"

# ── Redis (disable if not available on host) ─────────────────
export REDIS_HOST=localhost
export REDIS_PORT=6379
export REDIS_PASSWORD=

# ── Start ─────────────────────────────────────────────────────
JAR=$(ls target/househunt-*.jar 2>/dev/null | head -1)
if [ -z "$JAR" ]; then
    echo "ERROR: No JAR found in target/. Run: ./mvnw clean package -DskipTests"
    exit 1
fi

echo "Starting HouseHunt from $JAR ..."
exec java -Xms256m -Xmx512m \
    -Dspring.profiles.active=prod \
    -jar "$JAR" \
    >> /var/log/househunt/app.log 2>&1 &

echo "Started PID $!"
echo $! > /var/run/househunt.pid
