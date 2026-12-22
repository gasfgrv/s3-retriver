package com.gasfgrv.s3retriver.infra.configs;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import com.gasfgrv.s3retriver.infra.properties.AppProperties;

import software.amazon.awssdk.services.s3.S3Client;

class AwsS3ConfigTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(TestConfiguration.class)
            .withPropertyValues("app.s3.bucket=test-bucket",
                    "app.s3.key=products.json",
                    "app.s3.region=sa-east-1",
                    "app.s3.path-style-access-enabled=true",
                    "app.scheduler.initial-delay=0s",
                    "app.scheduler.fixed-delay=30s");

    @Test
    void createsS3ClientFromProperties() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(S3Client.class);
            assertThat(context.getBean(S3Client.class)).isNotNull();
        });
    }

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties(AppProperties.class)
    static class TestConfiguration {

        @Import(AwsS3Config.class)
        static class AwsConfiguration {
        }

    }

}
