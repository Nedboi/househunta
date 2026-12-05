package com.househunt.controller.hh;

import com.househunt.model.entity.Property;
import com.househunt.model.entity.hh.SeoMetadata;
import com.househunt.model.entity.hh.SeoArticle;
import com.househunt.model.enums.hh.SeoArticleStatus;
import com.househunt.repository.PropertyRepository;
import com.househunt.repository.hh.SeoArticleRepository;
import com.househunt.repository.hh.SeoMetadataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/hh-intelligence")
@RequiredArgsConstructor
@Slf4j
public class SeoEndpointController {

    private final PropertyRepository propertyRepository;
    private final SeoMetadataRepository seoMetadataRepository;
    private final SeoArticleRepository seoArticleRepository;

    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    public String getSitemap() {
        LocalDate now = LocalDate.now();
        String dateStr = now.format(DateTimeFormatter.ISO_DATE);

        List<Property> properties = propertyRepository.findAllActiveAndAvailable();

        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");

        sb.append("  <url>\n");
        sb.append("    <loc>https://househunta.com.ng/</loc>\n");
        sb.append("    <lastmod>").append(dateStr).append("</lastmod>\n");
        sb.append("    <changefreq>daily</changefreq>\n");
        sb.append("    <priority>1.0</priority>\n");
        sb.append("  </url>\n");

        for (Property property : properties) {
            SeoMetadata metadata = seoMetadataRepository.findByPropertyId(property.getId()).orElse(null);
            String slug = metadata != null ? metadata.getSlug() : "property-" + property.getId();
            String loc = "https://househunta.com.ng/properties/" + slug;

            sb.append("  <url>\n");
            sb.append("    <loc>").append(escapeXml(loc)).append("</loc>\n");
            sb.append("    <lastmod>").append(dateStr).append("</lastmod>\n");
            sb.append("    <changefreq>daily</changefreq>\n");
            sb.append("    <priority>0.8</priority>\n");
            sb.append("  </url>\n");
        }

        List<SeoArticle> articles = seoArticleRepository.findByStatus(SeoArticleStatus.PUBLISHED);
        for (SeoArticle article : articles) {
            sb.append("  <url>\n");
            sb.append("    <loc>https://househunta.com.ng/articles/").append(article.getSlug()).append("</loc>\n");
            sb.append("    <lastmod>").append(dateStr).append("</lastmod>\n");
            sb.append("    <changefreq>weekly</changefreq>\n");
            sb.append("    <priority>0.6</priority>\n");
            sb.append("  </url>\n");
        }

        sb.append("</urlset>");
        return sb.toString();
    }

    @GetMapping(value = "/robots.txt", produces = MediaType.TEXT_PLAIN_VALUE)
    public String getRobotsTxt() {
        StringBuilder sb = new StringBuilder();
        sb.append("User-agent: *\n");
        sb.append("Allow: /\n");
        sb.append("Disallow: /api/\n");
        sb.append("Disallow: /admin/\n");
        sb.append("Disallow: /hh-intelligence/\n");
        sb.append("Disallow: /login\n");
        sb.append("Disallow: /register\n");
        sb.append("\n");
        sb.append("Sitemap: https://househunta.com.ng/api/v1/hh-intelligence/sitemap.xml\n");
        return sb.toString();
    }

    private String escapeXml(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
