# TikTok Donor Project Comparison Report

HouseHunta TikTok Media Acquisition Project — Step 1: Code Audit

Date: 2026-11-03
Scope: Six open-source TikTok-related repositories evaluated for integration suitability.

---

## Executive Summary

| # | Repository | Language | License | Status | Primary Value | Verdict |
|---|------------|----------|---------|--------|---------------|---------|
| 1 | yt-dlp/yt-dlp | Python | Unlicense (PD) | Active (24k+ commits) | Universal video/audio downloader, metadata extraction, FFmpeg post-processing | **RECOMMENDED — Primary backend** |
| 2 | bajaam/tt-dlp | Python | MIT | Low activity (13 commits) | Queue-based TikTok downloader, stdlib-only, stable profile identity | Alternative backend |
| 3 | miztizm/rapidok | Python | MIT | Low activity (9 commits) | Concurrent TikTok downloader built on yt-dlp, archive tracking | Alternative backend |
| 4 | drachrist/tiktok-research-tools | Python | MIT | Minimal (31 commits) | TikTok Research API GUI, metadata discovery only | Discovery reference |
| 5 | CybersecurityForDemocracy/tiktok-library | Python | MIT | Active (316 commits) | TikTok Research API client library, DB storage (SQLAlchemy/Alembic) | Discovery adapter reference |
| 6 | nqrwhal/tiktok-dlp | Node.js | *(no LICENSE found)* | Moderate (89 commits) | Self-hosted downloader + dashboard + Discord monitoring | Not recommended (no license) |

**Key finding:** No donor project can be imported as a Java library (HouseHunta is Java 24 Spring Boot). All donors are Python/Node.js CLI tools. The integration architecture therefore invokes donor executables as **replaceable subprocess backends** behind a common Java service interface. No donor source code is copied into HouseHunta; only executables are invoked and their output is consumed.

---

## Detailed Audit

### 1. yt-dlp/yt-dlp

**Programming language:** Python 3.11+

**Architecture:** Modular Python package (`yt_dlp/`): `YoutubeDL` core class, extractor plugin system (`yt_dlp/extractor/`), downloader (`yt_dlp/downloader/`), postprocessor framework (`yt_dlp/postprocessor/`), networking (`yt_dlp/networking/`), cookies subsystem. CLI entry point via `__main__.py`.

**Dependencies:** Python 3.11+. Optional: FFmpeg (for post-processing/merging/recoding), Mutagen (metadata embedding), pycryptodomex (DRM), websockets. No runtime dependencies required for basic download.

**License:** The Unlicense (public domain). Most permissive — no attribution requirement, no copyleft, safe for commercial use.

**Maintenance status:** **Very active.** 24,035 commits, 18k forks, 205k stars. Frequent releases. Actively maintains extractor for TikTok and thousands of other sites.

**Supported TikTok URL types:** `tiktok.com/@user/video/<id>`, `tiktok.com/@user/photo/<id>` (carousel), `tiktok.com/t/<id>` (short links), `vm.tiktok.com/`, and generic profile URLs. Extractor plugin system auto-detects suitable extractor per URL.

**Video downloading:** Yes — full video download with format selection, resume (`--continue`), `--no-part`, retries (`--retries`, `--fragment-retries`), throttling (`--throttled-rate`), sleep intervals (`--sleep-interval`), cookies (`--cookies`, `--cookies-from-browser`), output templates.

**Profile downloading:** Yes — yt-dlp treats profile URLs as playlists and downloads all videos.

**Metadata extraction:** Yes — `--dump-json --no-download` emits full metadata JSON (id, title, description, uploader, uploader_id, upload_date, duration, view_count, like_count, comment_count, thumbnail, formats, thumbnails, etc.). Also usable as a Java subprocess calling Python `YoutubeDL.extract_info(download=False)`.

**Date filtering:** Yes — `--dateafter` / `--datebefore` match filters.

**Queue support:** Native via batch file (`--batch-file`) or multiple URLs. No built-in job queue/database; HouseHunta provides job queue via `hh_tiktok_download_jobs` + `DownloadQueueWorker`.

**Database architecture:** None (filesystem-only). HouseHunta adds MySQL job/media tables.

**Integration complexity:** **Low.** Invoked as subprocess; `--dump-json` gives structured metadata; `--print after_move:filepath` emits downloaded file paths; FFmpeg post-processors available for frame/audio extraction.

**License compliance:** Public domain (Unlicense). No attribution required but we include it voluntarily.

---

### 2. bajaam/tt-dlp

**Programming language:** Python 3.10–3.14 (standard library only).

