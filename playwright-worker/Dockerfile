# HouseHunta social acquisition worker (Render / Railway)
FROM mcr.microsoft.com/playwright:v1.49.1-jammy

WORKDIR /app
COPY package.json ./
RUN npm install --omit=dev

COPY server.js ./

ENV WORKER_PORT=4300 \
    HEADLESS=true \
    WORKER_CONCURRENCY=1 \
    WORKER_MAX_ATTEMPTS=3 \
    JOB_TIMEOUT_MS=120000 \
    QUEUE_DIR=/data/queue \
    SESSION_DIR=/data/sessions

EXPOSE 4300
VOLUME ["/data"]

HEALTHCHECK --interval=30s --timeout=5s --start-period=20s \
  CMD node -e "fetch('http://127.0.0.1:4300/health').then(r=>process.exit(r.ok?0:1)).catch(()=>process.exit(1))"

CMD ["node", "server.js"]