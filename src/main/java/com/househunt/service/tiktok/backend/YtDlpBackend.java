package com.househunt.service.tiktok.backend;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.model.enums.tiktok.DownloadBackend;
import com.househunt.service.tiktok.DownloadProgress;
import com.househunt.service.tiktok.DownloadedFile;
import com.househunt.service.tiktok.ExternalDownloaderBackend;
import com.househunt.service.tiktok.ProgressListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component("ytDlpBackend")
public class YtDlpBackend implements ExternalDownloaderBackend {

    private static final Pattern PROGRESS_PATTERN = Pattern.compile(
            "\\[download\\]\\s+(\\d+(?:\\.\\d+)?)%\\s+of\\s+(.+?)\\s+at\\s+(.+?)\\s+ETA\\s+(.+)");
    private static final Pattern THUMBNAIL_PATTERN = Pattern.compile(
            "Writing thumbnail to:\\s*(.+)");
    private static final Pattern DESTINATION_PATTERN = Pattern.compile(
            "Destination:\\s*(.+)");

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${tiktok.downloader.yt-dlp.path:yt-dlp}")
    private String ytDlpPath;

    @Value("${tiktok.downloader.cookies-file:}")
    private String cookiesFile;

    @Value("${tiktok.downloader.retries:3}")
    private Integer retries;

    @Value("${tiktok.downloader.fragment-retries:3}")
    private Integer fragmentRetries;

    @Value("${tiktok.downloader.sleep-interval:2}")
    private Double sleepInterval;

    @Value("${tiktok.downloader.max-sleep-interval:5}")
    private Double maxSleepInterval;

    @Value("${tiktok.downloader.throttled-rate:0}")
    private String throttledRate;

    private volatile boolean availableChecked = false;
    private volatile boolean available = false;

    @PostConstruct
    public void init() {
        probe();
    }

    @Override
    public DownloadBackend backend() {
        return DownloadBackend.YT_DLP;
    }

    @Override
    public String displayName() {
        return "yt-dlp";
    }

    @Override
    public boolean isAvailable() {
        if (!availableChecked) {
            probe();
        }
        return available;
    }

    public void probe() {
        try {
            ProcessBuilder pb = new ProcessBuilder(ytDlpPath, "--version");
            pb.redirectErrorStream(true);
            Process process = pb.start();
            boolean finished = process.waitFor(java.time.Duration.ofSeconds(10));
            available = finished && process.exitValue() == 0;
        } catch (Exception e) {
            log.debug("yt-dlp not available: {}", e.getMessage());
            available = false;
        }
        availableChecked = true;
        log.info("yt-dlp backend availability: {}", available);
    }

    @Override
    public Map<String, Object> extractMetadata(String url) {
        List<String> cmd = new ArrayList<>();
        cmd.add(ytDlpPath);
        cmd.add("--dump-json");
        cmd.add("--no-download");
        addCookies(cmd);
        cmd.add(url);

        try {
            Process process = runProcess(cmd, null);
            String stdout = readStream(process.getInputStream());
            process.waitFor();

            if (process.exitValue() != 0) {
                String stderr = readStream(process.getErrorStream());
                throw new IllegalStateException("yt-dlp metadata extraction failed (exit " +
                        process.exitValue() + "): " + stderr);
            }

            Map<String, Object> result = new LinkedHashMap<>();
            JsonNode node = objectMapper.readTree(stdout);
            result.put("id", text(node, "id"));
            result.put("title", text(node, "title"));
            result.put("description", text(node, "description"));
            result.put("uploader", text(node, "uploader"));
            result.put("uploader_id", text(node, "uploader_id"));
            result.put("upload_date", text(node, "upload_date"));
            result.put("duration", num(node, "duration"));
            result.put("view_count", num(node, "view_count"));
            result.put("like_count", num(node, "like_count"));
            result.put("comment_count", num(node, "comment_count"));
            result.put("thumbnail", text(node, "thumbnail"));
            result.put("extractor", text(node, "extractor"));
            result.put("webpage_url", text(node, "webpage_url"));
            result.put("formats", node.path("formats"));
            result.put("thumbnails", node.path("thumbnails"));
            return result;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to extract metadata from " + url, e);
        }
    }

