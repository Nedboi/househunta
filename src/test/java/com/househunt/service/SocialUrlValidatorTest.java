package com.househunt.service;

import com.househunt.model.enums.SocialPlatform;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SocialUrlValidatorTest {

    private final SocialUrlValidator validator = new SocialUrlValidator();

    @Test
    void detectsPlatforms() {
        assertEquals(SocialPlatform.TIKTOK, validator.detectPlatform("https://www.tiktok.com/@x/video/1"));
        assertEquals(SocialPlatform.FACEBOOK, validator.detectPlatform("https://facebook.com/x"));
        assertEquals(SocialPlatform.INSTAGRAM, validator.detectPlatform("https://instagram.com/x"));
        assertEquals(SocialPlatform.OTHER, validator.detectPlatform("https://example.com/x"));
    }

    @Test
    void rejectsNonHttpScheme() {
        assertThrows(IllegalArgumentException.class, () -> validator.validate("ftp://example.com/x"));
        assertThrows(IllegalArgumentException.class, () -> validator.validate("file:///etc/passwd"));
    }

    @Test
    void rejectsLocalhostAndPrivateHosts() {
        assertThrows(IllegalArgumentException.class, () -> validator.validate("http://localhost/x"));
        assertThrows(IllegalArgumentException.class, () -> validator.validate("http://127.0.0.1/x"));
        assertThrows(IllegalArgumentException.class, () -> validator.validate("http://192.168.1.1/x"));
        assertThrows(IllegalArgumentException.class, () -> validator.validate("http://10.0.0.1/x"));
        assertThrows(IllegalArgumentException.class, () -> validator.validate("http://169.254.169.254/latest/meta-data"));
    }

    @Test
    void rejectsBlank() {
        assertThrows(IllegalArgumentException.class, () -> validator.validate(""));
    }
}