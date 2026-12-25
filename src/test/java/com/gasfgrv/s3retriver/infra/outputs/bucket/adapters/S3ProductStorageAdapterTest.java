package com.gasfgrv.s3retriver.infra.outputs.bucket.adapters;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.function.Consumer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.gasfgrv.s3retriver.application.models.ProductObjectMetadata;
import com.gasfgrv.s3retriver.domain.models.Product;
import com.gasfgrv.s3retriver.infra.outputs.bucket.dtos.ProductS3Dto;
import com.gasfgrv.s3retriver.infra.properties.AppProperties;

import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import tools.jackson.databind.ObjectMapper;

class S3ProductStorageAdapterTest {

    private S3Client s3Client;
    private ObjectMapper objectMapper;
    private S3ProductStorageAdapter adapter;

    @BeforeEach
    void setUp() {
        s3Client = mock(S3Client.class);
        objectMapper = spy(ObjectMapper.class);
        adapter = new S3ProductStorageAdapter(s3Client, objectMapper, properties());
    }

    @Test
    @SuppressWarnings("unchecked")
    void getMetadataRequestsConfiguredObjectAndMapsResponse() {
        var modified = Instant.parse("2026-01-01T00:00:00Z");
        var headObject = HeadObjectResponse.builder()
                .eTag("etag-1")
                .lastModified(modified)
                .build();
        doReturn(headObject).when(s3Client).headObject(any(Consumer.class));

        var result = adapter.getMetadata();

        assertThat(result).isEqualTo(new ProductObjectMetadata("etag-1", modified));
        var captor = ArgumentCaptor.forClass(Consumer.class);
        verify(s3Client).headObject(captor.capture());
        var request = HeadObjectRequest.builder();
        captor.getValue().accept(request);
        assertThat(request.build().bucket()).isEqualTo("test-bucket");
        assertThat(request.build().key()).isEqualTo("products.json");
    }

    @Test
    @SuppressWarnings("unchecked")
    void getMetadataFailsWhenETagIsMissing() {
        var headObject = HeadObjectResponse.builder().lastModified(Instant.EPOCH).build();
        doReturn(headObject).when(s3Client).headObject(any(Consumer.class));

        assertThatNullPointerException()
                .isThrownBy(adapter::getMetadata)
                .withMessage("S3 ETag is missing");
    }

    @Test
    @SuppressWarnings("unchecked")
    void getProductRequestsExpectedETagAndMapsDto() throws Exception {
        var dto = new ProductS3Dto("id", "name", "description", new BigDecimal("12.50"), true);
        var json = objectMapper.writeValueAsBytes(dto);
        doReturn(ResponseBytes.fromByteArray(GetObjectResponse.builder().build(), json))
                .when(s3Client).getObjectAsBytes(any(Consumer.class));
        doReturn(dto).when(objectMapper).readValue(anyString(), any(Class.class));

        var result = adapter.getProduct("etag-expected");

        assertThat(result).isEqualTo(new Product("id", "name", "description", new BigDecimal("12.50"), true));
        verify(objectMapper).readValue(json, ProductS3Dto.class);
        var captor = ArgumentCaptor.forClass(Consumer.class);
        verify(s3Client).getObjectAsBytes(captor.capture());
        var request = GetObjectRequest.builder();
        captor.getValue().accept(request);
        assertThat(request.build().bucket()).isEqualTo("test-bucket");
        assertThat(request.build().key()).isEqualTo("products.json");
        assertThat(request.build().ifMatch()).isEqualTo("etag-expected");
    }

    private static AppProperties properties() {
        var s3 = new AppProperties.S3("test-bucket", "products.json", "sa-east-1", null, false, null, null);
        var scheduler = new AppProperties.Scheduler(java.time.Duration.ZERO, java.time.Duration.ofSeconds(30));
        return new AppProperties(s3, scheduler);
    }

}
