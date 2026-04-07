package com.iset.phoneaccessories.config;

import org.springframework.boot.autoconfigure.cache.RedisCacheManagerBuilderCustomizer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;

import java.time.Duration;

@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public RedisCacheManagerBuilderCustomizer redisCacheManagerBuilderCustomizer() {
        return (builder) -> builder
                .withCacheConfiguration("accessories", cacheConfiguration(Duration.ofMinutes(10)))
                .withCacheConfiguration("brands", cacheConfiguration(Duration.ofMinutes(30)))
                .withCacheConfiguration("categories", cacheConfiguration(Duration.ofMinutes(30)))
                .withCacheConfiguration("accessories-by-brand", cacheConfiguration(Duration.ofMinutes(15)))
                .withCacheConfiguration("accessories-by-category", cacheConfiguration(Duration.ofMinutes(15)))
                .withCacheConfiguration("low-stock-items", cacheConfiguration(Duration.ofMinutes(5)));
    }

    private RedisCacheConfiguration cacheConfiguration(Duration duration) {
        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(duration);
    }
}
