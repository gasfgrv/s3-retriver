package com.gasfgrv.s3retriver.infra.outputs.cache.adapters;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gasfgrv.s3retriver.application.models.ProductCacheEntry;
import com.gasfgrv.s3retriver.domain.models.Product;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

class CaffeineProductCacheAdapterTest {

    private Cache<String, ProductCacheEntry> cache;
    private CaffeineProductCacheAdapter adapter;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        cache = mock(Cache.class);
        adapter = new CaffeineProductCacheAdapter(cache);
    }

    @Test
    void findReturnsCachedEntry() {
        var entry = entry();
        when(cache.getIfPresent("PRODUCT")).thenReturn(entry);

        var result = adapter.find();

        assertThat(result).containsSame(entry);
        verify(cache).getIfPresent("PRODUCT");
    }

    @Test
    void findReturnsEmptyWhenCacheMisses() {
        when(cache.getIfPresent("PRODUCT")).thenReturn(null);

        var result = adapter.find();

        assertThat(result).isEmpty();
    }

    @Test
    void saveStoresEntryUnderProductKey() {
        var entry = entry();

        adapter.save(entry);

        verify(cache).put("PRODUCT", entry);
    }

    @Test
    void caffeineCacheStoresOnlyOneEntry() {
        var realCache = Caffeine.newBuilder().maximumSize(1).<String, ProductCacheEntry>build();
        var realAdapter = new CaffeineProductCacheAdapter(realCache);
        var first = entry();
        var second = new ProductCacheEntry(product("second"), "etag-2", Instant.EPOCH);

        realAdapter.save(first);
        realAdapter.save(second);

        assertThat(realAdapter.find()).containsSame(second);
        assertThat(realCache.estimatedSize()).isEqualTo(1);
    }

    private static ProductCacheEntry entry() {
        return new ProductCacheEntry(product("id"), "etag", Instant.EPOCH);
    }

    private static Product product(String id) {
        return new Product(id, "name", "description", BigDecimal.ONE, true);
    }

}
