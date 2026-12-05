package com.househunt.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Redis bean configuration for local development without a running Redis
 * server.
 * Creates the necessary beans so the application starts, with Redis operations
 * failing gracefully (handled by try-catch blocks in JwtTokenProvider).
 */
@Configuration
public class MockRedisConfig {

    private static final Logger log = LoggerFactory.getLogger(MockRedisConfig.class);

    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        log.warn("Redis not available - creating fallback connection factory. Token ops will use try-catch fallbacks.");
        LettuceConnectionFactory factory = new LettuceConnectionFactory("localhost", 6379);
        factory.setValidateConnection(false);
        return factory;
    }

    @Bean
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory connectionFactory) {
        StringRedisTemplate template = new StringRedisTemplate();
        template.setConnectionFactory(connectionFactory);
        template.afterPropertiesSet();
        return template;
    }
}