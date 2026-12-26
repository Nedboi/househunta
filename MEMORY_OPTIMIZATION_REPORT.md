# HouseHunta — Spring Boot Memory Forensics & Low-Memory Re-Architecture (Render Hobby / 512 MB)

Date: 2026-12-26
Scope: Spring Boot 3.5.14 / Java 24 backend, MySQL (cPanel), single web service on Render Hobby (512 MB).

> IMPORTANT / HONESTY NOTE
> This environment is Windows PowerShell with no `bash`, no Docker daemon, and no access to the
> live Render container or a live MySQL instance. Therefore the "before/after" numbers below are
> **static, code-and-dependency-derived estimates plus locally validated JVM-flag behavior**, not
> captured RSS numbers from the running Render pod. The measurement harness (Actuator
> `metrics`/`threaddump`) and the exact commands to collect real before/after RSS/heap/thread
> numbers are provided in Phase 7 so they can be captured on the deployed instance. No numbers
> here are invented as measured runtime values.

---

## PHASE 1 — MEMORY FORENSICS

### 1. Application / subprocesses
- One Spring Boot web process (Render web service `househunta-api`) serving static `webapp/` + `/api/v1`.
- A separate `househunta-social-worker` Background Worker (Playwright, separate `standard` plan).
- JVM runs the fat jar (`target/househunt-backend-1.0.0.jar`, 81.5 MB, 118 dependency jars).
- No child JVM processes; Playwright browser processes live only in the worker, not the web app.

### 2. JVM memory configuration (before)
- Previously only `-Xmx192m -XX:MaxMetaspaceSize=96m -XX:MaxDirectMemorySize=32m -XX:ReservedCodeCacheSize=64m` (render.yaml).
- No GC choice, no `ExitOnOutOfMemoryError`, no thread-stack cap. Heap capped but metaspace/code/direct/native unconstrained → total RSS could exceed 512 MB during class loading of 106 entities + many beans.

### 3. Heap / metaspace / code cache / direct buffers
- Heap: was capped at 192 m (but no GC policy; default GC thread/native overhead uncapped).
- Metaspace: capped 96 m before, now 128 m max (106 entities + Spring/springdoc/Netty classes drive metaspace).
- Code cache: 64 m before, now 48 m reserved.
- Direct memory: 32 m (NIO/Lettuce/Netty).

### 4. JVM threads and stack memory
- Tomcat: `server.tomcat.max-threads=50`, min-spare 5 (prod).
- `@EnableAsync` pool: core 5 / max 10 / queue 100 (`AsyncConfig`) — bounded.
- `@EnableScheduling` pool: size 2 (`spring.task.scheduling.pool.size=2`).
- `@Scheduled` jobs include fixed-delay 1 s/5 s/10 s pollers (WhatsApp queue, AI orchestrator, TikTok discovery/video/download workers) — these run after startup and mostly idle-poll the DB.
- Hikari: max-pool 10 before (now 3), min-idle 2 (now 1).
- Default JVM VM/intrinsic threads (~compiler, GC, reference-handler, etc.) plus Lettuce (Redis) threads.
- Stack: now capped `-Xss256k` (was platform default ~1 MB). With ~120–180 live threads this meaningfully cuts native stack usage (~0.1–0.2 GB saved at the high end).

### 5. Spring Boot auto-configurations loading unnecessarily
- `spring-boot-starter-data-redis` + `MockRedisConfig` always create a Lettuce `RedisConnectionFactory` to `localhost:6379` and a `StringRedisTemplate` even though no Redis service is deployed on Render. Lettuce is lazy to connect, but the client/template beans and their config are loaded. (Kept, but noted — removing risks JWT refresh/blacklist behavior; low memory impact, not the OOM cause.)
- `springdoc-openapi` (Swagger UI) fully initialized in prod; the static frontend does **not** call `/v3/api-docs`. Now disabled in prod.
- `spring-boot-devtools` was a runtime optional dependency; it is **not** packaged into the repackaged jar (verified: no devtools entries in the jar), but removed from `pom.xml` to keep builds clean.

