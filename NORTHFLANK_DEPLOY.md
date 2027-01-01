# Deploying HouseHunta on Northflank

This replaces the previous Render deployment. Northflank builds the repo with the
`Dockerfile` (multi-stage: Maven build -> JRE runtime) and runs the resulting image.

## What the image does
- Builds the Spring Boot jar (`./mvnw -B clean package -DskipTests`, JDK 24).
- Copies the static frontend (`webapp/`) and serves it at the app root alongside `/api/v1`.
- Runs with `SPRING_PROFILES_ACTIVE=prod`, serves `webapp/` from `/app/webapp`.
- Listens on `$PORT` (default `8080`); `server.port=${PORT:8080}`.
- JVM flags cap heap to 40% of the container memory limit (`MaxRAMPercentage=40`),
  bounded metaspace/code/direct, 256 KB thread stacks, `ExitOnOutOfMemoryError`.

## One-time setup (Northflank UI or API)
1. Create a **service** (web) from the repo `Nedboi/househunta`, branch `main`.
2. Build path/Dockerfile: repository root, `Dockerfile`.
3. Port: the app listens on `$PORT`. Set the service's exposed/listening port to
   `$PORT` if Northflank lets you use the variable, otherwise `8080` (the default).
4. Health check path: `/api/actuator/health` (returns 200 when the context is up).
   Actuator `health` is exposed in prod.
5. Add the environment variables below (prefer **secret** references for secrets).
6. Deploy. Watch build logs for `BUILD SUCCESS`/`package` and runtime logs for
   `Tomcat started on port ...` and `Data seeding completed`.

If you use `northflank.yml`, import/apply it; field names vary by Northflank API
version — the values it encodes are the same as the table below.

## Required environment variables (web service)
Non-secret config:
- `SPRING_PROFILES_ACTIVE=prod`
- `SPRING_FLYWAY_ENABLED=true`
- `APP_DATA_SEEDING_ENABLED=true` (seeds sample data on a background thread after startup)
- `GROQ_MODEL=gpt-oss-120b`
- `APP_PLATFORM_URL=https://househunta.com.ng`
- `CORS_ALLOWED_ORIGINS=https://househunta.com.ng,https://www.househunta.com.ng,http://househunta.com.ng,http://www.househunta.com.ng`
  (add your Northflank/public frontend origin if different)

Secrets (set as secrets):
- `DB_HOST` (cPanel MySQL host, e.g. `190.92.174.45` or your host)
- `DB_PORT` (default `3306`)
- `DB_NAME` (e.g. `hsemanag_househunta`)
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET` (long random; must match existing tokens if you keep them)
- `GROQ_API_KEY`
- `GOOGLE_CLIENT_ID` / `GOOGLE_CLIENT_SECRET` (Google OAuth; redirect URI
  `https://<your-host>/login/oauth2/code/google`)
- `WHATSAPP_PHONE_NUMBER_ID`, `WHATSAPP_ACCESS_TOKEN`, `WHATSAPP_BUSINESS_PHONE`
- `FLUTTERWAVE_SECRET_KEY` (and public/encryption keys if used)

Optional:
- `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASSWORD` — only if you use Redis for JWT
  blacklist/refresh. If unset, the app still starts and those ops fail gracefully
  (note: refresh-token/blacklist then degrade in-process). `MockRedisConfig`
  (localhost mock) is disabled in prod by default.

## Database
- MySQL on cPanel. Ensure the DB/schema exists or let Flyway build it
  (`spring.flyway.enabled=true`, migrations V1–V49). On a fresh DB, Flyway builds
  the schema; `ddl-auto=none` in prod means Hibernate does not alter schema.
- The app does **not** need the legacy dump; Flyway is the schema source.

### cPanel MySQL must allow Northflank egress (fixes "Communications link failure")
Symptom in logs:
```
Caused by: java.net.SocketTimeoutException: Connect timed out
Caused by: com.mysql.cj.exceptions.CJCommunicationsException: Communications link failure
```
then `Unable to start embedded Tomcat` (because `userRepository`/`entityManagerFactory`
cannot be created without a DB). This is **not** an app bug — cPanel shared MySQL
blocks connections from hosts not on its allow-list.

Fix:
1. In cPanel: **Databases -> Remote MySQL**.
2. Add Northflank's egress IPs for the region running your service (see Northflank
   dashboard -> Account/Region -> egress IPs; or enable a static egress IP).
   For a quick test you can add `%` (allow any host) then restrict it once it works.
3. Confirm the DB host/port/name/user are set in Northflank env:
   `DB_HOST` (e.g. your cPanel server IP/hostname), `DB_PORT` (3306),
   `DB_NAME` (`hsemanag_househunta`), `DB_USERNAME`, `DB_PASSWORD`.
4. Redeploy; Flyway should then connect and the app should bind 8080.

If cPanel permits only the server's own host (some shared plans disallow all
remote MySQL), the options are: move the DB to a host that allows remote access
(e.g. a Northflank MySQL addon), or put a tunnel/proxy in front. Setting `DB_HOST`
to `localhost`/unset will always time out from Northflank.

## Port / connection errors (the "upstream connect error / remote reset")
- Confirm the service is listening on the port Northflank routes to. The app uses
  `$PORT` (default 8080). If Northflank routes to a fixed port, set it to match
  (or inject `PORT` with that value).
- If the container is being killed at startup, check memory: the JVM heap is 40% of
  the container limit via `MaxRAMPercentage`. If the app still OOMs, raise the
  service memory limit or lower `MaxRAMPercentage` (e.g., 30). If it starts but is
  slow, Flyway (~50 migrations) + Hibernate init are the startup cost; seeding is
  off the critical path (background thread).
- Health check `/api/actuator/health` must return 200; if the app binds a different
  port than the health check target, the service will report unhealthy.

## Social worker (separate service)
- Build: `playwright-worker/Dockerfile` (context `playwright-worker`).
- It listens on `WORKER_PORT` (default 4300) with `/health`; usually run as a
  background service (no public ingress). Set `WORKER_API_TOKEN`, `QUEUE_DIR`,
  `SESSION_DIR`, and a persistent volume for `/data`.

## Rollback / notes
- The app is a single web service + one worker; no microservices were introduced.
- If any endpoint lazily loads associations outside a transaction, prod has
  `spring.jpa.open-in-view=false`; smoke-test login/browse/create after deploy and
  revert to `true` (or fix the endpoint) if you see `LazyInitializationException`.