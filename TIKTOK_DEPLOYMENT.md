# TikTok Media Acquisition — Deployment Instructions

This document covers deployment of the HouseHunta TikTok Media Acquisition service
(downloader, discovery, and AI video processing).

Prerequisites: HouseHunta backend is already deployed (see `CPANEL_DEPLOY.md` or
`AI_GATEWAY_DEPLOYMENT.md`).

---

## 1. System Dependencies

Install on the deployment host before starting the application:

### yt-dlp (Primary Downloader — REQUIRED)

```bash
# Option A: pip (recommended, auto-updates)
pip install -U yt-dlp

# Option B: standalone binary
sudo curl -L https://github.com/yt-dlp/yt-dlp/releases/latest/download/yt-dlp -o /usr/local/bin/yt-dlp
sudo chmod a+rx /usr/local/bin/yt-dlp

# Verify
yt-dlp --version
```

### FFmpeg + ffprobe (Step 4 — AI Video Processing — REQUIRED)

```bash
# Ubuntu/Debian
sudo apt-get update && sudo apt-get install -y ffmpeg

# RHEL/CentOS
sudo yum install -y ffmpeg

# macOS
brew install ffmpeg

# Verify
ffmpeg -version
ffprobe -version
```

### Python 3.11+ (Optional — tt-dlp / rapidok alternative backends)

Only needed if you want to use tt-dlp or rapidok as alternative backends:
```bash
pip install tt-dlp   # or rapidok
```

---

## 2. Directory Setup

Create directories outside the webroot for secure media storage:

```bash
# Secure media storage (outside webroot — not directly served by web server)
sudo mkdir -p /var/househunt/tiktok-media
sudo mkdir -p /var/househunt/tiktok-media/staging
sudo mkdir -p /var/househunt/tiktok-media/frames
sudo mkdir -p /var/househunt/tiktok-media/audio

# Set ownership to the application user
sudo chown -R househunt:househunt /var/househunt/tiktok-media
sudo chmod 750 /var/househunt/tiktok-media
```

---

## 3. Environment Variables

Add these to your application environment (cPanel → Setup Java App → Environment
Variables, or `.env` for local development):

| Variable | Description | Example | Required |
|----------|-------------|---------|----------|
| `TIKTOK_MEDIA_ROOT` | Secure media storage root | `/var/househunt/tiktok-media` | No (default) |
| `TIKTOK_MEDIA_STAGING` | Staging directory | `/var/househunt/tiktok-media/staging` | No (default) |
| `YT_DLP_PATH` | Path to yt-dlp executable | `/usr/local/bin/yt-dlp` | No (default: `yt-dlp`) |
| `TT_DLP_PATH` | Path to tt-dlp executable | `tt-dlp` | No (default) |
| `RAPIDOK_PATH` | Path to rapidok executable | `python -m rapidok` | No (default) |
| `TIKTOK_COOKIES_FILE` | Netscape cookies.txt for authenticated access | `/etc/househunt/tiktok-cookies.txt` | No |
| `TIKTOK_DOWNLOADER_RETRIES` | Max yt-dlp retries | `3` | No |
| `TIKTOK_DOWNLOADER_SLEEP_INTERVAL` | Seconds between downloads | `2` | No |
| `TIKTOK_RESEARCH_API_ENABLED` | Enable TikTok Research API discovery | `false` | No |
| `TIKTOK_RESEARCH_API_ACCESS_TOKEN` | Research API access token (server-side only) | — | No |
| `FFMPEG_PATH` | Path to ffmpeg executable | `ffmpeg` | No (default) |
| `TIKTOK_FRAMES_DIR` | Frame extraction output dir | `/var/househunt/tiktok-media/frames` | No |
| `TIKTOK_AUDIO_DIR` | Audio extraction output dir | `/var/househunt/tiktok-media/audio` | No |
| `TIKTOK_FRAME_INTERVAL` | Seconds between extracted frames | `5` | No |
| `TIKTOK_MAX_FRAMES` | Max frames per video | `20` | No |

### Cookies File (for authenticated / private TikTok content)

If you need to download from private or age-restricted TikTok profiles:

1. Export cookies from a logged-in browser in Netscape `cookies.txt` format
2. Place at `/etc/househunt/tiktok-cookies.txt` (or path set by `TIKTOK_COOKIES_FILE`)
3. **Permissions**: `chmod 600` — readable only by the application user
4. **Never commit cookies to version control**

```
# Example cookies.txt format (Netscape)
.tiktok.com	TRUE	/	FALSE	0	sessionid	abc123def456
.tiktok.com	TRUE	/	FALSE	0	tt_webid	789xyz
```

---

## 4. Build and Package

```powershell
# From the project root
$env:JAVA_HOME = "C:\Program Files\Java\jdk-24"
.\mvnw.cmd clean package -DskipTests
```

Output: `target/househunt-backend-1.0.0.jar`

The TikTok module is included in the standard build — no separate artifact.

---

## 5. Database Migrations

Flyway runs automatically on application startup. Two new migrations are included:

| Migration | Description |
|-----------|-------------|
| `V34__tiktok_media_acquisition.sql` | Download jobs, media files, discovery targets, quota tracking tables |
| `V35__tiktok_video_processing_jobs.sql` | AI video processing jobs table |

**Production note**: In production, `spring.jpa.hibernate.ddl-auto=validate` and
`spring.flyway.repair=false`. Ensure all migrations are applied before starting.

---

## 6. cPanel Shared Hosting Deployment

### Step 1 — Upload the JAR

Upload `target/househunt-backend-1.0.0.jar` to a folder outside `public_html`, e.g.
`/home/hsemanag/househunta-app/`.

### Step 2 — Create Java App in cPanel

