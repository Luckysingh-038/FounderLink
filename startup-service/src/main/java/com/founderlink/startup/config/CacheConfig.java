package com.founderlink.startup.config;

import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;

@Configuration
public class CacheConfig {

    @Bean
    public CacheManager cacheManager(
            RedisConnectionFactory connectionFactory) {

        // Redis cache configuration
        RedisCacheConfiguration config = RedisCacheConfiguration
            .defaultCacheConfig()
            // Cache expires after 10 minutes
            .entryTtl(Duration.ofMinutes(10))
            // Use String for keys
            .serializeKeysWith(
                RedisSerializationContext.SerializationPair
                    .fromSerializer(new StringRedisSerializer()))
            // Use JSON for values
            .serializeValuesWith(
                RedisSerializationContext.SerializationPair
                    .fromSerializer(
                        new GenericJackson2JsonRedisSerializer()))
            // Don't cache null values
            .disableCachingNullValues();

        return RedisCacheManager.builder(connectionFactory)
            .cacheDefaults(config)
            .withCacheConfiguration("startups", config)
            .withCacheConfiguration("startupById",
                config.entryTtl(Duration.ofMinutes(5)))
            .withCacheConfiguration("startupsByIndustry",
                config.entryTtl(Duration.ofMinutes(10)))
            .withCacheConfiguration("startupsByStage",
                config.entryTtl(Duration.ofMinutes(10)))
            .build();
    }
}