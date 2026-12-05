# HouseHunta — cPanel Shared Hosting Deployment Guide

## Overview

| Component                 | Location                                                              |
| ------------------------- | --------------------------------------------------------------------- |
| Frontend (HTML/JS/CSS)    | `public_html/` or subdirectory via File Manager                       |
| Backend (Spring Boot JAR) | cPanel → **Setup Java App**                                           |
| Database                  | cPanel → **MySQL Databases** (already created: `hsemanag_househunta`) |

---

## Step 1 — Prepare the Backend JAR Locally

Run from the project root on your Windows machine:

```powershell
$env:JAVA_HOME = "C:\Users\flyte\.jdk\jdk-25.0.2"
.\mvnw.cmd clean package -DskipTests
```

Output: `target/househunt-backend-1.0.0.jar`

---

## Step 2 — Upload Files to cPanel

### 2a. Frontend

1. Open **cPanel → File Manager**
2. Navigate to `public_html/`
3. Upload the entire `webapp/` folder contents (all HTML/CSS/JS files and subdirectories)
4. **IMPORTANT**: The `.htaccess` file is included for URL rewriting, security headers, HTTPS redirection, caching and gzip compression. Make sure `.htaccess` is uploaded to `public_html/`.

### 2b. Backend JAR

1. In **File Manager**, create a folder outside public_html — e.g. `/home/hsemanag/househunta-app/`
2. Upload `target/househunt-backend-1.0.0.jar` into that folder

---

## Step 3 — Set Up Java Application in cPanel

1. Go to **cPanel → Setup Java App** (or "Manage Application")
2. Click **Create Application**
3. Fill in:

| Field                    | Value                                                    |
| ------------------------ | -------------------------------------------------------- |
| Java version             | 17 or 21 (check what your host provides)                 |
| Application root         | `/home/hsemanag/househunta-app`                          |
| Application URL          | `househunta.com.ng/api` (or leave blank if on port 8080) |
| Application startup file | `househunt-backend-1.0.0.jar`                            |
| Application Entry point  | _(leave blank for Spring Boot JAR)_                      |

4. Under **Environment Variables**, add ALL of the following:

| Variable                   | Value                                                                                                                              |
| -------------------------- | ---------------------------------------------------------------------------------------------------------------------------------- |
| `SPRING_PROFILES_ACTIVE`   | `prod`                                                                                                                             |
| `DB_HOST`                  | `localhost`                                                                                                                        |
| `DB_PORT`                  | `3306`                                                                                                                             |
| `DB_NAME`                  | `hsemanag_househunta`                                                                                                              |
| `DB_USERNAME`              | `hsemanag_encrease`                                                                                                                |
| `DB_PASSWORD`              | `Edudaddy123!?`                                                                                                                    |
| `JWT_SECRET`               | `910d40013e3d20386e227dcc843b8186cf29b3ac6eb48470ab301d6570564f72ad90a70828166a08986c80a8387700156e16a7224752ffb5d5feab5769fb3223` |
| `WHATSAPP_PHONE_NUMBER_ID` | `dev` _(replace with real value)_                                                                                                  |
| `WHATSAPP_ACCESS_TOKEN`    | `dev` _(replace with real value)_                                                                                                  |
| `WHATSAPP_BUSINESS_PHONE`  | `dev` _(replace with real value)_                                                                                                  |
| `GOOGLE_CLIENT_ID`         | _(add real Google OAuth client ID)_                                                                                                |
| `GOOGLE_CLIENT_SECRET`     | _(add real Google OAuth client secret)_                                                                                            |

5. Click **Create** / **Save** then **Start Application**

> **Port note**: cPanel Java apps typically run on a random high port behind an internal reverse proxy. The proxy forwards `yourdomain.com/api` → your Java app. You don't need to open port 8080 manually.

---

## Step 4 — API Configuration

The frontend (`webapp/js/api.js`) has been updated to automatically detect the environment:

