package com.gasfgrv.s3retriver.integration.outputs.bucket.adapters;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import com.gasfgrv.s3retriver.domain.models.Product;
import com.gasfgrv.s3retriver.infra.configs.AwsS3Config;
import com.gasfgrv.s3retriver.infra.outputs.bucket.adapters.S3ProductStorageAdapter;
import com.gasfgrv.s3retriver.infra.properties.AppProperties;
import com.gasfgrv.s3retriver.integration.container.LocalstackTestContainerConfiguration;

import tools.jackson.databind.ObjectMapper;

@Import(LocalstackTestContainerConfiguration.class)
@EnableConfigurationProperties(AppProperties.class)
@SpringBootTest(classes = { S3ProductStorageAdapter.class, AwsS3Config.class, ObjectMapper.class })
class S3ProductStorageAdapterIT {

    @Autowired
    private S3ProductStorageAdapter s3ProductStorageAdapter;

    @Test
    void getMetadataReturnsMetadataOfStoredProduct() {
        var metadata = s3ProductStorageAdapter.getMetadata();

        assertThat(metadata).isNotNull();
        assertThat(metadata.eTag()).isNotBlank();
        assertThat(metadata.lastModified()).isNotNull();
    }

    @Test
    void getProductReturnsStoredProductWhenETagMatches() {
        var metadata = s3ProductStorageAdapter.getMetadata();

        var product = s3ProductStorageAdapter.getProduct(metadata.eTag());

        assertThat(product).isEqualTo(new Product(
                "12345",
                "Notebook",
                "Notebook para desenvolvimento",
                new BigDecimal("5999.99"),
                true));
    }

}