**Architecture:** Single-package (`src/tt_dlp/`): `client.py` (TikTok web HTTP client), `downloader.py` (profile discovery, stable identity, atomic downloads), `models.py` (Target, ProfileIdentity, MediaItem, Settings), `state.py` (profile store), `targets.py` (URL validation), `cli.py` (CLI), `config.py`.

**Dependencies:** None — Python standard library only (`urllib`, `http.cookiejar`, `re`, `json`, `pathlib`).

**License:** MIT (2026 tt-dlp contributors). Permissive — requires attribution/copyright notice preservation.

**Maintenance status:** Low activity — 13 commits, 4 stars, 1 fork, 1 open issue. Last activity sparse. No releases visible.

**Supported TikTok URL types:** Profiles (`@username`), userid, sec_uid, stable ttid identity (`ttid:<userid>:<secuid>`), short URLs, individual posts (`/video/<id>`, `/photo/<id>`, `/story/<id>`), rename-safe profile IDs.

**Video downloading:** Yes — direct media CDN download with resume (`.part` files), skip-completed, retry on transient failure.

**Profile downloading:** Yes — scans complete profile before queue, stable directory across username changes.

**Metadata extraction:** Limited — extracts post_id, description, video_urls, image_urls, author identity. No structured `--dump-json` equivalent.

**Date filtering:** No — no dateafter/datebefore support.

**Queue support:** Yes — built-in queue via `--queue-file`, `--limit`, `--sleep`. State persisted in profile store.

**Database architecture:** None — filesystem profile store (JSON/flat files).

**Integration complexity:** **Medium.** No JSON metadata output; would require parsing console output or modifying the tool. Fewer features than yt-dlp.

**License compliance:** MIT — must preserve copyright notice and include MIT license text.

---

### 3. miztizm/rapidok

**Programming language:** Python (wrapper around yt-dlp).

**Architecture:** `rapidok/main.py` — CLI with `argparse`, `concurrent.futures.ThreadPoolExecutor`, `yt_dlp` Python API, `tqdm`/`rich` progress, archive-based re-download prevention.

**Dependencies:** Python, `yt-dlp`, `tqdm`, `rich`, `requests`, `urllib3`.

**License:** MIT (original work xsrazy, modified 2025 miztizm). Fork of an earlier downloader. Requires attribution to both xsrazy and miztizm.

**Maintenance status:** Low activity — 9 commits, 17 stars, 1 fork. No recent releases.

**Supported TikTok URL types:** Individual video URLs, profile URLs (via `--profile`), batch links file (`--links`).

**Video downloading:** Yes — via yt-dlp, with/without watermark, concurrent workers (default 2, max recommended 5).

**Profile downloading:** Yes — `download_user_profile()`.

**Metadata extraction:** Yes — `extract_metadata()` extracts id, title, description, uploader, upload_date, stats from yt-dlp entry.

**Date filtering:** No — no dateafter/datebefore.

**Queue support:** Yes — `ThreadPoolExecutor` batch processing, `--archive` re-download prevention.

**Database architecture:** None — archive file (text) for re-download prevention.

**Integration complexity:** **Medium.** It is itself a yt-dlp wrapper; adds concurrency + archive but less metadata richness than direct yt-dlp.

**License compliance:** MIT — must preserve both copyright notices (xsrazy + miztizm).

---

### 4. drachrist/tiktok-research-tools

**Programming language:** Python (Streamlit GUI).

**Architecture:** Single-file Streamlit app (`tiktok_research_app.py`) + `requirements` (streamlit, requests).

**Dependencies:** Python, streamlit, requests.

**License:** MIT (2026 drchristlex / University of Birmingham).

**Maintenance status:** Minimal — 31 commits, 0 stars, 0 forks. Academic research tool.

**Supported TikTok URL types:** N/A — queries by username, hashtag, keyword, region, date range via Research API.

**Video downloading:** **No** — metadata only. README explicitly states: "Metadata only: the API provides video metadata but not video files or audio."

**Profile downloading:** No — user info via Research API only.

**Metadata extraction:** Yes — video/query, user/info, comment/list endpoints via TikTok Research API.

**Date filtering:** Yes — `start_date` / `end_date` parameters.

**Queue support:** No — single-shot GUI queries.

**Database architecture:** None — local presets JSON file; optional DB via upsert functions in CybersecurityForDemocracy library.

**Integration complexity:** **High for downloading** (no download capability). **Low for discovery reference** — documents Research API endpoints and response fields.

**License compliance:** MIT — attribution required.

**Important:** Requires approved TikTok Research API account (academic institutions only, 1,000 requests/day quota, commercial use restricted).

---

### 5. CybersecurityForDemocracy/tiktok-library

**Programming language:** Python 3.11+.

