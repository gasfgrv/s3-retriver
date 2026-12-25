package com.gasfgrv.s3retriver.integration.outputs.cache.adapters;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.gasfgrv.s3retriver.application.models.ProductCacheEntry;
import com.gasfgrv.s3retriver.domain.models.Product;
import com.gasfgrv.s3retriver.infra.configs.CaffeineConfig;
import com.gasfgrv.s3retriver.infra.outputs.cache.adapters.CaffeineProductCacheAdapter;

@SpringBootTest(classes = { CaffeineProductCacheAdapter.class, CaffeineConfig.class })
public class CaffeineProductCacheAdapterIT {

    @Autowired
    private CaffeineProductCacheAdapter caffeineProductCacheAdapter;

    @Test
    void findReturnsEmptyWhenCacheIsEmpty() {
        assertThat(caffeineProductCacheAdapter.find()).isEmpty();
    }

    @Test
    void findReturnsSavedEntry() {
        var entry = new ProductCacheEntry(
                new Product("12345", "Notebook", "Notebook para desenvolvimento", new BigDecimal("5999.99"), true),
                "etag", Instant.now());

        caffeineProductCacheAdapter.save(entry);

        assertThat(caffeineProductCacheAdapter.find()).contains(entry);
    }

}
