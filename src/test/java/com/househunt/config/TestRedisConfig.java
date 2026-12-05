package com.househunt.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.core.StringRedisTemplate;

import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;

/**
 * Test-only Redis configuration.
 *
 * Integration tests must not require a running Redis server. This provides a
 * lenient mock {@link StringRedisTemplate} (deep stubs so chained calls such as
 * {@code opsForValue().set(...)} are safe no-ops) that takes precedence over the
 * real connection factory created by {@link MockRedisConfig}.
 */
@TestConfiguration
public class TestRedisConfig {

    @Bean
    @Primary
    public StringRedisTemplate mockStringRedisTemplate() {
        return mock(StringRedisTemplate.class, RETURNS_DEEP_STUBS);
    }
}