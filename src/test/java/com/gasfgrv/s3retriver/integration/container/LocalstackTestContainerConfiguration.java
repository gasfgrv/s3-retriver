package com.gasfgrv.s3retriver.integration.container;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.localstack.LocalStackContainer;
import org.testcontainers.utility.DockerImageName;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;

@TestConfiguration(proxyBeanMethods = false)
public class LocalstackTestContainerConfiguration {

    @Bean
    @SuppressWarnings("resource")
    LocalStackContainer localStackContainer() {
        return new LocalStackContainer(DockerImageName.parse("localstack/localstack:4.14.0"))
                .withExposedPorts(4566)
                .withServices("s3");
    }

    @Bean
    DynamicPropertyRegistrar dynamicPropertyRegistrar(LocalStackContainer localStackContainer) {
        var endpoint = localStackContainer.getEndpoint().toString();
        return registry -> {
            registry.add("app.s3.endpoint", () -> endpoint);
            registry.add("app.s3.region", localStackContainer::getRegion);
            registry.add("app.s3.access-key", localStackContainer::getAccessKey);
            registry.add("app.s3.secret-key", localStackContainer::getSecretKey);
            registry.add("app.s3.path-style-access-enabled", () -> true);
            registry.add("app.s3.bucket", () -> "my-bucket");
            registry.add("app.s3.key", () -> "resource");
        };
    }

    @Bean
    CommandLineRunner commandLineRunner(S3Client s3Client) {
        return args -> {
            var bucket = "my-bucket";
            var key = "resource";
            var product = new ClassPathResource("product.json");

            s3Client.createBucket(request -> request.bucket(bucket));
            s3Client.putObject(request -> request.bucket(bucket).key(key).contentType("application/json"),
                    RequestBody.fromBytes(product.getContentAsByteArray()));
        };
    }

}