    private void addCookies(List<String> cmd) {
        if (cookiesFile != null && !cookiesFile.isBlank()) {
            cmd.add("--cookies");
            cmd.add(cookiesFile);
        }
    }

    private void addRateLimiting(List<String> cmd) {
        if (sleepInterval != null && sleepInterval > 0) {
            cmd.add("--sleep-interval");
            cmd.add(String.format("%.1f", sleepInterval));
        }
        if (maxSleepInterval != null && maxSleepInterval > 0) {
            cmd.add("--max-sleep-interval");
            cmd.add(String.format("%.1f", maxSleepInterval));
        }
        if (throttledRate != null && !throttledRate.isBlank() && !throttledRate.equals("0")) {
            cmd.add("--throttled-rate");
            cmd.add(throttledRate);
        }
    }

    private Process runProcess(List<String> cmd, ProgressListener listener) throws IOException {
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true);
        return pb.start();
    }

    private String readStream(InputStream stream) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }

    private static Double parseDouble(String s) {
        try { return Double.parseDouble(s); } catch (NumberFormatException e) { return 0.0; }
    }

    private static String text(JsonNode node, String field) {
        JsonNode n = node.path(field);
        return n.isMissingNode() || n.isNull() ? null : n.asText();
    }

    private static Long num(JsonNode node, String field) {
        JsonNode n = node.path(field);
        return n.isMissingNode() || n.isNull() ? null : n.asLong();
    }

    @Override
    public List<DownloadedFile> download(String url, File stagingDir, ProgressListener listener) {
        List<DownloadedFile> files = new ArrayList<>();
        try {
            Files.createDirectories(stagingDir.toPath());
            List<String> cmd = new ArrayList<>();
            cmd.add(ytDlpPath);
            cmd.add("--no-part");
            cmd.add("--no-overwrites");
            cmd.add("--continue");
            cmd.add("--retries");
            cmd.add(retries.toString());
            cmd.add("--fragment-retries");
            cmd.add(fragmentRetries.toString());
            cmd.add("--output");
            cmd.add(stagingDir.getAbsolutePath() + File.separator + "%(id)s.%(ext)s");
            cmd.add("--print");
            cmd.add("after_move:filepath");
            cmd.add("--print");
            cmd.add("after_move:id");
            cmd.add("--print");
            cmd.add("after_move:extractor");
            cmd.add("--print");
            cmd.add("after_move:title");
            cmd.add("--print");
            cmd.add("after_move:uploader");
            cmd.add("--print");
            cmd.add("after_move:upload_date");
            cmd.add("--print");
            cmd.add("after_move:duration");
            cmd.add("--print");
            cmd.add("after_move:view_count");
            cmd.add("--print");
            cmd.add("after_move:like_count");
            cmd.add("--print");
            cmd.add("after_move:comment_count");
            cmd.add("--print");
            cmd.add("after_move:thumbnail");
            addCookies(cmd);
            addRateLimiting(cmd);
            cmd.add("--newline");
            cmd.add(url);
            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.directory(stagingDir);
            pb.redirectErrorStream(false);
            Process process = pb.start();

            StreamReader stderrReader = new StreamReader(process.getErrorStream(), line -> {
                DownloadProgress progress = parseProgress(line);
                if (progress != null && listener != null) {
                    listener.onProgress(progress);
                }
            });
            StreamReader stdoutReader = new StreamReader(process.getInputStream(), line -> {
                DownloadedFile file = parseDownloadRecord(line, stagingDir);
                if (file != null) {
                    files.add(file);
                }
            });
            Thread stderrThread = new Thread(stderrReader);
            Thread stdoutThread = new Thread(stdoutReader);
            stderrThread.start();
            stdoutThread.start();
            boolean finished = process.waitFor(java.time.Duration.ofMinutes(30));
            if (!finished) {
                process.destroyForcibly();
                throw new IllegalStateException("yt-dlp download timed out for: " + url);
            }
            stderrThread.join(5000);
            stdoutThread.join(5000);
            if (process.exitValue() != 0 && files.isEmpty()) {
                throw new IllegalStateException("yt-dlp download failed (exit " + process.exitValue() + ") for: " + url);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Download interrupted for: " + url, e);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to run yt-dlp for: " + url, e);
        }
        return files;
    }

    @Override
    public DownloadedFile downloadThumbnail(String url, File stagingDir) {
        try {
            Files.createDirectories(stagingDir.toPath());
            List<String> cmd = new ArrayList<>();
            cmd.add(ytDlpPath);
            cmd.add("--write-thumbnail");
            cmd.add("--skip-download");
            cmd.add("--output");
            cmd.add(stagingDir.getAbsolutePath() + File.separator + "%(id)s");
            addCookies(cmd);
            cmd.add(url);
            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.directory(stagingDir);
            pb.redirectErrorStream(true);
            Process process = pb.start();
            boolean finished = process.waitFor(java.time.Duration.ofMinutes(5));
            if (!finished) {
                process.destroyForcibly();
                throw new IllegalStateException("Thumbnail download timed out for: " + url);
            }
            File[] thumbs = stagingDir.listFiles((dir, name) ->
                    name.matches(".*\\.(jpg|jpeg|png|webp)"));
            if (thumbs != null && thumbs.length > 0) {
                File thumb = thumbs[0];
                return new DownloadedFile(
                        thumb,
                        extractPostId(thumb.getName()),
                        "THUMBNAIL",
                        url,
                        null,
                        thumb.length(),
                        "image/" + getExtension(thumb.getName()),
                        null, null, null, null,
                        null, null, null, null, null, null
                );
            }
            return null;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to download thumbnail for: " + url, e);
        }
    }

    private DownloadProgress parseProgress(String line) {
        if (line == null) return null;
        Matcher m = PROGRESS_PATTERN.matcher(line);
        if (m.find()) {
            DownloadProgress p = new DownloadProgress();
            p.setPercent(parseDouble(m.group(1)).intValue());
            p.setMessage(line.trim());
            p.setSpeed(m.group(3));
            p.setEta(m.group(4));
            return p;
        }
        return null;
    }

    private DownloadedFile parseDownloadRecord(String line, File stagingDir) {
        if (line == null || line.isBlank()) return null;
        String trimmed = line.trim();
        File file = new File(trimmed);
        if (!file.exists()) {
            file = new File(stagingDir, trimmed);
        }
        if (!file.exists()) return null;
        String name = file.getName();
        String postId = extractPostId(name);
        String mediaType = inferMediaType(name);
        String mimeType = mimeFor(name);
        return new DownloadedFile(
                file,
                postId,
                mediaType,
                null,
                null,
                file.length(),
                mimeType,
                null, null, null, null,
                null, null, null, null, null, null
        );
    }

    private String extractPostId(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot > 0) {
            String id = filename.substring(0, dot);
            if (id.matches("\\d{9,}")) {
                return id;
            }
        }
        return null;
    }

    private String inferMediaType(String filename) {
        String ext = getExtension(filename).toLowerCase();
        return switch (ext) {
            case "mp4", "webm", "mkv", "mov", "avi" -> "VIDEO";
            case "jpg", "jpeg", "png", "webp" -> "IMAGE";
            case "mp3", "m4a", "wav", "aac" -> "AUDIO";
            default -> "VIDEO";
        };
    }

    private String getExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return dot > 0 ? filename.substring(dot + 1) : "";
    }

    private String mimeFor(String filename) {
        String ext = getExtension(filename).toLowerCase();
        return switch (ext) {
            case "mp4" -> "video/mp4";
            case "webm" -> "video/webm";
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            case "webp" -> "image/webp";
            case "mp3" -> "audio/mpeg";
            case "m4a" -> "audio/mp4";
            default -> "application/octet-stream";
        };
    }

    private static class StreamReader implements Runnable {
        private final InputStream stream;
        private final java.util.function.Consumer<String> callback;

        StreamReader(InputStream stream, java.util.function.Consumer<String> callback) {
            this.stream = stream;
            this.callback = callback;
        }

        @Override
        public void run() {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    callback.accept(line);
                }
            } catch (IOException e) {
                log.debug("Stream reader ended: {}", e.getMessage());
            }
        }
    }

}