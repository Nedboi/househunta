package com.househunt.service.tiktok;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.dto.ai.AiImage;
import com.househunt.dto.ai.LlmResponse;
import com.househunt.dto.hh.ExtractionResult;
import com.househunt.model.entity.tiktok.TiktokMediaFile;
import com.househunt.model.entity.tiktok.TiktokVideoProcessingJob;
import com.househunt.model.enums.tiktok.VideoProcessingJobStatus;
import com.househunt.repository.tiktok.TiktokMediaFileRepository;
import com.househunt.repository.tiktok.TiktokVideoProcessingJobRepository;
import com.househunt.service.ai.gateway.LlmGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TiktokVideoProcessingService {

    private final TiktokVideoProcessingJobRepository jobRepository;
    private final TiktokMediaFileRepository mediaFileRepository;
    private final FfmpegUtils ffmpeg;
    private final LlmGateway llmGateway;
    private final ObjectMapper objectMapper;

    @Value("${tiktok.video.transcription-task-key:tiktok_transcription}")
    private String transcriptionTaskKey;

    @Value("${tiktok.video.vision-task-key:tiktok_vision_analysis}")
    private String visionTaskKey;

    @Value("${tiktok.video.property-extraction-task-key:tiktok_property_extraction}")
    private String propertyExtractionTaskKey;

    @Transactional
    public Long processMedia(Long mediaFileId) {
        TiktokMediaFile media = mediaFileRepository.findById(mediaFileId)
                .orElseThrow(() -> new IllegalArgumentException("Media file not found: " + mediaFileId));

        if (!Boolean.TRUE.equals(media.getAuthorizationVerified())) {
            throw new IllegalStateException("Media file " + mediaFileId + " is not authorised for processing");
        }

        if (jobRepository.findByMediaFileIdAndStatus(mediaFileId, VideoProcessingJobStatus.COMPLETED).size() > 0) {
            log.info("Media file {} already processed, skipping", mediaFileId);
            return jobRepository.findByMediaFileId(mediaFileId)
                    .orElseThrow(() -> new IllegalStateException("No processing job for media file " + mediaFileId))
                    .getId();
        }

        TiktokVideoProcessingJob job = TiktokVideoProcessingJob.builder()
                .mediaFileId(mediaFileId)
                .downloadJobId(media.getDownloadJob() != null ? media.getDownloadJob().getId() : null)
                .status(VideoProcessingJobStatus.PENDING)
                .step("QUEUED")
                .progressPercent(0)
                .progressMessage("Queued for AI video processing")
                .build();

        job = jobRepository.save(job);
        log.info("Created TikTok video processing job {} for media file {}", job.getId(), mediaFileId);
        return job.getId();
    }

    @Async("taskExecutor")
    @Transactional
    public void processJob(TiktokVideoProcessingJob job) {
        if (job.getStatus() != VideoProcessingJobStatus.PENDING) {
            return;
        }

        TiktokMediaFile media = mediaFileRepository.findById(job.getMediaFileId())
                .orElseThrow(() -> new IllegalArgumentException("Media file not found: " + job.getMediaFileId()));

        try {
            job.setStatus(VideoProcessingJobStatus.PROCESSING);
            job.setStep("EXTRACTING_FRAMES");
            job.setProgressPercent(10);
            job.setProgressMessage("Extracting frames with FFmpeg");
            jobRepository.save(job);

            File mediaFile = new File(media.getStoragePath());
            if (!mediaFile.exists()) {
                mediaFile = Paths.get(media.getStoragePath()).toFile();
            }

            List<String> framePaths = ffmpeg.extractFrames(mediaFile.toPath(), String.valueOf(job.getId()));
            job.setFramesExtracted(framePaths.size());

            job.setStep("EXTRACTING_AUDIO");
            job.setProgressPercent(30);
            job.setProgressMessage("Extracting audio with FFmpeg");
            jobRepository.save(job);

            String audioPath = ffmpeg.extractAudio(mediaFile.toPath(), String.valueOf(job.getId()));
            job.setAudioExtracted(true);

            job.setStep("TRANSCRIBING");
            job.setProgressPercent(50);
            job.setProgressMessage("Transcribing speech via LLM Gateway");
            jobRepository.save(job);

            String transcription = null;
            if (audioPath != null) {
                LlmResponse transcribeResp = llmGateway.generate(
                        transcriptionTaskKey,
                        "You are a professional transcriptionist. Transcribe the audio content into text.",
                        "Audio file: " + audioPath,
                        "text"
                );
                transcription = transcribeResp.getContent();
                job.setTranscription(transcription);
            }

            job.setStep("VISION_ANALYSIS");
            job.setProgressPercent(70);
            job.setProgressMessage("Analysing frames with vision model");
            jobRepository.save(job);

            String visionAnalysis = analyseFramesWithVision(framePaths);
            job.setVisionAnalysis(visionAnalysis);

            job.setStep("PROPERTY_EXTRACTION");
            job.setProgressPercent(85);
            job.setProgressMessage("Extracting property details via LLM Gateway");
            jobRepository.save(job);

            ExtractionResult propertyDetails = extractPropertyDetails(transcription, visionAnalysis, framePaths);
            job.setPropertyDetails(objectMapper.writeValueAsString(propertyDetails));

            job.setStep("COMPLETED");
            job.setProgressPercent(100);
            job.setProgressMessage("AI video processing completed");
            job.setStatus(VideoProcessingJobStatus.COMPLETED);
            job.setCompletedAt(LocalDateTime.now());
            jobRepository.save(job);

            log.info("Video processing job {} completed", job.getId());

        } catch (Exception e) {
            log.error("Video processing job {} failed: {}", job.getId(), e.getMessage(), e);
            job.setStatus(VideoProcessingJobStatus.FAILED);
            job.setErrorMessage(e.getMessage());
            job.setCompletedAt(LocalDateTime.now());
            jobRepository.save(job);
        }
    }

    private String analyseFramesWithVision(List<String> framePaths) throws Exception {
        if (framePaths == null || framePaths.isEmpty()) {
            return "No frames extracted for vision analysis.";
        }

        List<AiImage> images = new ArrayList<>();
        int limit = Math.min(5, framePaths.size());
        for (int i = 0; i < limit; i++) {
            images.add(AiImage.builder()
                    .type("image_url")
                    .url(framePaths.get(i))
                    .detail("low")
                    .mimeType("image/jpeg")
                    .build());
        }

        LlmResponse response = llmGateway.generate(
                visionTaskKey,
                "You are a real estate vision analyst. Analyse frames from a TikTok property video.",
                "Analyse these " + images.size() + " frames for property details.",
                "json"
        );

        return response.getContent();
    }

    private ExtractionResult extractPropertyDetails(String transcription,
                                                    String visionAnalysis,
                                                    List<String> framePaths) throws Exception {

        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("Extract property details from this TikTok video analysis.\n\n");
        userPrompt.append("TRANSCRIPTION:\n").append(transcription == null ? "(none)" : transcription).append("\n\n");
        userPrompt.append("VISION ANALYSIS:\n").append(visionAnalysis == null ? "(none)" : visionAnalysis).append("\n\n");
        userPrompt.append("FRAMES EXTRACTED: ").append(framePaths == null ? 0 : framePaths.size()).append("\n\n");
        userPrompt.append("Return JSON with property details and overallConfidence 0-100.");

        LlmResponse response = llmGateway.generate(
                propertyExtractionTaskKey,
                "You are a property data extraction specialist. Return valid JSON only.",
                userPrompt.toString(),
                "json"
        );

        try {
            return objectMapper.readValue(response.getContent(), ExtractionResult.class);
        } catch (Exception e) {
            log.warn("Could not parse LLM JSON response: {}", e.getMessage());
            return ExtractionResult.builder()
                    .overallConfidence(new java.math.BigDecimal("30"))
                    .rawText(response.getContent())
                    .build();
        }
    }

    public List<TiktokVideoProcessingJob> listJobs(VideoProcessingJobStatus status) {
        return jobRepository.findAll().stream()
                .filter(j -> status == null || j.getStatus() == status)
                .collect(Collectors.toList());
    }

}