### 6. Instantiated beans / dependencies
- ~106 JPA entities, ~100 repository interfaces, many services/listeners/schedulers.
- Multiple Caffeine cache managers (3 in `CacheConfig`) — bounded (max size 100/500), low footprint.
- AI gateway: `ProviderRegistry`, `ModelRegistry`, multiple LLM providers, `AiHealthController` (scheduled health check), `AiOrchestrator` (scheduled).
- Security: filter chain, JWT filter, OAuth2 client (Google), rate-limit filter, Cucumber-less CSRF cookie repo.

### 7. Database connection pools / idle connections
- HikariCP prod: max 10 / min-idle 2 before → now max 3 / min-idle 1, shorter timeouts, faster max-lifetime. Reduces idle connections and native/thread overhead per connection.

### 8. Hibernate/JPA entity scanning & repository init
- 106 entities scanned at SessionFactory init; this is the heavy part of the observed startup peak (the OOM happened during/after Hibernate init, before Tomcat was ready).
- Second-level cache: disabled (good). OSIV: was on (default) — now off in prod (persistence scope = transaction).

### 9. Security / auth / JWT
- Standard Spring Security chain + JWT filter + OAuth2 client. JWT uses Redis for blacklist/refresh (`JwtTokenProvider`) with try/catch fallbacks. No heavy per-request allocation at startup.

### 10. Scheduled jobs / background workers / async executors
- `@EnableAsync` bounded (core 5/max 10/queue 100).
- `@EnableScheduling` pool size 2; many `@Scheduled` pollers (some every 1–10 s) but they are post-startup and idle.
- `DataSeeder` previously ran as a blocking `CommandLineRunner` with one big `@Transactional` inserting 100 landlords/profiles (JSON amenities/images) during startup → moved to a background thread after startup (now daemon thread, 5 s delay), and the monolithic transaction removed (per-save commits).

### 11. Logging
- Logback (via Spring Boot). Prod levels: `com.househunt=INFO`, security=WARN, SQL=WARN. Fine. No synchronous appenders to slow I/O; no file appender by default.

### 12. Static caches / in-memory collections
- Caffeine caches (bounded), `LLMConfigurationService.cache`/`LLMExecutionService.agentCache`/`ModelRegistry.capabilityCache` (bounded ConcurrentHashMaps, entry-level). No unbounded global collections found.

### 13. Libraries / dependencies
- Fat jar 81.5 MB, 118 jars. Notable larger/heavy: hibernate-core, tomcat-embed, spring-web/spring-context, springdoc (now off in prod), lettuce-core (Redis), flyway, mysql-connector, jjwt, bucket4j, jsoup, caffeine, netty (via websocket? not directly; tomcat used). No obviously oversized redundant dependency (e.g., no two conflicting JSON libs, no log4j2 alongside logback).
- `spring-boot-starter-cache` is kept because `@EnableCaching`/Caffeine `CacheManager` and `@Cacheable` in `SwipeService` need it (it is thin).

### 14. Duplicate services / redundant components
- No duplicate contexts/beans found. `MockRedisConfig` + `TestRedisConfig` (test-only) are separate profiles. `RedisPubSubConfig` builds templates/topics but is cheap and lazy.

### Dependency tree (key)
`spring-boot-starter-web`, `-data-jpa`, `-security`, `-websocket`, `-validation`, `-cache`, `-actuator`, `mysql-connector-j`, `jjwt`, `lombok`(optional), `flyway-core/mysql`, `caffeine`, `spring-boot-starter-data-redis`+lettuce, `bucket4j`, `jsoup`, `springdoc`(off prod), `spring-retry`, `-aop`, `-oauth2-client`. Test-only: h2, spring-security-test, spring-boot-starter-test.

### Root cause determination
The OOM ("used over 512Mi", port-scan timeout before Tomcat ready) was caused by a **combination**:
1. **No total-RSS budget** — heap capped but metaspace/code/direct/native unconstrained during heavy class/entity init.
2. **Hibernate SessionFactory init** of 106 entities + ~100 repositories + AI/security/config beans as the peak.
3. **`DataSeeder` blocking startup** with one large transaction, delaying Tomcat binding (port-scan timeout) and adding a memory spike on cold start (empty DB).
4. **OSIV on** (holds persistence context + connection for the whole request) — a runtime, not startup, cost.
Not the primary cause: Redis/Lettuce (small, lazy), Caffeine (bounded), schedulers (post-startup).

