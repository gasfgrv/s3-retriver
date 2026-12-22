package com.gasfgrv.s3retriver.infra.outputs.cache.adapters;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.gasfgrv.s3retriver.application.models.ProductCacheEntry;
import com.gasfgrv.s3retriver.application.ports.out.ProductCachePort;
import com.github.benmanes.caffeine.cache.Cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class CaffeineProductCacheAdapter implements ProductCachePort {

    private static final String CACHE_KEY = "PRODUCT";

    private final Cache<String, ProductCacheEntry> cache;

    @Override
    public Optional<ProductCacheEntry> find() {
        log.info("Finding product in cache: {}", CACHE_KEY);
        return Optional.ofNullable(cache.getIfPresent(CACHE_KEY));
    }

    @Override
    public void save(ProductCacheEntry entry) {
        log.info("Saving product in cache: {}", CACHE_KEY);
        cache.put(CACHE_KEY, entry);
    }

}
