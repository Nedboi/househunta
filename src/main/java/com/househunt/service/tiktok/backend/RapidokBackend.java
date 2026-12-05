package com.househunt.service.tiktok.backend;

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
import java.util.*;

/**
 * Rapidok alternative backend.
 *
 * Rapidok (miztizm/rapidok) is an MIT-licensed concurrent TikTok downloader
 * built on Python and yt-dlp. It supports concurrent downloads, archive-based
 * re-download prevention, rate limiting, and watermark handling.
 *
 * HouseHunta invokes the rapidok executable as a subprocess; no donor source
 * code is copied into this project.
 */
@Slf4j
@Component("rapidokBackend")
public class RapidokBackend implements ExternalDownloaderBackend {

    @Value("${tiktok.downloader.rapidok.path:python -m rapidok}")
    private String rapidokCommand;

    @Value("${tiktok.downloader.cookies-file:}")
    private String cookiesFile;

    private volatile boolean availableChecked = false;
    private volatile boolean available = false;

    @PostConstruct
    public void init() {
        probe();
    }

    @Override
    public DownloadBackend backend() {
        return DownloadBackend.RAPIDOK;
    }

    @Override
    public String displayName() {
        return "rapidok";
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
            ProcessBuilder pb = new ProcessBuilder("python", "-m", "rapidok", "--help");
            pb.redirectErrorStream(true);
            Process p = pb.start();
            boolean finished = p.waitFor(java.time.Duration.ofSeconds(10));
            available = finished && p.exitValue() == 0;
        } catch (Exception e) {
            try {
                ProcessBuilder pb = new ProcessBuilder("rapidok", "--help");
                pb.redirectErrorStream(true);
                Process p = pb.start();
                boolean finished = p.waitFor(java.time.Duration.ofSeconds(10));
                available = finished && p.exitValue() == 0;
            } catch (Exception ex) {
                log.debug("rapidok not available: {}", ex.getMessage());
                available = false;
            }
        }
        availableChecked = true;
        log.info("rapidok backend availability: {}", available);
    }

    @Override
    public Map<String, Object> extractMetadata(String url) {
        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("id", null);
        meta.put("title", null);
        meta.put("description", null);
        meta.put("backend", "rapidok");
        meta.put("note", "rapidok is primarily a download tool; use yt-dlp backend for structured metadata");
        return meta;
    }

    @Override
    public List<DownloadedFile> download(String url, File stagingDir, ProgressListener listener) {
        List<DownloadedFile> files = new ArrayList<>();
        try {
            Files.createDirectories(stagingDir.toPath());
            File linksFile = new File(stagingDir, "links.txt");
            java.nio.file.Files.writeString(linksFile.toPath(), url + "\n");
            List<String> cmd = new ArrayList<>();
            cmd.add("python");
            cmd.add("-m");
            cmd.add("rapidok");
            cmd.add("--links");
            cmd.add(linksFile.getAbsolutePath());
            cmd.add("--output-dir");
            cmd.add(stagingDir.getAbsolutePath());
            cmd.add("--workers");
            cmd.add("2");
            cmd.add("--content-type");
            cmd.add("all");
            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.directory(stagingDir);
            pb.redirectErrorStream(true);
            Process p = pb.start();
            StreamReader reader = new StreamReader(p.getInputStream(), line -> {
                DownloadProgress prog = parseProgress(line);
                if (prog != null && listener != null) listener.onProgress(prog);
            });
            Thread t = new Thread(reader);
            t.start();
            boolean finished = p.waitFor(java.time.Duration.ofMinutes(30));
            t.join(5000);
            if (!finished) {
                p.destroyForcibly();
                throw new IllegalStateException("rapidok timed out for: " + url);
            }
            File[] produced = stagingDir.listFiles(File::isFile);
            if (produced != null) {
                for (File f : produced) {
                    if (f.getName().equals("links.txt")) continue;
                    files.add(new DownloadedFile(
                            f, extractPostId(f.getName()), inferMediaType(f.getName()),
                            null, null, f.length(), mimeFor(f.getName()),
                            null, null, null, null, null, null, null, null, null, null));
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("rapidok download failed for: " + url, e);
        }
        return files;
    }

    @Override
    public DownloadedFile downloadThumbnail(String url, File stagingDir) {
        return null;
    }

    private DownloadProgress parseProgress(String line) {
        if (line == null) return null;
        String l = line.trim();
        if (l.contains("%") || l.contains("Download Complete")) {
            DownloadProgress p = new DownloadProgress();
            p.setMessage(l);
            return p;
        }
        return null;
    }

    private String extractPostId(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot > 0) {
            String id = filename.substring(0, dot);
            if (id.matches("\\d{9,}")) return id;
        }
        return null;
    }

    private String inferMediaType(String filename) {
        String ext = getExtension(filename).toLowerCase();
        return switch (ext) {
            case "mp4", "webm", "mkv" -> "VIDEO";
            case "jpg", "jpeg", "png", "webp" -> "IMAGE";
            case "mp3", "m4a" -> "AUDIO";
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
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            case "webp" -> "image/webp";
            case "mp3" -> "audio/mpeg";
            case "m4a" -> "audio/mp4";
            default -> "application/octet-stream";
        };
    }

    @Slf4j
    private static class StreamReader implements Runnable {
        private final InputStream stream;
        private final java.util.function.Consumer<String> callback;

        StreamReader(InputStream stream, java.util.function.Consumer<String> callback) {
            this.stream = stream;
            this.callback = callback;
        }

        @Override
        public void run() {
            try (BufferedReader r = new BufferedReader(
                    new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = r.readLine()) != null) callback.accept(line);
            } catch (IOException ignored) {}
        }
    }
}

