package com.househunt.service.hh;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.dto.hh.ExtractionResult;
import com.househunt.model.entity.Property;
import com.househunt.model.entity.hh.AiProcessingJob;
import com.househunt.model.entity.hh.ListingSourceLink;
import com.househunt.model.entity.hh.SeoArticle;
import com.househunt.model.entity.hh.SeoMetadata;
import com.househunt.model.enums.hh.SeoArticleStatus;
import com.househunt.repository.PropertyRepository;
import com.househunt.repository.hh.AiSettingRepository;
import com.househunt.repository.hh.AiWorkerLogRepository;
import com.househunt.repository.hh.ListingExtractionResultRepository;
import com.househunt.repository.hh.ListingSourceLinkRepository;
import com.househunt.repository.hh.SeoArticleRepository;
import com.househunt.repository.hh.SeoMetadataRepository;
import com.househunt.model.entity.hh.AiWorkerLog;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class SeoIntelligenceWorker {

    private final AiClientService aiClientService;
    private final PropertyRepository propertyRepository;
    private final SeoMetadataRepository seoMetadataRepository;
    private final SeoArticleRepository seoArticleRepository;
    private final AiSettingRepository aiSettingRepository;
    private final AiWorkerLogRepository workerLogRepository;
    private final ListingSourceLinkRepository listingSourceLinkRepository;
    private final ListingExtractionResultRepository extractionResultRepository;
    private final ObjectMapper objectMapper;

    public void process(AiProcessingJob job) {
        long startTime = System.currentTimeMillis();
        try {
            Property property = propertyRepository.findById(job.getPropertyId())
                    .orElseThrow(() -> new RuntimeException("Property not found: " + job.getPropertyId()));

            ExtractionResult er = fetchExtractionData(property);

            SeoMetadata metadata = generateSeoMetadata(property, er);
            seoMetadataRepository.save(metadata);

            boolean shouldGenerateArticle = er != null && hasSufficientInfoForArticle(er);
            if (shouldGenerateArticle) {
                SeoArticle article = generateSeoArticle(property, er);
                seoArticleRepository.save(article);
            }

            workerLogRepository.save(AiWorkerLog.builder()
                    .workerName("SeoIntelligenceWorker")
                    .jobId(job.getId())
                    .status(AiWorkerLog.LogStatus.SUCCESS)
                    .message("SEO generated for property " + property.getId() +
                            (shouldGenerateArticle ? " with article" : " (metadata only)"))
                    .executionTimeMs((int) (System.currentTimeMillis() - startTime))
                    .build());

        } catch (Exception e) {
            log.error("SEO generation failed for job {}: {}", job.getId(), e.getMessage(), e);
            workerLogRepository.save(AiWorkerLog.builder()
                    .workerName("SeoIntelligenceWorker")
                    .jobId(job.getId())
                    .status(AiWorkerLog.LogStatus.FAILURE)
                    .message(e.getMessage())
                    .executionTimeMs((int) (System.currentTimeMillis() - startTime))
                    .build());
            throw new RuntimeException("SEO generation failed", e);
        }
    }

    private ExtractionResult fetchExtractionData(Property property) {
        List<ListingSourceLink> links = listingSourceLinkRepository.findByPropertyId(property.getId());
        if (links.isEmpty()) return null;

        for (ListingSourceLink link : links) {
            if (link.getExtractionResultId() != null) {
                return extractionResultRepository.findById(link.getExtractionResultId())
                        .map(er -> {
                            try {
                                return objectMapper.readValue(er.getExtractedFields(), ExtractionResult.class);
                            } catch (Exception ex) {
                                return null;
                            }
                        })
                        .orElse(null);
            }
        }
        return null;
    }

    private SeoMetadata generateSeoMetadata(Property property, ExtractionResult er) {
        String title = property.getTitle();
        String slug = generateSlug(title);

        String seoTitle = title != null && title.length() > 60 ? title.substring(0, 57) + "..." : title;
        if (seoTitle == null) seoTitle = "Property Listing in " + property.getCity() + ", " + property.getState();

        String metaDescription = property.getDescription() != null ?
                property.getDescription().substring(0, Math.min(property.getDescription().length(), 160))
                : "View this " + property.getPropertyType() + " in " + property.getCity() + ". Available for " +
                  (property.getRentAmount() != null ? "₦" + property.getRentAmount().toBigInteger().toString() : "") + ".";

        String h1 = title != null ? title : property.getPropertyType() + " in " + property.getCity();

        String imageUrl = property.getVirtualTourUrl();
        if (imageUrl == null && property.getImages() != null) {
            try {
                List<String> imgs = objectMapper.readValue(property.getImages(),
                        objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
                if (!imgs.isEmpty()) imageUrl = imgs.get(0);
            } catch (Exception ignored) {}
        }

        return SeoMetadata.builder()
                .propertyId(property.getId())
                .slug(slug)
                .seoTitle(seoTitle)
                .metaDescription(metaDescription)
                .h1Heading(h1)
                .propertyDescriptionSeo(property.getDescription())
                .canonicalUrl("https://househunta.com.ng/properties/" + slug)
                .ogTitle(seoTitle)
                .ogDescription(metaDescription)
                .ogImageUrl(imageUrl)
                .structuredDataJson(generateStructuredData(property))
                .locationKeywords(generateLocationKeywords(property))
                .internalLinksJson(generateInternalLinks(property))
                .build();
    }

    private String generateStructuredData(Property property) {
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("@context", "https://schema.org");
            data.put("@type", "RealEstateListing");
            data.put("name", property.getTitle());
            data.put("description", property.getDescription());
            Map<String, Object> offers = new HashMap<>();
            offers.put("@type", "Offer");
            offers.put("price", property.getRentAmount());
            offers.put("priceCurrency", "NGN");
            offers.put("availability", "https://schema.org/InStock");
            data.put("offers", offers);
            Map<String, Object> address = new HashMap<>();
            address.put("@type", "PostalAddress");
            address.put("addressLocality", property.getCity());
            address.put("addressRegion", property.getState());
            address.put("streetAddress", property.getAddressLine1());
            data.put("address", address);
            Map<String, Object> GeoCoordinates = new HashMap<>();
            GeoCoordinates.put("@type", "GeoCoordinates");
            GeoCoordinates.put("latitude", property.getLatitude());
            GeoCoordinates.put("longitude", property.getLongitude());
            data.put("geo", GeoCoordinates);
            Map<String, Object> agent = new HashMap<>();
            agent.put("@type", "Person");
            agent.put("name", "HouseHunta Agent");
            data.put("agent", agent);

            return objectMapper.writeValueAsString(data);
        } catch (Exception e) {
            log.warn("Could not generate structured data: {}", e.getMessage());
            return null;
        }
    }

    private String generateLocationKeywords(Property property) {
        try {
            List<String> keywords = List.of(
                    property.getCity().toLowerCase() + " properties",
                    property.getPropertyType().name().toLowerCase() + " for rent in " + property.getCity().toLowerCase(),
                    "houses for sale in " + property.getState().toLowerCase(),
                    property.getCity().toLowerCase() + " " + property.getPropertyType().name().toLowerCase().replace("_", " ") + " rental"
            );
            return objectMapper.writeValueAsString(keywords);
        } catch (Exception e) {
            return "[]";
        }
    }

    private String generateInternalLinks(Property property) {
        try {
            List<String> links = List.of(
                    "/properties/" + generateSlug(property.getTitle()),
                    "/properties?city=" + property.getCity(),
                    "/properties?state=" + property.getState(),
                    "/agents"
            );
            return objectMapper.writeValueAsString(links);
        } catch (Exception e) {
            return "[]";
        }
    }

    private boolean hasSufficientInfoForArticle(ExtractionResult er) {
        boolean hasPrice = er.getFinancial() != null && er.getFinancial().getPrice() != null;
        boolean hasLocation = er.getLocation() != null && er.getLocation().getCity() != null;
        boolean hasBedrooms = er.getProperty() != null && er.getProperty().getBedrooms() != null;
        return hasPrice && hasLocation && hasBedrooms;
    }

    private SeoArticle generateSeoArticle(Property property, ExtractionResult er) {
        String baseSlug = generateSlug(property.getTitle()) + "-guide";

        String existing = seoArticleRepository.findBySlug(baseSlug) != null ? "-2" : "";
        String slug = baseSlug + existing;
        if (seoArticleRepository.findBySlug(slug) != null) {
            int i = 2;
            while (seoArticleRepository.findBySlug(baseSlug + "-" + i) != null) i++;
            slug = baseSlug + "-" + i;
        }

        String location = property.getCity() + ", " + property.getState();
        String propertyType = property.getPropertyType().name().replace("_", " ").toLowerCase();
        String bedrooms = property.getBedrooms() != null ? property.getBedrooms().toString() : "N/A";
        String price = property.getRentAmount() != null ? "₦" + property.getRentAmount().toBigInteger().toString() : "N/A";

        String title = "What to Know Before Renting a " + bedrooms + "-Bedroom " + propertyType + " in " + location;
        String focusKeyword = bedrooms + " bedroom " + propertyType + " for rent in " + property.getCity().toLowerCase();

        String content = generateArticleContent(property, er, location, propertyType, bedrooms, price);

        return SeoArticle.builder()
                .propertyId(property.getId())
                .title(title)
                .slug(slug)
                .content(content)
                .excerpt("Discover key insights about renting a " + bedrooms + "-bedroom " + propertyType +
                        " in " + location + ". Price: " + price + ".")
                .focusKeyword(focusKeyword)
                .metaTitle(title.length() > 60 ? title.substring(0, 57) + "..." : title)
                .metaDescription("Guide to renting a " + bedrooms + "-bedroom " + propertyType +
                        " in " + location + ". Learn about pricing, amenities, and what to look for.")
                .ogTitle(title)
                .ogDescription("A guide to renting in " + location)
                .canonicalUrl("https://househunta.com.ng/articles/" + slug)
                .status(SeoArticleStatus.PUBLISHED)
                .aiGenerated(true)
                .confidenceScore(BigDecimal.valueOf(0.85))
                .publishedAt(java.time.LocalDateTime.now())
                .build();
    }

    private String generateArticleContent(Property property, ExtractionResult er, String location,
                                          String propertyType, String bedrooms, String price) {
        StringBuilder sb = new StringBuilder();
        sb.append("<h2>").append(bedrooms).append("-Bedroom ").append(propertyType)
                .append(" for Rent in ").append(location).append("</h2>\n\n");
        sb.append("<p>Are you looking for a ").append(bedrooms).append("-bedroom ")
                .append(propertyType).append(" in ").append(location).append("? ");
        sb.append("This listing is currently available for <strong>").append(price).append("</strong> ");
        sb.append("and offers modern amenities in a prime location.</p>\n\n");

        sb.append("<h3>Key Features</h3>\n<ul>\n");
        if (property.getBedrooms() != null) sb.append("<li>").append(property.getBedrooms()).append(" bedrooms</li>\n");
        if (property.getBathrooms() != null) sb.append("<li>").append(property.getBathrooms()).append(" bathrooms</li>\n");
        if (property.getHasParking()) sb.append("<li>Parking available</li>\n");
        if (property.getHasAc()) sb.append("<li>Air conditioning</li>\n");
        if (property.getHasFurnished()) sb.append("<li>Furnished</li>\n");
        sb.append("</ul>\n\n");

        sb.append("<h3>Location Insights</h3>\n");
        sb.append("<p>").append(location).append(" is one of Nigeria's most sought-after areas ")
                .append("for property rentals. Known for its accessibility, infrastructure, ");
                sb.append("and proximity to commercial centers, it offers residents ");
                sb.append("a blend of urban convenience and residential comfort.</p>\n\n");

        sb.append("<h3>Rental Considerations</h3>\n");
        sb.append("<ul>\n");
        sb.append("<li><strong>Pricing:</strong> At ").append(price).append(", compare against market rates in ").append(location).append(".</li>\n");
        sb.append("<li><strong>Payment terms:</strong> Typically include first rent + deposit upfront.</li>\n");
        sb.append("<li><strong>Tenancy duration:</strong> Standard leases range from 1-3 years for rentals.</li>\n");
        sb.append("</ul>\n\n");

        sb.append("<h3>Enquire About This Property</h3>\n");
        sb.append("<p>For more information or to schedule a viewing, contact the listing agent ");
        sb.append("through HouseHunta. Our platform connects you directly with verified property professionals.</p>\n");

        return sb.toString();
    }

    private String generateSlug(String title) {
        if (title == null) return "property-" + System.currentTimeMillis();
        String slug = title.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
        return slug.length() > 250 ? slug.substring(0, 250) : slug;
    }
}