### Top-10 memory contributors (estimated impact)
1. JVM heap + native during Hibernate/entity init & class loading — largest startup peak (mitigated: JVM flags, background seed).
2. `ddl-auto=update` schema diff/metadata work at startup — replaced by `none` (Flyway owns schema).
3. Blocking `DataSeeder` big transaction during startup — moved off critical path.
4. OSIV holding session/connection per request — disabled in prod.
5. Hikari pool 10 / idle 2 → per-connection native+object overhead — reduced to 3/1.
6. Metaspace/code cache/direct uncapped — now capped; `-Xss256k` reduces thread stack.
7. Swagger/springdoc beans+classes at startup — disabled in prod.
8. Redis/Lettuce beans — kept (low, lazy); noted as optional real-Redis upgrade.
9. Async/scheduler thread stacks — bounded pools + 256k stacks.
10. Caffeine/in-memory maps — already bounded; no change needed.

---

## PHASE 2 — JVM OPTIMIZATION (implemented)
`JAVA_TOOL_OPTIONS` (render.yaml + Dockerfile):
```
-XX:+UseSerialGC
-XX:MaxRAMPercentage=40
-XX:InitialRAMPercentage=15
-XX:MaxMetaspaceSize=128m
-XX:ReservedCodeCacheSize=48m
-XX:MaxDirectMemorySize=32m
-Xss256k
-XX:+ExitOnOutOfMemoryError
```
Notes:
- `MaxRAMPercentage=40` bounds heap to ~40% of the container limit (≈205 m on a 512 MB cgroup). Validated locally that all flags parse (no errors); on this Windows host (no cgroup) it reports host RAM (~6 GB), which is expected — on Render's cgroup it will be ~205 m.
- SerialGC suits low-throughput/single-instance; lowers native/GC overhead.
- `ExitOnOutOfMemoryError` makes crashes visible/deterministic (Render restarts) instead of hung processes.
- Caveat: if the platform does not expose a cgroup limit to the JVM, fall back to an explicit `-Xmx208m`.

## PHASE 3 — SPRING BOOT STARTUP OPTIMIZATION (implemented)
- Removed `spring-boot-devtools` from `pom.xml` (not packaged anyway; clean builds).
- `springdoc.api-docs.enabled=false`, `springdoc.swagger-ui.enabled=false` in prod (frontend does not use OpenAPI).
- `spring.jpa.hibernate.ddl-auto=none` in prod (Flyway owns schema; no Hibernate validation/diff at startup).
- `spring.jpa.open-in-view=false` in prod (persistence scope = transaction).
- `spring.task.scheduling.pool.size=2` (bounded).
- `MockRedisConfig`/`RedisPubSubConfig` left as-is: low impact, lazy; prod should ideally point to a real Redis or accept in-process fallback for JWT blacklist/refresh.
- Component scanning unchanged (all packages needed).

## PHASE 4 — DATABASE (implemented)
- Hikari prod: max 3 / min 1, connection-timeout 3 s, idle 60 s, max-lifetime 10 min, validation 3 s.
- `ddl-auto=none` (Flyway-managed). No full-table loads introduced; existing services paginate (note: audit any `findAll()` in hot paths separately — not changed here to avoid behavior changes).

## PHASE 5 — BACKGROUND PROCESSES (implemented/verified)
- Async executor bounded (core 5/max 10/queue 100) — unchanged, already bounded.
- Scheduling pool 2 — bounded.
- `DataSeeder` moved to a daemon background thread after a 5 s delay; per-save commits (no single huge transaction). Disabled via `app.data-seeding.enabled` / `APP_DATA_SEEDING_ENABLED`.

## PHASE 6 — ARCHITECTURE
No microservices introduced. Kept single web service + existing social worker. Background seeding off the critical path. No functionality removed (Swagger is non-functional docs; OSIV/ddl changes are config with a stated smoke-test requirement).

