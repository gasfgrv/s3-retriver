package com.gasfgrv.s3retriver.application.models;

import com.gasfgrv.s3retriver.domain.models.Product;

import java.time.Instant;
import java.util.Objects;

public record ProductCacheEntry(
        Product product,
        String eTag,
        Instant lastModified

) {

    public ProductCacheEntry {
        Objects.requireNonNull(product, "product cannot be null");
        Objects.requireNonNull(eTag, "eTag cannot be null");
        Objects.requireNonNull(lastModified, "lastModified cannot be null");
    }

}
