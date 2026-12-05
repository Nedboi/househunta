package com.househunt.security;

import org.springframework.stereotype.Component;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;

/**
 * XSS Sanitizer utility for cleaning user inputs
 * Prevents cross-site scripting attacks by sanitizing HTML content
 */
@Component
public class XssSanitizer {

    /**
     * Sanitize user input - removes all HTML tags
     * Use for plain text fields like names, bio, messages
     */
    public String sanitize(String input) {
        if (input == null) {
            return null;
        }
        return Jsoup.clean(input, Safelist.none());
    }

    /**
     * Sanitize with basic formatting allowed
     * Use for rich text fields that should allow basic formatting
     */
    public String sanitizeWithBasicFormatting(String input) {
        if (input == null) {
            return null;
        }
        return Jsoup.clean(input, Safelist.basic());
    }

    /**
     * Sanitize for use in HTML attributes
     */
    public String sanitizeForAttribute(String input) {
        if (input == null) {
            return null;
        }
        String cleaned = Jsoup.clean(input, Safelist.none());
        cleaned = cleaned.replace("'", "&#39;");
        cleaned = cleaned.replace("\"", "&#34;");
        return cleaned;
    }

    /**
     * Check if input contains potentially dangerous content
     */
    public boolean containsDangerousContent(String input) {
        if (input == null) {
            return false;
        }

        String lower = input.toLowerCase();
        return lower.contains("<script") ||
                lower.contains("javascript:") ||
                lower.contains("onload=") ||
                lower.contains("onerror=") ||
                lower.contains("onclick=") ||
                lower.contains("onmouseover=") ||
                lower.contains("eval(") ||
                lower.contains("expression(");
    }
}