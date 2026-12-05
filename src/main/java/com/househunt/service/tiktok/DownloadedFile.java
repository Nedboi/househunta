package com.househunt.service.tiktok;

import java.io.File;
import java.time.LocalDate;

/**
 * Result of a single downloaded file from a backend.
 */
public record DownloadedFile(
        File file,
        String postId,
        String mediaType,       // VIDEO, IMAGE, THUMBNAIL, AUDIO
        String originalUrl,
        String cdnUrl,
        Long fileSizeBytes,
        String mimeType,
        Integer durationSeconds,
        Integer width,
        Integer height,
        String description,
        String uploader,
        String uploaderId,
        LocalDate uploadDate,
        Long viewCount,
        Long likeCount,
        Long commentCount
) {}