package com.gasfgrv.s3retriver.infra.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;
import java.time.Duration;
import java.util.Objects;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        S3 s3,
        Scheduler scheduler
) {

    public AppProperties {
        Objects.requireNonNull(s3, "S3 properties are required");
        Objects.requireNonNull(scheduler, "Scheduler properties are required");
    }

    public record S3(
            String bucket,
            String key,
            String region,
            URI endpoint,
            boolean pathStyleAccessEnabled,
            String accessKey,
            String secretKey
    ) {

        public S3 {
            if (bucket == null || bucket.isBlank()) {
                throw new IllegalArgumentException("S3 bucket is required");
            }

            if (key == null || key.isBlank()) {
                throw new IllegalArgumentException("S3 key is required");
            }

            if (region == null || region.isBlank()) {
                throw new IllegalArgumentException("AWS region is required");
            }
        }

        public boolean isLocalStackEnabled() {
            return endpoint != null;
        }

    }

    public record Scheduler(
            Duration initialDelay,
            Duration fixedDelay

    ) {

        public Scheduler {
            Objects.requireNonNull(initialDelay);
            Objects.requireNonNull(fixedDelay);

            if (initialDelay.isNegative()) {
                throw new IllegalArgumentException("Initial delay is negative");
            }


            if (fixedDelay.isZero() || fixedDelay.isNegative()) {
                throw new IllegalArgumentException("Scheduler fixed delay must be positive");
            }
        }

    }

}
