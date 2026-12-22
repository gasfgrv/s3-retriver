package com.gasfgrv.s3retriver.infra.properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.net.URI;
import java.time.Duration;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class AppPropertiesTest {

    @Test
    void createsPropertiesWhenRequiredValuesArePresent() {
        var s3 = validS3();
        var scheduler = new AppProperties.Scheduler(Duration.ZERO, Duration.ofSeconds(30));

        var properties = new AppProperties(s3, scheduler);

        assertThat(properties.s3()).isSameAs(s3);
        assertThat(properties.scheduler()).isSameAs(scheduler);
    }

    @Test
    void rejectsMissingS3Properties() {
        assertThatNullPointerException()
                .isThrownBy(() -> new AppProperties(null,
                        new AppProperties.Scheduler(Duration.ZERO, Duration.ofSeconds(1))))
                .withMessage("S3 properties are required");
    }

    @Test
    void rejectsMissingSchedulerProperties() {
        assertThatNullPointerException()
                .isThrownBy(() -> new AppProperties(validS3(), null))
                .withMessage("Scheduler properties are required");
    }

    @ParameterizedTest
    @MethodSource("invalidBucketValues")
    void rejectsBlankOrMissingBucket(String bucket) {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> s3(bucket, "products.json", "sa-east-1"))
                .withMessage("S3 bucket is required");
    }

    @ParameterizedTest
    @MethodSource("invalidKeyValues")
    void rejectsBlankOrMissingKey(String key) {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> s3("bucket", key, "sa-east-1"))
                .withMessage("S3 key is required");
    }

    @ParameterizedTest
    @MethodSource("invalidRegionValues")
    void rejectsBlankOrMissingRegion(String region) {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> s3("bucket", "products.json", region))
                .withMessage("AWS region is required");
    }

    @Test
    void recognizesLocalStackWhenEndpointIsPresent() {
        var properties = new AppProperties.S3("bucket", "key", "sa-east-1",
                URI.create("http://localhost:4566"), true, "access", "secret");

        assertThat(properties.isLocalStackEnabled()).isTrue();
    }

    @Test
    void recognizesAwsWhenEndpointIsMissing() {
        assertThat(validS3().isLocalStackEnabled()).isFalse();
    }

    @Test
    void acceptsZeroInitialDelayAndPositiveFixedDelay() {
        var scheduler = new AppProperties.Scheduler(Duration.ZERO, Duration.ofSeconds(1));

        assertThat(scheduler.initialDelay()).isZero();
        assertThat(scheduler.fixedDelay()).isEqualTo(Duration.ofSeconds(1));
    }

    @Test
    void rejectsNegativeInitialDelay() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new AppProperties.Scheduler(Duration.ofSeconds(-1), Duration.ofSeconds(1)))
                .withMessage("Initial delay is negative");
    }

    @ParameterizedTest
    @MethodSource("nonPositiveDurations")
    void rejectsZeroOrNegativeFixedDelay(Duration delay) {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new AppProperties.Scheduler(Duration.ZERO, delay))
                .withMessage("Scheduler fixed delay must be positive");
    }

    @Test
    void rejectsNullSchedulerDurations() {
        assertThatNullPointerException()
                .isThrownBy(() -> new AppProperties.Scheduler(null, Duration.ofSeconds(1)));
        assertThatNullPointerException()
                .isThrownBy(() -> new AppProperties.Scheduler(Duration.ZERO, null));
    }

    private static AppProperties.S3 validS3() {
        return s3("bucket", "products.json", "sa-east-1");
    }

    private static AppProperties.S3 s3(String bucket, String key, String region) {
        return new AppProperties.S3(bucket, key, region, null, false, null, null);
    }

    private static Stream<String> invalidBucketValues() {
        return Stream.of(null, "", "   ");
    }

    private static Stream<String> invalidKeyValues() {
        return Stream.of(null, "", "   ");
    }

    private static Stream<String> invalidRegionValues() {
        return Stream.of(null, "", "   ");
    }

    private static Stream<Duration> nonPositiveDurations() {
        return Stream.of(Duration.ZERO, Duration.ofSeconds(-1));
    }

}
