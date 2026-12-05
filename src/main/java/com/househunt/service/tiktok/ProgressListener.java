package com.househunt.service.tiktok;

/**
 * Callback for incremental download progress.
 */
@FunctionalInterface
public interface ProgressListener {
    void onProgress(DownloadProgress progress);
}