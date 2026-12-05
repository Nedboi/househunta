package com.househunt.service.tiktok;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.Iterator;

/**
 * Filesystem storage for acquired TikTok media.
 *
 * Files are staged in a temporary directory during download, then moved to a
 * secure storage directory located outside the webroot. Only relative storage
 * paths are persisted to the database; absolute paths are resolved at runtime.
 *
 * Storage layout (by date, to keep directories manageable):
 *   <storage-root>/yyyy/MM/dd/<jobId>/<postId>_<index>.<ext>
 */
@Slf4j
@Component
public class TiktokMediaStorage {

    @Value("${tiktok.media.storage-root:/var/househunt/tiktok-media}")
    private String storageRoot;

    @Value("${tiktok.media.staging-dir:/var/househunt/tiktok-media/staging}")
    private String stagingDir;

    private Path rootPath;
    private Path stagingPath;

    @PostConstruct
    public void init() {
        rootPath = Paths.get(storageRoot).toAbsolutePath().normalize();
        stagingPath = Paths.get(stagingDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(rootPath);
            Files.createDirectories(stagingPath);
            log.info("TikTok media storage root: {}", rootPath);
            log.info("TikTok media staging dir: {}", stagingPath);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot initialise TikTok media storage", e);
        }
    }

    public Path getRootPath() {
        return rootPath;
    }

    public Path getStagingPath() {
        return stagingPath;
    }

    /**
     * Resolve a staging directory for a specific job (isolated per job).
     */
    public Path stagingDirFor(Long jobId) throws IOException {
        Path dir = stagingPath.resolve(String.valueOf(jobId));
        Files.createDirectories(dir);
        return dir;
    }

    /**
     * Move a downloaded file from staging into secure, date-based storage.
     * Returns the relative storage path (suitable for persisting to DB).
     */
    public Path secureStore(Path sourceFile, Long jobId, String postId, int index) throws IOException {
        LocalDateTime now = LocalDateTime.now();
        String datePart = now.format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String ext = "";
        String name = sourceFile.getFileName().toString();
        int dot = name.lastIndexOf('.');
        if (dot > 0) {
            ext = name.substring(dot);
        }
        String safePostId = (postId == null || postId.isBlank()) ? "unknown" : postId;
        String fileName = safePostId + "_" + index + ext;

        Path targetDir = rootPath.resolve(datePart).resolve(String.valueOf(jobId));
        Files.createDirectories(targetDir);
        Path target = targetDir.resolve(fileName);

        // If a file already exists at target (duplicate prevention), keep the first
        if (Files.exists(target)) {
            log.warn("Duplicate media file already present, keeping existing: {}", target);
            return target;
        }

        Files.move(sourceFile, target, StandardCopyOption.ATOMIC_MOVE);
        log.info("Stored media {} -> {}", sourceFile, target);
        return target;
    }

    /**
     * Convert an absolute storage path to a relative path for DB storage.
     */
    public String toRelativePath(Path absolutePath) {
        return rootPath.relativize(absolutePath.normalize()).toString();
    }

    /**
     * Convert a relative DB path back to an absolute Path.
     */
    public Path toAbsolutePath(String relativePath) {
        return rootPath.resolve(relativePath).normalize();
    }

    /**
     * Cleanup staging directory for a job once processing is complete.
     */
    public void cleanupStaging(Long jobId) {
        try {
            Path dir = stagingPath.resolve(String.valueOf(jobId));
            if (Files.exists(dir)) {
                Files.walk(dir)
                        .sorted(Comparator.reverseOrder())
                        .forEach(p -> {
                            try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                        });
            }
        } catch (IOException ignored) {}
    }

    /**
     * Apply a cleanup policy: remove staged files older than maxAgeHours.
     */
    public int cleanupStagingOlderThan(int maxAgeHours) {
        java.util.concurrent.atomic.AtomicInteger removed = new java.util.concurrent.atomic.AtomicInteger(0);
        try (var stream = Files.list(stagingPath)) {
            Iterator<Path> it = stream.iterator();
            while (it.hasNext()) {
                Path dir = it.next();
                try {
                    BasicFileAttributes attrs = Files.readAttributes(dir, BasicFileAttributes.class);
                    long ageHours = java.time.Duration.between(
                            attrs.lastModifiedTime().toInstant(), java.time.Instant.now()).toHours();
                    if (ageHours > maxAgeHours) {
                        Files.walk(dir)
                                .sorted(Comparator.reverseOrder())
                                .forEach(p -> {
                                    try { Files.deleteIfExists(p); removed.incrementAndGet(); } catch (IOException ignored) {}
                                });
                    }
                } catch (IOException ignored) {}
            }
        } catch (IOException ignored) {}
        return removed.get();
    }
}
