package com.gasfgrv.s3retriver.infra.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.gasfgrv.s3retriver.application.models.ProductCacheEntry;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

@Configuration
public class CaffeineConfig {

    @Bean
    Cache<String, ProductCacheEntry> productCache() {
        return Caffeine.newBuilder()
                .maximumSize(1L)
                .build();
    }

}
