package com.gasfgrv.s3retriver.infra.configs;

import com.gasfgrv.s3retriver.infra.properties.AppProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

@Configuration
public class AwsS3Config {

    @Bean
    public S3Client s3Client(AppProperties properties) {
        var s3properties = properties.s3();

        var builder = S3Client.builder()
                .region(Region.of(s3properties.region()))
                .serviceConfiguration(config ->
                        config.pathStyleAccessEnabled(s3properties.pathStyleAccessEnabled())
                );

        if (s3properties.isLocalStackEnabled()) {
            builder.endpointOverride(s3properties.endpoint())
                    .credentialsProvider(() ->
                            AwsBasicCredentials.create(s3properties.accessKey(), s3properties.secretKey()));
        }

        return builder.build();

    }

}
