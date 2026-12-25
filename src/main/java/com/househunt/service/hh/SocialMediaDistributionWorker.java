package com.househunt.service.hh;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.model.entity.Property;
import com.househunt.model.entity.hh.AiProcessingJob;
import com.househunt.model.entity.hh.AiWorkerLog;
import com.househunt.model.entity.hh.SocialAccount;
import com.househunt.model.entity.hh.SocialPost;
import com.househunt.model.entity.hh.SocialPublicationLog;
import com.househunt.model.enums.hh.SocialPlatform;
import com.househunt.model.enums.hh.SocialPostStatus;
import com.househunt.repository.PropertyRepository;
import com.househunt.repository.hh.AiSettingRepository;
import com.househunt.repository.hh.AiWorkerLogRepository;
import com.househunt.repository.hh.SocialAccountRepository;
import com.househunt.repository.hh.SocialPostRepository;
import com.househunt.repository.hh.SocialPublicationLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class SocialMediaDistributionWorker {

    private final AiClientService aiClientService;
    private final PropertyRepository propertyRepository;
    private final SocialAccountRepository socialAccountRepository;
    private final SocialPostRepository socialPostRepository;
    private final SocialPublicationLogRepository publicationLogRepository;
    private final AiSettingRepository aiSettingRepository;
    private final AiWorkerLogRepository workerLogRepository;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;

    public void process(AiProcessingJob job) {
        long startTime = System.currentTimeMillis();
        try {
            Property property = propertyRepository.findById(job.getPropertyId())
                    .orElseThrow(() -> new RuntimeException("Property not found: " + job.getPropertyId()));

            List<SocialAccount> accounts = socialAccountRepository.findByIsActiveTrue();
            if (accounts.isEmpty()) {
                log.warn("No active social accounts configured, creating draft posts for property {}", property.getId());
                for (SocialPlatform platform : SocialPlatform.values()) {
                    SocialPost post = generatePost(property, platform, null);
                    socialPostRepository.save(post);
                }
            } else {
                for (SocialAccount account : accounts) {
                    if (socialPostRepository.existsByPropertyIdAndPlatformAndStatus(
                            property.getId(), account.getPlatform(), SocialPostStatus.PUBLISHED)) {
                        continue;
                    }
                    SocialPost post = generatePost(property, account.getPlatform(), account);
                    socialPostRepository.save(post);
                }
            }

            workerLogRepository.save(AiWorkerLog.builder()
                    .workerName("SocialMediaDistributionWorker")
                    .jobId(job.getId())
                    .status(AiWorkerLog.LogStatus.SUCCESS)
                    .message("Social content generated for property " + property.getId())
                    .executionTimeMs((int) (System.currentTimeMillis() - startTime))
                    .build());

        } catch (Exception e) {
            log.error("Social distribution failed for job {}: {}", job.getId(), e.getMessage(), e);
            workerLogRepository.save(AiWorkerLog.builder()
                    .workerName("SocialMediaDistributionWorker")
                    .jobId(job.getId())
                    .status(AiWorkerLog.LogStatus.FAILURE)
                    .message(e.getMessage())
                    .executionTimeMs((int) (System.currentTimeMillis() - startTime))
                    .build());
            throw new RuntimeException("Social distribution failed", e);
        }
    }

    private SocialPost generatePost(Property property, SocialPlatform platform, SocialAccount account) {
        String caption;
        String headline;
        List<String> hashtags;
        String cta;

        switch (platform) {
            case FACEBOOK -> {
                headline = "New Listing: " + property.getTitle();
                caption = buildCaption(property, "facebook");
                hashtags = List.of("#HouseHunta", "#PropertyForRent", "#NigeriaRealEstate", "#HouseHunt");
                cta = "Contact us for more details!";
            }
            case INSTAGRAM -> {
                headline = property.getTitle();
                caption = buildCaption(property, "instagram");
                hashtags = List.of("#HouseHunta", "#NigeriaProperty", "#RentInNaija", "#FindYourHome",
                        "#" + property.getCity().replace(" ", "") + "Property",
                        "#NaijaRealEstate");
                cta = "Link in bio to enquire!";
            }
            case TIKTOK -> {
                headline = property.getTitle() + " | HouseHunta";
                caption = generateTikTokScript(property);
                hashtags = List.of("#HouseHunta", "#PropertyTour", "#NigeriaHomes", "#RentInNaija",
                        "#ForRent", "#HouseHunt");
                cta = "Tap to see more listings on HouseHunta!";
            }
            default -> {
                headline = property.getTitle();
                caption = "Property available in " + property.getCity();
                hashtags = List.of("#HouseHunta");
                cta = "Contact us!";
            }
        }

        String mediaUrls = getPropertyImages(property);
        LocalDateTime scheduledAt = calculateScheduledTime(platform);

        return SocialPost.builder()
                .propertyId(property.getId())
                .accountId(account != null ? account.getId() : null)
                .platform(platform)
                .postType(SocialPost.PostType.FEED)
                .caption(caption)
                .headline(headline)
                .hashtags(toJson(hashtags))
                .callToAction(cta)
                .mediaUrlsJson(mediaUrls)
                .scheduledAt(scheduledAt)
                .posted(false)
                .status(SocialPostStatus.SCHEDULED)
                .build();
    }

    private String buildCaption(Property property, String platform) {
        StringBuilder sb = new StringBuilder();
        sb.append("[House Icon] ").append(property.getTitle()).append("\n\n");
        sb.append("[Location] ").append(property.getCity()).append(", ").append(property.getState()).append("\n");
        if (property.getBedrooms() != null) sb.append("[Bed] ").append(property.getBedrooms()).append(" Bed");
        if (property.getBathrooms() != null) sb.append(" | [Bath] ").append(property.getBathrooms()).append(" Bath");
        sb.append("\n");
        if (property.getRentAmount() != null) {
            sb.append("[Money] #").append(property.getRentAmount().toBigInteger().toString()).append("/year");
            sb.append("\n");
        }
        sb.append("\n[Sparkles] Modern amenities and prime location.\n");
        sb.append("[Bookmark] Listed on HouseHunta - your trusted property platform.\n");
        sb.append("DM us or click the link to enquire!");
        return sb.toString();
    }

    private String generateTikTokScript(Property property) {
        StringBuilder sb = new StringBuilder();
        sb.append("TikTok Script for Property Tour:\n\n");
        sb.append("Slide 1: [Property exterior] \"Check out this beauty in ").append(property.getCity()).append("\"\n");
        sb.append("Slide 2: [Living room] \"").append(property.getBedrooms()).append(" bedrooms, ")
                .append(property.getBathrooms()).append(" bathrooms, all modern fixtures\"\n");
        if (property.getHasParking()) sb.append("Slide 3: [Garage] \"Covered parking included\"\n");
        if (property.getHasAc()) sb.append("Slide 4: [AC unit] \"Air conditioning throughout\"\n");
        sb.append("Final Slide: \"Book your viewing today via HouseHunta!\"\n\n");
        sb.append("Caption: New listing in ").append(property.getCity()).append(" - perfect for you!");
        return sb.toString();
    }

    private String getPropertyImages(Property property) {
        if (property.getImages() != null) {
            return property.getImages();
        }
        return "[]";
    }

    private LocalDateTime calculateScheduledTime(SocialPlatform platform) {
        String timeStr = switch (platform) {
            case FACEBOOK -> "18:00";
            case INSTAGRAM -> "12:00";
            case TIKTOK -> "19:00";
        };
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime target = now.withHour(Integer.parseInt(timeStr.substring(0, 2)))
                .withMinute(Integer.parseInt(timeStr.substring(3))).withSecond(0).withNano(0);
        if (target.isBefore(now)) target = target.plusDays(1);
        return target;
    }

    public boolean attemptPublish(SocialPost post) {
        SocialAccount account = post.getAccountId() != null ?
                socialAccountRepository.findById(post.getAccountId()).orElse(null) : null;
        if (account == null) {
            log.warn("Cannot publish post {}: no social account", post.getId());
            return false;
        }

        String endpoint = "https://graph.facebook.com/v19.0/" + account.getAccountIdExternal() + "/feed";

        Map<String, Object> payload = new HashMap<>();
        payload.put("message", post.getCaption());
        if (post.getMediaUrlsJson() != null && !post.getMediaUrlsJson().isBlank()) {
            try {
                List<String> urls = objectMapper.readValue(post.getMediaUrlsJson(),
                        objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
                if (!urls.isEmpty()) {
                    payload.put("picture", urls.get(0));
                }
            } catch (Exception ignored) {}
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(account.getAccessTokenEncrypted());

        try {
            ResponseEntity<JsonNode> response = restTemplate.exchange(
                    endpoint, HttpMethod.POST, new HttpEntity<>(payload, headers), JsonNode.class);

            JsonNode bodyNode = response.getBody();
            SocialPublicationLog pubLog = SocialPublicationLog.builder()
                    .postId(post.getId())
                    .status(SocialPublicationLog.PublicationStatus.ATTEMPTED)
                    .responseJson(bodyNode != null ? bodyNode.toString() : "{}")
                    .build();
            publicationLogRepository.save(pubLog);

            if (response.getStatusCode().is2xxSuccessful() && bodyNode != null) {
                post.setPosted(true);
                post.setStatus(SocialPostStatus.PUBLISHED);
                String postId = bodyNode.path("id").asText();
                post.setExternalPostId(postId);
                post.setExternalPostUrl("https://facebook.com/" + postId);
                socialPostRepository.save(post);

                pubLog.setStatus(SocialPublicationLog.PublicationStatus.SUCCESS);
                publicationLogRepository.save(pubLog);
                return true;
            }
        } catch (Exception e) {
            log.error("Social publishing failed: {}", e.getMessage(), e);
            publicationLogRepository.save(SocialPublicationLog.builder()
                    .postId(post.getId())
                    .status(SocialPublicationLog.PublicationStatus.FAILED)
                    .errorMessage(e.getMessage())
                    .build());
            post.setStatus(SocialPostStatus.FAILED);
            post.setFailureReason(e.getMessage());
            socialPostRepository.save(post);
        }
        return false;
    }

    private String toJson(List<String> list) {
        try {
            return objectMapper.writeValueAsString(list);
        } catch (Exception e) {
            return "[]";
        }
    }
}
