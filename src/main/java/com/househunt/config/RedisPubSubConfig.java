package com.househunt.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis Pub/Sub configuration for distributed WebSocket messaging
 * Enables messages to be broadcast across multiple server instances
 */
@Configuration
public class RedisPubSubConfig {

    /**
     * Template for publishing messages to Redis
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());
        template.afterPropertiesSet();
        return template;
    }

    /**
     * Topic for broadcasting WebSocket messages
     */
    @Bean
    public ChannelTopic websocketTopic() {
        return new ChannelTopic("websocket: broadcast");
    }

    /**
     * Topic for match notifications
     */
    @Bean
    public ChannelTopic matchNotificationTopic() {
        return new ChannelTopic("notifications:matches");
    }

    /**
     * Topic for message notifications
     */
    @Bean
    public ChannelTopic messageNotificationTopic() {
        return new ChannelTopic("notifications:messages");
    }
}