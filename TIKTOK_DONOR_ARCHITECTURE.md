# Recommended Donor Architecture — HouseHunta TikTok Media Acquisition

This document describes the recommended architecture for integrating TikTok media
acquisition into HouseHunta, based on the code audit of six donor repositories.

---

## 1. Design Principles

| Principle | Rationale |
|-----------|-----------|
| **Replaceable backends** | No donor application is imported whole. yt-dlp, tt-dlp, and rapidok are invoked as external subprocesses behind a common Java interface (`ExternalDownloaderBackend`). Any single tool can be swapped without changing callers. |
| **No donor source code copied** | HouseHunta only invokes donor executables and consumes their output. Donor source code is NOT copied into the HouseHunta codebase. This preserves licence boundaries and avoids dependency on unmaintained forks. |
| **Separation of concerns** | Discovery (metadata only) is strictly separated from downloading (media files). Discovery never downloads media; downloading never discovers targets. |
| **Authorisation-gated** | No media is downloaded or processed unless `authorizationVerified = true`. Credentials (cookies, Research API tokens) are kept server-side only. |
| **Java-native integration** | HouseHunta is Java 24 + Spring Boot. Donor tools are Python/Node.js CLI executables, invoked via `ProcessBuilder`. |

---

## 2. High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────────┐
│                     HouseHunta (Java 24 Spring Boot)                │
│                                                                       │
│  ┌──────────────┐    ┌──────────────────┐    ┌──────────────────┐   │
│  │ REST Controllers│ │   Discovery Svc   │ │ Download Queue Wkr │   │
│  │ (/api/tiktok)  │ │   (Step 3)        │ │   (Step 2)          │   │
│  └───────┬───────┘    └─────────┬────────┘    └─────────┬────────┘   │
│          │                      │                        │            │
│          ▼                      ▼                        ▼            │
│  ┌──────────────────────────────────────────────────────────────┐   │
│  │ TiktokMediaAcquisitionService (Step 2 - common interface)   │   │
│  │  • downloadVideo / downloadProfile / downloadCarousel       │   │
│  │  • extractMetadata / getThumbnail / getDownloadStatus       │   │
│  └──────────────────────────────────────────────────────────────┘   │
│                        │                                            │
│         ┌────────────┼────────────┐                                 │
│         ▼            ▼            ▼                                │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐                          │
│  │ yt-dlp   │  │ tt-dlp   │  │ rapidok  │  (external subprocesses)│
│  │ (PRIMARY │  │ (ALT)    │  │ (ALT)    │                          │
│  │  Unlicense)│  │   MIT    │  │   MIT    │                          │
│  └──────────┘  └──────────┘  └──────────┘                          │
│                                                                       │
│  ┌──────────────────────────────────────────────────────────────┐   │
│  │ TiktokResearchApiClient + TiktokDiscoveryService (Step 3)   │   │
│  │  • TikTok Research API (metadata only, if account available)│   │
│  │  • Manual URL intake (always available fallback)            │   │
│  └──────────────────────────────────────────────────────────────┘   │
│                                                                       │
│  ┌──────────────────────────────────────────────────────────────┐   │
│  │ TiktokVideoProcessingService (Step 4 - AI)                  │   │
│  │  • FFmpeg frames + audio  • LLM Gateway transcription       │   │
│  │  • Vision model analysis  • Property details extraction     │   │
│  └──────────────────────────────────────────────────────────────┘   │
│                                                                       │
│  ┌──────────────────────────────────────────────────────────────┐   │
│  │ Existing HouseHunta Agents (Step 5 integration)              │   │
│  │  • LlmGateway  • PropertyExtractionWorker  • DuplicateDetect │   │
│  │  • Creator Outreach  • Property models  • Media storage      │   │
│  └──────────────────────────────────────────────────────────────┘   │
│                                                                       │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐              │
│  │ MySQL        │  │ Redis        │  │ Filesystem   │              │
│  │ (hh_tiktok_*)│  │ (cache/queue)│  │ (secure media│              │
│  │              │  │              │  │  outside root)│              │
│  └──────────────┘  └──────────────┘  └──────────────┘              │
└─────────────────────────────────────────────────────────────────────┘
```

---

## 3. Backend Selection Rationale

### Primary: yt-dlp (Unlicense / Public Domain)
- **Most actively maintained**: 24,035+ commits, 18k forks, 205k stars
- **Richest feature set**: metadata extraction (`--dump-json`), date filtering (`--dateafter`/`--datebefore`), cookies/auth, FFmpeg post-processing, thumbnails, carousels, profiles
- **Most permissive licence**: Unlicense — no attribution requirement, no copyleft, commercially safe
- **Battle-tested**: supports TikTok and thousands of other sites

### Alternatives (replaceable via `ExternalDownloaderBackend`)

| Backend | Licence | Strength | Weakness |
|---------|---------|----------|----------|
| tt-dlp | MIT | Stdlib-only (no deps), queue-native, stable profile identity | Low activity (13 commits), no JSON metadata output, no date filtering |
| rapidok | MIT | Concurrent downloads, archive-based re-download prevention | Low activity (9 commits), is itself a yt-dlp wrapper (adds little over primary) |

### Not used: nqrwhal/tiktok-dlp
- No LICENSE file found (cannot verify compliance)
- Node.js + Next.js stack incompatible with HouseHunta's Java backend
- Duplicates yt-dlp functionality

---

## 4. Component Responsibilities

### TiktokMediaAcquisitionService (Step 2)
Common interface with operations:
- `downloadVideo(url)`, `downloadProfile(username)`, `downloadCarousel(url)`
- `extractMetadata(url)`, `getThumbnail(url)`, `getDownloadStatus(jobId)`

Implemented by `DefaultTiktokMediaAcquisitionService`. Jobs are persisted to `hh_tiktok_download_jobs` and processed by `DownloadQueueWorker` (Spring `@Scheduled`).

### ExternalDownloaderBackend (pluggable)
- `YtDlpBackend` (primary, `@Component("ytDlpBackend")`)
- `TtDlpBackend` (alternative, `@Component("ttDlpBackend")`)
- `RapidokBackend` (alternative, `@Component("rapidokBackend")`)

Backend selection is runtime-configurable; yt-dlp is preferred when available.

### TiktokMediaStorage (Step 2)
- Stages downloads per-job in `/var/househunt/tiktok-media/staging/<jobId>/`
- Moves completed files to secure storage `/var/househunt/tiktok-media/yyyy/MM/dd/<jobId>/`
- Only relative paths persisted to DB; absolute paths resolved at runtime
- Path-traversal protection: served files must resolve within storage root
- Cleanup policy: staging files older than 72 hours removed

### TiktokDiscoveryService (Step 3)
- `discoverByUsername/Hashtag/Keyword` — TikTok Research API if configured, else manual intake
- `registerManualUrl` — authorised URL intake (always available)
- `processPendingDiscoveries` — `@Scheduled` worker
- **No media download** — discovery is metadata-only

### TiktokVideoProcessingService (Step 4)
- FFmpeg frame extraction + audio extraction
- LLM Gateway transcription + vision analysis + property extraction
- Sends `ExtractionResult` to HouseHunta property extraction pipeline

### Admin Controllers (Steps 2, 3, 4, 5)
- `TiktokMediaAcquisitionController` — download jobs, media files, backends, secure media serving
- `TiktokDiscoveryController` — discovery targets, Research API queries, providers

---

## 5. Data Flow

```
1. Admin registers TikTok URL/username via REST (manual intake or Research API)
   → TiktokDiscoveryTarget created (PENDING)

