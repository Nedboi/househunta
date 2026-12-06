# HouseHunta — Social Acquisition Deployment (Render / Railway)

The platform is a **Spring Boot** monolith (not Laravel) plus an independent
**Playwright worker** container. Both deploy independently.

## Services
- **A. Main app** — Spring Boot JAR (`target/househunt-backend-1.0.0.jar`), Flyway migrations V1–V42.
- **B. Queue** — the worker uses a durable file queue on a persistent volume (swap for Redis when scaling horizontally).
- **C. Worker** — Docker image from `playwright-worker/Dockerfile` (Playwright base image, Chromium included).
- **D. Database** — MySQL/MariaDB (app).
- **E. Storage** — persistent volume for queue/sessions (`/data`), and `exports/` for CSVs.

## Environment
Worker: `WORKER_API_TOKEN`, `WORKER_CONCURRENCY` (start 1), `WORKER_MAX_ATTEMPTS`, `JOB_TIMEOUT_MS`, `HEADLESS`, `QUEUE_DIR=/data/queue`, `SESSION_DIR=/data/sessions`, `TIKTOK_ADAPTER_ENABLED=false`.
App: `ACQUISITION_WORKER_ENABLED=true`, `ACQUISITION_WORKER_URL=https://<worker-host>`, `ACQUISITION_WORKER_TOKEN=<same token>`, `APP_PLATFORM_URL=https://househunta.com.ng`, DB/Redis/WhatsApp vars.

## Render
1. New **Background Worker** → Docker → `playwright-worker/Dockerfile`, context `playwright-worker`.
2. Add persistent disk at `/data`; health check `/health`; set env; restart `on failure`.
3. Deploy the Spring Boot app as a **Web Service** (Docker or native) with the env above.

## Railway
1. New service → Dockerfile `playwright-worker/Dockerfile`; add volume `/data`; healthcheck `/health`; restart on failure.
2. Deploy the Spring Boot app separately; set env; `railway.json` provided.

## Sequence
1. Provision DB + Redis (optional).
2. Deploy worker; confirm `GET /health` → `{ok:true}`.
3. Deploy app; Flyway applies migrations.
4. In admin **Social Ingestion**, submit a URL → status `QUEUED`→`COMPLETED` (only after records saved).
5. Connect authorised accounts under `/admin/acquisition/accounts` (tokens encrypted, never returned).

## Resource sizing
Start: worker 1 vCPU / 2 GB, concurrency 1. Scale by raising `WORKER_CONCURRENCY` and replicas; keep memory per Chromium ~300–500 MB.

## Backup / recovery
- DB: nightly `mysqldump`.
- Worker queue: snapshot `/data/queue`; queued jobs survive restarts (atomic file writes + locks).
- Failed jobs: `POST /jobs/{id}/retry`.

## Credentials still required (external)
- TikTok approved developer app + Display API permissions.
- Meta app (Facebook/Instagram) with `pages_read_engagement`/`instagram_basic` and page tokens.
- These are entered via the admin accounts API; without them adapters return `REQUIRES_AUTHORISATION` (no fabricated data).