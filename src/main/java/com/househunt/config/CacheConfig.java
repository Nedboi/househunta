package com.househunt.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Cache Configuration for Swipe Engine
 * 
 * Configures caching for the swipe queue with:
 * - Caffeine cache backend (in-memory)
 * - TTL (Time To Live) for cache entries
 * - Maximum cache size
 */
@Configuration
@EnableCaching
@Slf4j
public class CacheConfig {

        public static final String SWIPE_QUEUE_CACHE = "swipeQueueCache";
        public static final String SWIPED_TENANTS_CACHE = "swipedTenantsCache";
        // HIGH-2 FIX: Add more cache names for expanded caching
        public static final String USER_PROFILE_CACHE = "userProfileCache";
        public static final String TENANT_PROFILE_CACHE = "tenantProfileCache";
        public static final String LANDLORD_PROFILE_CACHE = "landlordProfileCache";
        public static final String PROPERTY_CACHE = "propertyCache";
        public static final String LOCATION_HIERARCHY_CACHE = "locationHierarchyCache";
        public static final String TENANT_SCORES_CACHE = "tenantScoresCache";
        public static final String LANDLORD_MATCHES_CACHE = "landlordMatchesCache";
        public static final String TENANT_MATCHES_CACHE = "tenantMatchesCache";
        public static final String TENANT_SWIPE_QUEUE_CACHE = "tenantSwipeQueueCache";

        // Cache TTL in minutes
        private static final int CACHE_TTL_MINUTES = 5;
        private static final int PROFILE_CACHE_TTL_MINUTES = 10;
        private static final int LOCATION_CACHE_TTL_MINUTES = 60;

        // Maximum number of entries in cache
        private static final int MAX_CACHE_SIZE = 100;
        private static final int MAX_PROFILE_CACHE_SIZE = 500;

        /**
         * Configure Caffeine cache manager with TTL and size limits
         * HIGH-2 FIX: Expanded caching for user profiles, properties, locations
         */
        @Bean
        @Primary
        public CacheManager cacheManager() {
                log.info("Initializing Caffeine cache manager with expanded caching");

                CaffeineCacheManager cacheManager = new CaffeineCacheManager();
                cacheManager.setCaffeine(Caffeine.newBuilder()
                                .expireAfterWrite(CACHE_TTL_MINUTES, TimeUnit.MINUTES)
                                .maximumSize(MAX_CACHE_SIZE)
                                .recordStats());

                // Register all cache names
                cacheManager.setCacheNames(java.util.Arrays.asList(
                                SWIPE_QUEUE_CACHE,
                                SWIPED_TENANTS_CACHE,
                                USER_PROFILE_CACHE,
                                TENANT_PROFILE_CACHE,
                                LANDLORD_PROFILE_CACHE,
                                PROPERTY_CACHE,
                                LOCATION_HIERARCHY_CACHE,
                                TENANT_SCORES_CACHE,
                                LANDLORD_MATCHES_CACHE,
                                TENANT_MATCHES_CACHE,
                                TENANT_SWIPE_QUEUE_CACHE));

                return cacheManager;
        }

        /**
         * HIGH-2 FIX: Separate cache manager for profiles with longer TTL
         */
        @Bean("profileCacheManager")
        public CacheManager profileCacheManager() {
                log.info("Initializing profile cache manager with TTL: {} minutes", PROFILE_CACHE_TTL_MINUTES);

                CaffeineCacheManager cacheManager = new CaffeineCacheManager();
                cacheManager.setCaffeine(Caffeine.newBuilder()
                                .expireAfterWrite(PROFILE_CACHE_TTL_MINUTES, TimeUnit.MINUTES)
                                .maximumSize(MAX_PROFILE_CACHE_SIZE)
                                .recordStats());

                return cacheManager;
        }

        /**
         * HIGH-2 FIX: Separate cache manager for locations with very long TTL
         */
        @Bean("locationCacheManager")
        public CacheManager locationCacheManager() {
                log.info("Initializing location cache manager with TTL: {} minutes", LOCATION_CACHE_TTL_MINUTES);

                CaffeineCacheManager cacheManager = new CaffeineCacheManager();
                cacheManager.setCaffeine(Caffeine.newBuilder()
                                .expireAfterWrite(LOCATION_CACHE_TTL_MINUTES, TimeUnit.MINUTES)
                                .maximumSize(50)
                                .recordStats());

                return cacheManager;
        }
}
