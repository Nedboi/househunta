package com.househunt.service;

import com.househunt.model.entity.WhatsAppMessageTemplate;
import com.househunt.repository.WhatsAppMessageTemplateRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Central template management: seeds branded HouseHunta templates and renders
 * {{variable}} placeholders.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WhatsAppTemplateService {

    private final WhatsAppMessageTemplateRepository templateRepository;

    private static final Pattern VAR = Pattern.compile("\\{\\{\\s*(\\w+)\\s*}}");

    /** Branded default templates keyed by template key. */
    private static final Map<String, String> DEFAULTS = new LinkedHashMap<>();

    static {
        DEFAULTS.put("welcome",
                "Hello {{name}}!\n\nWelcome to HouseHunta.\n\nYour property discovery journey starts here. "
                        + "Find your next home, connect with property owners and arrange inspections directly.\n\n"
                        + "Visit: {{platform_url}}");
        DEFAULTS.put("profile_completed",
                "Hello {{name}}!\n\nYour HouseHunta profile is now complete. You'll start receiving "
                        + "property recommendations that match your preferences.\n\n"
                        + "Visit: {{platform_url}}");
        DEFAULTS.put("property_like_owner",
                "Hello {{name}}!\n\nSomeone has expressed interest in your property.\n\n"
                        + "Property: {{property_name}}\nLocation: {{location}}\n\n"
                        + "A new renter has liked your listing.\n\n"
                        + "View interested renters: {{dashboard_url}}");
        DEFAULTS.put("property_match_tenant",
                "Hello {{name}}!\n\nGreat news! You have a new property match on HouseHunta.\n\n"
                        + "Property: {{property_name}}\nLocation: {{location}}\nRent: {{rental_price}}\n\n"
                        + "You can now connect with the property owner.\n\nView Match: {{match_url}}");
        DEFAULTS.put("property_match_owner",
                "Hello {{name}}!\n\nYou have a new qualified match on HouseHunta.\n\n"
                        + "Property: {{property_name}}\nRenter: {{renter_name}}\n\n"
                        + "View matched tenants: {{dashboard_url}}");
        DEFAULTS.put("new_message",
                "Hello {{name}}!\n\nYou have received a new message regarding:\n{{property_name}}\n\n"
                        + "Sender: {{sender_name}}\n\nOpen conversation: {{conversation_url}}");
        DEFAULTS.put("inspection_requested_owner",
                "Hello {{name}}!\n\nYou have received a property inspection request.\n\n"
                        + "Property: {{property_name}}\nRequested date: {{inspection_date}}\n"
                        + "Requested time: {{inspection_time}}\nRenter: {{renter_name}}\n\n"
                        + "Please visit your HouseHunta dashboard to respond.");
        DEFAULTS.put("inspection_requested_tenant",
                "Hello {{name}}!\n\nYour inspection request has been sent.\n\n"
                        + "Property: {{property_name}}\nRequested date: {{inspection_date}}\n"
                        + "Requested time: {{inspection_time}}\n\n"
                        + "We'll notify you once it's confirmed.");
        DEFAULTS.put("inspection_confirmed",
                "Hello {{name}}!\n\nYour inspection is confirmed.\n\n"
                        + "Property: {{property_name}}\nDate: {{inspection_date}}\nTime: {{inspection_time}}");
        DEFAULTS.put("inspection_rescheduled",
                "Hello {{name}}!\n\nYour inspection has been rescheduled.\n\n"
                        + "Property: {{property_name}}\nNew date: {{inspection_date}}\nNew time: {{inspection_time}}");
        DEFAULTS.put("inspection_cancelled",
                "Hello {{name}}!\n\nYour inspection has been cancelled.\n\nProperty: {{property_name}}");
        DEFAULTS.put("property_recommendation",
                "Hello {{name}}!\n\nWe found a property that matches your saved search preferences.\n\n"
                        + "Property: {{property_name}}\nLocation: {{location}}\nRent: {{rental_price}}\n\n"
                        + "View property: {{property_url}}");
        DEFAULTS.put("property_published",
                "Hello {{name}}!\n\nYour property has been published on HouseHunta.\n\n"
                        + "Property: {{property_name}}\nLocation: {{location}}");
        DEFAULTS.put("property_approved",
                "Hello {{name}}!\n\nYour property listing has been approved.\n\nProperty: {{property_name}}");
        DEFAULTS.put("property_rejected",
                "Hello {{name}}!\n\nYour property listing was not approved.\n\nProperty: {{property_name}}");
        DEFAULTS.put("listing_expiry",
                "Hello {{name}}!\n\nYour listing is approaching expiry.\n\nProperty: {{property_name}}\n"
                        + "Please renew it to keep receiving enquiries.");
        DEFAULTS.put("enquiry_owner",
                "Hello {{name}}!\n\nYou have a new rental enquiry.\n\nProperty: {{property_name}}\n"
                        + "Renter: {{renter_name}}");
        DEFAULTS.put("agent_assigned",
                "Hello {{name}}!\n\nA new property has been assigned to you.\n\nProperty: {{property_name}}");
    }

    @PostConstruct
    @Transactional
    public void seedDefaults() {
        int created = 0;
        for (Map.Entry<String, String> e : DEFAULTS.entrySet()) {
            if (!templateRepository.existsByTemplateKeyAndLanguage(e.getKey(), "en")) {
                templateRepository.save(WhatsAppMessageTemplate.builder()
                        .templateKey(e.getKey())
                        .templateName(e.getKey())
                        .language("en")
                        .category("UTILITY")
                        .body(e.getValue())
                        .build());
                created++;
            }
        }
        if (created > 0)
            log.info("Seeded {} default WhatsApp templates", created);
    }

    public String render(String templateKey, Map<String, String> variables) {
        String body = templateRepository.findByTemplateKeyAndLanguage(templateKey, "en")
                .map(WhatsAppMessageTemplate::getBody)
                .orElse(DEFAULTS.get(templateKey));
        if (body == null)
            return null;
        if (variables == null || variables.isEmpty())
            return body;
        Matcher m = VAR.matcher(body);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String key = m.group(1);
            String value = variables.getOrDefault(key, "");
            m.appendReplacement(sb, Matcher.quoteReplacement(value));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    public boolean exists(String templateKey) {
        return DEFAULTS.containsKey(templateKey)
                || templateRepository.existsByTemplateKeyAndLanguage(templateKey, "en");
    }
}