**Architecture:** Package (`src/tiktok_research_api_helper/`): `api_client.py` (TikTokApiRequestClient with tenacity retries), `query.py` (VideoQuery builder), `models.py` (SQLAlchemy models + Alembic migrations), `cli/`, `utils.py`, `region_codes.py`.

**Dependencies:** Python 3.11+, attrs, certifi, pendulum, requests, tenacity, yaml, sqlalchemy, alembic.

**License:** MIT (2025 Cybersecurity for Democracy). Permissive — attribution required.

**Maintenance status:** Active — 316 commits, 11 stars, 2 forks, 3 open issues. Published on PyPI (`tiktok_research_api_helper`).

**Supported TikTok URL types:** N/A — Research API queries by video_id, username, hashtag, keyword, region, date range.

**Video downloading:** **No** — metadata only.

**Profile downloading:** No — user info only.

**Metadata extraction:** Yes — full Research API video fields (id, video_description, create_time, region_code, share_count, view_count, like_count, comment_count, music_id, hashtag_names, username, effect_ids, voice_to_text, playlist_id).

**Date filtering:** Yes — `create_date` field with EQ/IN/GT/GTE/LT/LTE operations; `start_date`/`end_date` on video/query.

**Queue support:** No — pagination via `cursor`/`has_more`.

**Database architecture:** SQLAlchemy + Alembic migrations; `Crawl`, `Video`, `UserInfo`, `Comment` models with upsert functions.

**Integration complexity:** **Medium.** Reference implementation for Research API discovery adapter. HouseHunta's `TiktokResearchApiClient` (Java) mirrors its endpoint structure.

**License compliance:** MIT — attribution required.

**Important:** Requires approved TikTok Research API account (academic only, 1,000 req/day, commercial restrictions).

---

### 6. nqrwhal/tiktok-dlp

**Programming language:** Node.js (backend) + Next.js/React (web dashboard).

**Architecture:** `src/` (Node.js backend: download, discord, tiktok, platforms, state, http, util, cleanup) + `web/` (Next.js dashboard).

**Dependencies:** Node.js, yt-dlp, gallery-dl, ffmpeg, Docker, SQLite, Cloudflare.

**License:** **No LICENSE file found** (404 on raw.githubusercontent LICENSE). Repository metadata does not display a license.

**Maintenance status:** Moderate — 89 commits, 6 stars, 1 fork.

**Supported TikTok URL types:** TikTok, Instagram, X — via yt-dlp/gallery-dl.

**Video downloading:** Yes — via yt-dlp.

**Profile downloading:** Yes — full-profile imports, Discord monitoring.

**Metadata extraction:** Yes — via yt-dlp; SQLite stores metadata.

**Date filtering:** Via yt-dlp options.

**Queue support:** Yes — bounded workers, SQLite job state, `schema_migrations`.

**Database architecture:** SQLite with migration system.

**Integration complexity:** **High.** Node.js + Next.js stack incompatible with HouseHunta's Java backend. Would require running as separate service + HTTP bridge.

**License compliance:** **Cannot verify** — no LICENSE file. Do not integrate without resolving license.

**Verdict:** Not recommended — no verifiable license, wrong language stack, duplicates yt-dlp functionality.

---

## Licence Compliance Summary

| Donor | License | Attribution Required? | Copyleft? | Commercial Safe? |
|-------|---------|----------------------|-----------|------------------|
| yt-dlp | Unlicense (PD) | No (voluntary) | No | Yes |
| tt-dlp | MIT | Yes | No | Yes |
| rapidok | MIT | Yes (xsrazy + miztizm) | No | Yes |
| tiktok-research-tools | MIT | Yes | No | Yes* |
| tiktok-library | MIT | Yes | No | Yes* |
| tiktok-dlp (nqrwhal) | Unknown | Unknown | Unknown | No — unresolved |

\* Research API tools additionally restricted by TikTok Research API ToS (academic use, 1,000 req/day, no commercial use, no re-identification).

**Action:** All MIT-licensed donor attributions and license texts are preserved in `THIRD_PARTY_LICENSES/` (see deployment instructions). yt-dlp (Unlicense) requires no attribution but is acknowledged.

---

## Recommendation

**Primary backend: yt-dlp** — Unlicense, most actively maintained, richest metadata, date filtering, FFmpeg post-processing, cookies/auth, broad URL support.

**Alternatives (replaceable):** tt-dlp (stdlib-only, queue-native), rapidok (concurrent, archive-based).

**Discovery:** TikTok Research API (via CybersecurityForDemocracy/tiktok-library endpoint reference) if account available; otherwise manual URL intake.

**Not used:** nqrwhal/tiktok-dlp (no license, wrong stack).