| Field | Value |
|-------|-------|
| Java version | 21 (or whatever your host supports — HouseHunta targets Java 24; use the highest available) |
| Application root | `/home/hsemanag/househunta-app` |
| Application URL | `househunta.com.ng/api` |
| Application startup file | `househunt-backend-1.0.0.jar` |

### Step 3 — Environment Variables

Add all variables from Section 3, plus the standard HouseHunta production variables
(`SPRING_PROFILES_ACTIVE=prod`, `DB_*`, `JWT_SECRET`, etc.).

**Critical**: `TIKTOK_COOKIES_FILE` and `TIKTOK_RESEARCH_API_ACCESS_TOKEN` contain
secrets. Use cPanel's environment variable interface (not `.env` files).

### Step 4 — Create Media Directories via cPanel Terminal or File Manager

Create `/home/hsemanag/tiktok-media/` and subdirectories (`staging/`, `frames/`,
`audio/`). Set permissions to `750`.

### Step 5 — Start and Verify

```bash
# Health check
curl https://househunta.com.ng/api/actuator/health

# Check TikTok backends are available
curl -H "Authorization: Bearer <admin-jwt>" \
  https://househunta.com.ng/api/tiktok/download/backends

# Expected: {"ytDlpBackend": true, "ttDlpBackend": false, "rapidokBackend": false}
```

---

## 7. Docker Deployment (Optional)

Example `Dockerfile` additions for the TikTok module:

```dockerfile
# Install yt-dlp and FFmpeg
RUN pip install -U yt-dlp && \
    apt-get update && apt-get install -y ffmpeg && \
    rm -rf /var/lib/apt/lists/*

# Create media directories
RUN mkdir -p /var/househunt/tiktok-media/{staging,frames,audio} && \
    chown -R app:app /var/househunt/tiktok-media

# Environment
ENV TIKTOK_MEDIA_ROOT=/var/househunt/tiktok-media
ENV TIKTOK_MEDIA_STAGING=/var/househunt/tiktok-media/staging
ENV YT_DLP_PATH=/usr/local/bin/yt-dlp
ENV FFMPEG_PATH=ffmpeg
```

---

## 8. Verification Checklist

- [ ] yt-dlp installed and `yt-dlp --version` works
- [ ] FFmpeg installed and `ffmpeg -version` / `ffprobe -version` work
- [ ] Media directories created outside webroot with correct permissions
- [ ] `TIKTOK_COOKIES_FILE` set (if downloading private content) with `600` permissions
- [ ] Application JAR built and uploaded
- [ ] Environment variables configured
- [ ] Flyway migrations V34 and V35 applied
- [ ] Health endpoint returns `UP`
- [ ] `/api/tiktok/download/backends` reports yt-dlp as available
- [ ] Test download: `POST /api/tiktok/download/video?url=<tiktok-url>` returns a job ID
- [ ] Test status: `GET /api/tiktok/download/status/{jobId}` progresses to COMPLETED
- [ ] Test media serving: `GET /api/tiktok/media/serve/<path>` returns the file
- [ ] Test video processing: `POST /api/tiktok/video/process/{mediaFileId}` queues a job

---

## 9. Cleanup & Maintenance

### Staging cleanup (automatic)

Staging directories older than 72 hours are cleaned automatically by
`TiktokMediaStorage.cleanupStagingOlderThan()`. Configure via
`tiktok.media.cleanup-max-age-hours`.

### Manual cleanup

```bash
# Remove old staging directories
find /var/househunt/tiktok-media/staging -type d -mtime +3 -exec rm -rf {} +

# Remove old frames/audio (older than 7 days)
find /var/househunt/tiktok-media/frames -type f -mtime +7 -delete
find /var/househunt/tiktok-media/audio -type f -mtime +7 -delete
```

### Log rotation

Application logs are managed by Spring Boot logging. Ensure log rotation is
configured for the TikTok download/processing logs:

```
/var/log/househunt/tiktok*.log {
    daily
    rotate 7
    compress
    missingok
    notifempty
    copytruncate
}
```

---

## 10. Troubleshooting

| Problem | Likely Cause | Fix |
|---------|-------------|-----|
| `yt-dlp backend not available` | yt-dlp not installed or not on PATH | Install yt-dlp; set `YT_DLP_PATH` env var |
| `FFmpeg not available` | FFmpeg not installed | Install ffmpeg; set `FFMPEG_PATH` env var |
| Download fails with HTTP 403 | TikTok blocking requests | Increase `TIKTOK_DOWNLOADER_SLEEP_INTERVAL`; use cookies |
| `Media file not authorised` | `authorizationVerified` is false | Call `POST /api/tiktok/media/authorize/{fileId}` first |
| Video processing stuck at PENDING | FFmpeg missing or `taskExecutor` thread pool exhausted | Install FFmpeg; increase `spring.task.scheduling.pool.size` |
| Flyway checksum mismatch | Migration files modified after deployment | Set `SPRING_FLYWAY_REPAIR=true` temporarily |
| Media file 404 | File not in storage root or path traversal blocked | Verify file exists under `TIKTOK_MEDIA_ROOT`; check path normalization |

---

## 11. Security Notes

- **Cookies and tokens are server-side only** — never exposed via API responses
- **Media files are stored outside the webroot** — accessible only through authenticated admin endpoints
- **Path traversal protection**: `serveMedia` verifies resolved paths start with the storage root
- **Authorisation gate**: `authorizationVerified` must be explicitly set before media can be processed or served
- **Research API**: Disabled by default; only enable with an approved TikTok Research API account (academic use, commercial restrictions apply)
- **No bypass**: Downloader tools are invoked with standard options only; no attempts to bypass TikTok privacy controls, age gates, or regional restrictions