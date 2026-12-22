package com.gasfgrv.s3retriver.application.models;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class ProductObjectMetadataTest {

    @Test
    void createsMetadataWithValues() {
        var modified = Instant.parse("2026-01-01T00:00:00Z");

        var result = new ProductObjectMetadata("etag", modified);

        assertThat(result.eTag()).isEqualTo("etag");
        assertThat(result.lastModified()).isEqualTo(modified);
    }

    @ParameterizedTest
    @NullSource
    void rejectsNullETag(String eTag) {
        assertThatNullPointerException()
                .isThrownBy(() -> new ProductObjectMetadata(eTag, Instant.EPOCH))
                .withMessage("eTag cannot be null");
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "etag", "another-etag" })
    void acceptsNonNullETags(String eTag) {
        var result = new ProductObjectMetadata(eTag, Instant.EPOCH);

        assertThat(result.eTag()).isEqualTo(eTag);
    }

}
