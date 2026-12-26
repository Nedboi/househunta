package com.househunt.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Fallback Redis bean configuration for LOCAL DEVELOPMENT only, where no Redis
 * server is running.
 *
 * <p>In production the application should use a real Redis (via
 * {@code spring.data.redis.host/port} and Spring Data Redis auto-configuration)
 * or leave this disabled. When disabled, Spring Data Redis auto-configuration
 * supplies the {@code RedisConnectionFactory}/{@code StringRedisTemplate} beans.
 *
 * <p>Enabled only when {@code app.redis.mock.enabled=true} (local dev default).
 */
@Configuration
@ConditionalOnProperty(name = "app.redis.mock.enabled", havingValue = "true")
public class MockRedisConfig {

    private static final Logger log = LoggerFactory.getLogger(MockRedisConfig.class);

    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        log.warn("Mock Redis enabled - connecting to localhost:6379. Token ops use try-catch fallbacks.");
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