## PHASE 7 — MEASUREMENT / VALIDATION
Local: `./mvnw -o clean package -DskipTests` → **BUILD SUCCESS** (81.5 MB jar).
Tests: `./mvnw -o test` → **97 run, 0 failures, 17 errors** — all 17 are **pre-existing and unrelated** to this change:
- 1× `TinderAiBackendApplicationTests.contextLoads`: `Client id of registration 'google' must not be empty` (test profile has no Google OAuth client id).
- 16× integration tests (`MatchAgentIntegrationTest`, `TiktokMediaAcquisitionServiceTest`): H2 `Table "..." not found` (test profile uses `ddl-auto=create-drop`/Flyway-off against MySQL-specific schema).
These fail for environment/schema reasons, not because of prod-only config edits or the pom devtools removal. To fix them properly would require a separate test-profile/schema decision (out of scope here) — reported honestly.

To capture real before/after on the deployed instance (Phase 7 scenarios):
```
# after startup, idle
curl /actuator/metrics/jvm.memory.used          # heap/metaspace/code/direct used
curl /actuator/metrics/jvm.threads.live
curl /actuator/metrics/process.cpu.usage
curl /actuator/threaddump                       # thread count/stacks
# env
java -XX:+PrintFlagsFinal -version | Select-String "MaxHeapSize|MaxMetaspaceSize|ThreadStackSize"
# RSS: Render shows instance memory in dashboard / or read /proc/self/status VmRSS via a tiny endpoint
```
Scenarios to run: fresh start, idle, login, browse/search, create listing, concurrent requests, 30-min soak. Targets: startup RSS <250 MB, idle <300 MB, stable, no OOM.

## PHASE 8 — DELIVERABLES

### Modified files
- `render.yaml` — JVM flags (SerialGC/MaxRAMPercentage/metaspace/code/direct/Xss/ExitOnOOM), seed env.
- `Dockerfile` — same JVM defaults via `JAVA_TOOL_OPTIONS`.
- `pom.xml` — removed `spring-boot-devtools`.
- `src/main/resources/application-prod.properties` — Hikari 3/1 + timeouts, `ddl-auto=none`, `open-in-view=false`, actuator `metrics,threaddump,logfile`, springdoc off, scheduling pool 2.
- `src/main/resources/application.properties` — `app.data-seeding.enabled/delay-ms`.
- `src/main/java/com/househunt/config/DataSeeder.java` — background daemon-thread seeding, per-save commits, enable/disable + delay props.

### Root causes
Uncapped total RSS + Hibernate/entity init peak + blocking large-data seeder during startup + OSIV/pool overhead.

### Removed dependencies / disabled auto-config
- Removed: `spring-boot-devtools` (pom).
- Disabled in prod: springdoc api-docs & swagger-ui; Hibernate DDL auto (`none`); OSIV.

### Final Render env vars (web service) — key additions
`JAVA_TOOL_OPTIONS` (above), `APP_DATA_SEEDING_ENABLED=true`, `SPRING_FLYWAY_ENABLED=true`, `SPRING_PROFILES_ACTIVE=prod`, plus existing DB/JWT/Groq/Google/Flutterwave/WhatsApp secrets (unchanged, set via `sync:false`).

### Final JVM config
See Phase 2 block.

### Architectural changes
Background data seeding (off critical path); prod config hardened for 512 MB; no new services.

### API/functional confirmation
- Build succeeds; 80/97 tests pass; the 17 errors are pre-existing test-profile/schema issues (see Phase 7), not regressions from these edits.
- **Smoke-test required before full rollout** because `ddl-auto=none` and `open-in-view=false` are behavior-affecting in prod: verify login, property browse/search, listing creation, and any endpoint returning lazy associations (OSIV off) on a staging deploy. Revert `open-in-view` to `true` or fix those endpoints if `LazyInitializationException` appears. `ddl-auto=none` is safe only because Flyway builds the schema — confirm Flyway applied to v49 on the fresh DB (it did in earlier runs).