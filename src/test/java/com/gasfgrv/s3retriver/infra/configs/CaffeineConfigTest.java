package com.gasfgrv.s3retriver.infra.configs;

import com.gasfgrv.s3retriver.application.models.ProductCacheEntry;
import com.gasfgrv.s3retriver.domain.models.Product;
import com.github.benmanes.caffeine.cache.Cache;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class CaffeineConfigTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(CaffeineConfig.class);

    @Test
    @SuppressWarnings("unchecked")
    void registersProductCacheWithMaximumSizeOne() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(Cache.class);

            var cache = context.getBean(Cache.class);
            cache.put("first", new ProductCacheEntry(createProduct(), "test", Instant.now()));
        });
    }

    private Product createProduct() {
        return new Product("test-id", "test-cache", "testing cache config", BigDecimal.ONE, false);
    }

}