2. Discovery worker runs Research API query (if configured)
   → discovered video URLs registered as manual intake candidates

3. Admin triggers download via REST
   → TiktokMediaAcquisitionJob created (PENDING) in hh_tiktok_download_jobs

4. DownloadQueueWorker picks up job, invokes selected backend (yt-dlp)
   → media staged, then moved to secure storage
   → TiktokMediaFile records created (authorizationVerified=FALSE)

5. Admin authorizes media (authorizationVerified=TRUE)
   → media becomes eligible for AI processing

6. TiktokVideoProcessingService processes media:
   FFmpeg frames → FFmpeg audio → LLM transcription → LLM vision → property details
   → TiktokVideoProcessingJob record
   → ExtractionResult sent to PropertyExtractionWorker

7. Existing HouseHunta agents process the extraction:
   DuplicateDetectionWorker → Property Intelligence Agent → Creator Outreach Agent
```

---

## 6. Security & Compliance Boundaries

- **Cookies**: stored server-side (`tiktok.downloader.cookies-file`), never transmitted to clients
- **Research API token**: stored server-side (`tiktok.research.api.access-token`), disabled by default
- **Authorisation gate**: `authorizationVerified` must be explicitly set before media can be processed or served
- **No bypass**: donor tools are invoked with standard options only; no attempts to bypass privacy controls, age gates, or regional restrictions
- **Media served only through authenticated admin endpoints** with path-traversal protection

---

## 7. Deployment Dependencies

| Dependency | Purpose | Install |
|------------|---------|---------|
| yt-dlp executable | Primary downloader | `pip install yt-dlp` or binary |
| FFmpeg + ffprobe | Frame/audio extraction (Step 4) | `apt install ffmpeg` |
| Python 3.11+ | tt-dlp / rapidok backends (alternatives) | system Python |
| MySQL | Job/media/discovery metadata | existing HouseHunta DB |
| Redis | caching / token blacklist | existing HouseHunta Redis |

See `DEPLOYMENT.md` for full deployment instructions.