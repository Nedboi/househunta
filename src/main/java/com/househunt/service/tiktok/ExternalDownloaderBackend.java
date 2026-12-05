package com.househunt.service.tiktok;

import com.househunt.model.enums.tiktok.DownloadBackend;
import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * Pluggable downloader backend abstraction. Each backend wraps an external
 * downloader (yt-dlp, tt-dlp, rapidok) invoked as a subprocess.
 */
public interface ExternalDownloaderBackend {

    DownloadBackend backend();

    /**
     * Whether the backend executable is available on this host.
     */
    boolean isAvailable();

    /**
     * Extract metadata for a URL without downloading.
     * Returns a normalised map of metadata fields.
     */
    Map<String, Object> extractMetadata(String url);

    /**
     * Download media to a staging directory. The caller is responsible for
     * moving completed files to secure storage.
     *
     * @param url          TikTok URL or username (for profiles)
     * @param stagingDir   directory to write downloaded files into
     * @param progressListener receives incremental progress updates
     * @return list of downloaded files with metadata
     */
    List<DownloadedFile> download(String url, File stagingDir, ProgressListener progressListener);

    /**
     * Download a single thumbnail to the staging directory.
     */
    DownloadedFile downloadThumbnail(String url, File stagingDir);

    /**
     * Friendly name for logging / UI.
     */
    String displayName();
}