- **Production** (`househunta.com.ng` or `www.househunta.com.ng`): Uses `/api/v1` relative path through cPanel's reverse proxy
- **Local development**: Connects to `localhost:8080/api/v1`

No manual edit to api.js is needed for production — it auto-detects the domain.

---

## Step 5 — Verify CORS Configuration

The production profile (`application-prod.properties`) already allows:

- `https://househunta.com.ng`
- `https://www.househunta.com.ng`
- `http://househunta.com.ng`
- `http://www.househunta.com.ng`

This is applied automatically when `SPRING_PROFILES_ACTIVE=prod`.

The `CorsConfig.java` now reads from the `cors.allowed-origins` property instead of using wildcards, ensuring proper CORS security in production.

---

## Step 6 — Verify the Database

The DB `hsemanag_househunta` must already exist in cPanel (it does).
Flyway will auto-run all migrations on first startup.

To verify DB user permissions (run in cPanel → phpMyAdmin):

```sql
SHOW GRANTS FOR 'hsemanag_encrease'@'localhost';
```

The user needs: `SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, DROP` on `hsemanag_househunta.*`

---

## Step 7 — Test the Deployment

After starting the app:

```bash
# Check the API is alive
curl https://househunta.com.ng/api/v1/auth/login \
  -X POST -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"wrong"}'
# Expected: 401 JSON, NOT a 502/404

# Check health endpoint
curl https://househunta.com.ng/api/actuator/health
# Expected: {"status":"UP"}
```

---

## Files Modified/Added for Production

### New Files:

| File                 | Purpose                                                           |
| -------------------- | ----------------------------------------------------------------- |
| `webapp/.htaccess`   | URL rewriting, HTTPS redirection, security headers, caching, gzip |
| `webapp/robots.txt`  | SEO - allow search engine crawling                                |
| `webapp/sitemap.xml` | SEO - sitemap for search engines                                  |

### Modified Files:

| File                                                 | Changes                                                                   |
| ---------------------------------------------------- | ------------------------------------------------------------------------- |
| `webapp/js/api.js`                                   | Auto-detects production vs dev environment for API URL                    |
| `src/main/resources/application.properties`          | Removed duplicate OAuth2 configuration                                    |
| `src/main/resources/application-prod.properties`     | Added SSL, compression, actuator, error handling, timezone, Tomcat tuning |
| `src/main/java/com/househunt/config/CorsConfig.java` | Uses `cors.allowed-origins` property instead of wildcard                  |

---

## Troubleshooting

| Problem                               | Fix                                                                                          |
| ------------------------------------- | -------------------------------------------------------------------------------------------- |
| 502 Bad Gateway                       | App not started — check cPanel Java App logs                                                 |
| `Access to fetch ... blocked by CORS` | Check that `SPRING_PROFILES_ACTIVE=prod` is set and your domain is in `cors.allowed-origins` |
| `Flyway: checksum mismatch`           | cPanel Java App env var: add `SPRING_FLYWAY_REPAIR=true` for first deploy, then remove       |
| `Unknown column` / JPA schema error   | Run all Flyway migrations. The app uses `ddl-auto=validate` in prod                          |
| App starts but login fails            | Check `JWT_SECRET` env var is set and at least 32 chars                                      |
| DB connection refused                 | Ensure `DB_HOST=localhost` (not `127.0.0.1`) — cPanel MySQL sockets use `localhost`          |
| `.htaccess` not working               | Ensure `AllowOverride` is enabled in Apache config (contact hosting support)                 |
| HTTPS redirection loop                | The .htaccess forces HTTPS. Ensure SSL certificate is installed for your domain              |

---

## File Upload Checklist

- [ ] `target/househunt-backend-1.0.0.jar` → `/home/hsemanag/househunta-app/`
- [ ] All `webapp/` contents → `public_html/`
- [ ] `.htaccess` uploaded to `public_html/`
- [ ] cPanel Java App created with all environment variables
- [ ] Java App started and showing status "Running"
- [ ] Test health endpoint: `https://househunta.com.ng/api/actuator/health`
