package com.househunt.service.tiktok;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Thin wrapper around the FFmpeg CLI for TikTok video processing (Step 4).
 *
 * Responsibilities:
 *  1. Extract frames at a configurable interval (e.g. 1 frame every 5 seconds)
 *  2. Extract audio track to WAV/MP3 for transcription
 *  3. Probe video metadata (duration, dimensions)
 *
 * FFmpeg is a system dependency, NOT bundled with HouseHunta. It must be
 * installed on the host (see DEPLOYMENT.md). All FFmpeg invocations are
 * subprocess calls; no FFmpeg source code is copied into HouseHunta.
 */
@Slf4j
@Component
public class FfmpegUtils {

    @Value("${tiktok.video.ffmpeg-path:ffmpeg}")
    private String ffmpegPath;

    @Value("${tiktok.video.frames-dir:/var/househunt/tiktok-media/frames}")
    private String framesDir;

    @Value("${tiktok.video.audio-dir:/var/househunt/tiktok-media/audio}")
    private String audioDir;

    @Value("${tiktok.video.frame-interval-seconds:5}")
    private Integer frameIntervalSeconds;

    @Value("${tiktok.video.max-frames:20}")
    private Integer maxFrames;

    private volatile boolean availableChecked = false;
    private volatile boolean available = false;

    @PostConstruct
    public void init() {
        probe();
        try {
            Files.createDirectories(Paths.get(framesDir));
            Files.createDirectories(Paths.get(audioDir));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create FFmpeg work directories", e);
        }
    }

    public boolean isAvailable() {
        if (!availableChecked) {
            probe();
        }
        return available;
    }

    public void probe() {
        try {
            ProcessBuilder pb = new ProcessBuilder(ffmpegPath, "-version");
            pb.redirectErrorStream(true);
            Process p = pb.start();
            boolean finished = p.waitFor(10, TimeUnit.SECONDS);
            available = finished && p.exitValue() == 0;
        } catch (Exception e) {
            log.debug("FFmpeg not available: {}", e.getMessage());
            available = false;
        }
        availableChecked = true;
        log.info("FFmpeg availability: {}", available);
    public List<String> extractFrames(Path videoFile, String jobId) throws IOException, InterruptedException {
        if (!isAvailable()) {
            throw new IllegalStateException("FFmpeg is not available on this host");
        }

        Path outputDir = Paths.get(framesDir, jobId);
        Files.createDirectories(outputDir);

        String outputPattern = outputDir.resolve("frame_%04d.jpg").toAbsolutePath().toString();

        List<String> cmd = new ArrayList<>();
        cmd.add(ffmpegPath);
        cmd.add("-hide_banner");
        cmd.add("-loglevel");
        cmd.add("error");
        cmd.add("-i");
        cmd.add(videoFile.toAbsolutePath().toString());
        cmd.add("-vf");
        cmd.add(String.format("fps=1/%d", frameIntervalSeconds));
        cmd.add("-frames:v");
        cmd.add(String.valueOf(maxFrames));
        cmd.add("-q:v");
        cmd.add("2");
        cmd.add("-y");
        cmd.add(outputPattern);

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String output = readStream(p.getInputStream());
        boolean finished = p.waitFor(10, TimeUnit.MINUTES);

        if (!finished) {
            p.destroyForcibly();
            throw new IllegalStateException("FFmpeg frame extraction timed out for: " + videoFile);
        }
        if (p.exitValue() != 0) {
            throw new IllegalStateException("FFmpeg frame extraction failed (exit " +
                    p.exitValue() + "): " + output);
        }

        List<String> frames = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(outputDir, "frame_*.jpg")) {
            for (Path f : stream) {
                frames.add(f.toAbsolutePath().toString());
            }
        }
        frames.sort(Comparator.naturalOrder());
        log.info("Extracted {} frames from {} into {}", frames.size(), videoFile, outputDir);
        return frames;
    }

    public String extractAudio(Path videoFile, String jobId) throws IOException, InterruptedException {
        if (!isAvailable()) {
            throw new IllegalStateException("FFmpeg is not available on this host");
        }

        Path outputDir = Paths.get(audioDir, jobId);
        Files.createDirectories(outputDir);

        Path audioFile = outputDir.resolve("audio.wav").toAbsolutePath();

        List<String> cmd = new ArrayList<>();
        cmd.add(ffmpegPath);
        cmd.add("-hide_banner");
        cmd.add("-loglevel");
        cmd.add("error");
        cmd.add("-i");
        cmd.add(videoFile.toAbsolutePath().toString());
        cmd.add("-vn");
        cmd.add("-acodec");
        cmd.add("pcm_s16le");
        cmd.add("-ar");
        cmd.add("16000");
        cmd.add("-ac");
        cmd.add("1");
        cmd.add("-y");
        cmd.add(audioFile.toString());

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String output = readStream(p.getInputStream());
        boolean finished = p.waitFor(10, TimeUnit.MINUTES);

        if (!finished) {
            p.destroyForcibly();
            throw new IllegalStateException("FFmpeg audio extraction timed out for: " + videoFile);
        }
        if (p.exitValue() != 0) {
            throw new IllegalStateException("FFmpeg audio extraction failed (exit " +
                    p.exitValue() + "): " + output);
        }

        log.info("Extracted audio from {} to {}", videoFile, audioFile);
        return audioFile.toAbsolutePath().toString();
    }

    public Double probeDuration(Path videoFile) throws IOException, InterruptedException {
        String probePath = ffmpegPath.equals("ffmpeg") ? "ffprobe" : ffmpegPath.replace("ffmpeg", "ffprobe");
        List<String> cmd = new ArrayList<>();
        cmd.add(probePath);
        cmd.add("-v");
        cmd.add("error");
        cmd.add("-show_entries");
        cmd.add("format=duration");
        cmd.add("-of");
        cmd.add("default=noprint_wrappers=1:nokey=1");
        cmd.add(videoFile.toAbsolutePath().toString());

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String output = readStream(p.getInputStream());
        p.waitFor();

        try {
            return Double.parseDouble(output.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String readStream(InputStream stream) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }

    public String getFramesDir() {
        return framesDir;
    }

    public String getAudioDir() {
        return audioDir;
    }

}

    }
