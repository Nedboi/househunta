package com.househunt.service;

import com.househunt.model.enums.SocialPlatform;
import org.springframework.stereotype.Service;

import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Validates user-submitted social URLs and prevents SSRF (localhost, private
 * ranges, link-local, cloud metadata). Also detects the platform.
 */
@Service
public class SocialUrlValidator {

    private static final Pattern BLOCKED_HOST = Pattern.compile(
            "(^localhost$)|(^127\\.)|(^0\\.0\\.0\\.0$)|(^169\\.254\\.)|(^10\\.)|(^192\\.168\\.)|" +
            "(^172\\.(1[6-9]|2\\d|3[0-1])\\.)|(^::1$)|(\\.internal$)|(\\.local$)|(^metadata\\.)");

    public String validate(String raw) {
        if (raw == null || raw.isBlank())
            throw new IllegalArgumentException("URL is required");
        URI uri;
        try {
            uri = URI.create(raw.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid URL");
        }
        String scheme = uri.getScheme();
        if (scheme == null || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https")))
            throw new IllegalArgumentException("Only http/https URLs are allowed");
        String host = uri.getHost();
        if (host == null || host.isBlank())
            throw new IllegalArgumentException("URL host is required");
        host = host.toLowerCase(Locale.ROOT);
        if (BLOCKED_HOST.matcher(host).find())
            throw new IllegalArgumentException("URL resolves to a restricted host");

        // Resolve and block private/loopback/link-local IPs (DNS-rebinding guard)
        try {
            for (InetAddress addr : InetAddress.getAllByName(host)) {
                if (addr.isAnyLocalAddress() || addr.isLoopbackAddress() || addr.isLinkLocalAddress()
                        || addr.isSiteLocalAddress() || addr.isMulticastAddress())
                    throw new IllegalArgumentException("URL resolves to a restricted address");
            }
        } catch (UnknownHostException e) {
            throw new IllegalArgumentException("Unable to resolve URL host");
        }
        return uri.toString();
    }

    public SocialPlatform detectPlatform(String url) {
        String u = url == null ? "" : url.toLowerCase(Locale.ROOT);
        if (u.contains("tiktok.com")) return SocialPlatform.TIKTOK;
        if (u.contains("facebook.com") || u.contains("fb.com")) return SocialPlatform.FACEBOOK;
        if (u.contains("instagram.com")) return SocialPlatform.INSTAGRAM;
        return SocialPlatform.OTHER;
    }
}