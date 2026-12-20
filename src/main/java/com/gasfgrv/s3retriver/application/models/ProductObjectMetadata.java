package com.gasfgrv.s3retriver.application.models;

import java.time.Instant;
import java.util.Objects;

public record ProductObjectMetadata(
        String eTag,
        Instant lastModified
) {

    public ProductObjectMetadata {
        Objects.requireNonNull(eTag, "eTag cannot be null");
        Objects.requireNonNull(lastModified, "lastModified cannot be null");
    }

}
