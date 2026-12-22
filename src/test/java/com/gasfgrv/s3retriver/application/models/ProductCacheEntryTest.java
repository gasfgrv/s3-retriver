package com.gasfgrv.s3retriver.application.models;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;

import com.gasfgrv.s3retriver.domain.models.Product;

class ProductCacheEntryTest {

    private final Product product = new Product("id", "name", "description", BigDecimal.ONE, true);

    @Test
    void createsEntryWithValues() {
        var modified = Instant.EPOCH;

        var result = new ProductCacheEntry(product, "etag", modified);

        assertThat(result.product()).isSameAs(product);
        assertThat(result.eTag()).isEqualTo("etag");
        assertThat(result.lastModified()).isEqualTo(modified);
    }

    @ParameterizedTest
    @NullSource
    void rejectsNullProduct(Product value) {
        assertThatNullPointerException()
                .isThrownBy(() -> new ProductCacheEntry(value, "etag", Instant.EPOCH))
                .withMessage("product cannot be null");
    }

    @ParameterizedTest
    @NullSource
    void rejectsNullETag(String eTag) {
        assertThatNullPointerException()
                .isThrownBy(() -> new ProductCacheEntry(product, eTag, Instant.EPOCH))
                .withMessage("eTag cannot be null");
    }

    @ParameterizedTest
    @NullSource
    void rejectsNullLastModified(Instant modified) {
        assertThatNullPointerException()
                .isThrownBy(() -> new ProductCacheEntry(product, "etag", modified))
                .withMessage("lastModified cannot be null");
    }

}
