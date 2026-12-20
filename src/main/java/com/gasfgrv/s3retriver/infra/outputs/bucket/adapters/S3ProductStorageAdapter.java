package com.gasfgrv.s3retriver.infra.outputs.bucket.adapters;

import com.gasfgrv.s3retriver.application.models.ProductObjectMetadata;
import com.gasfgrv.s3retriver.application.ports.out.ProductStoragePort;
import com.gasfgrv.s3retriver.domain.models.Product;
import com.gasfgrv.s3retriver.infra.outputs.bucket.dtos.ProductS3Dto;
import com.gasfgrv.s3retriver.infra.outputs.bucket.mappers.ProductS3Mapper;
import com.gasfgrv.s3retriver.infra.properties.AppProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.S3Client;
import tools.jackson.databind.ObjectMapper;

import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class S3ProductStorageAdapter implements ProductStoragePort {

    private final S3Client s3Client;
    private final ObjectMapper objectMapper;
    private final AppProperties properties;

    @Override
    public ProductObjectMetadata getMetadata() {
        log.info("Getting product metadata for {} in {}", properties.s3().key(), properties.s3().bucket());
        var headObject = s3Client.headObject(builder -> builder
                .bucket(properties.s3().bucket())
                .key(properties.s3().key()));

        log.info("Head object - eTag: {} - LastModified: {}", headObject.eTag(), headObject.lastModified());
        return new ProductObjectMetadata(Objects.requireNonNull(headObject.eTag(), "S3 ETag is missing"),
                Objects.requireNonNull(headObject.lastModified(), "S3 LastModified is missing"));
    }

    @Override
    public Product getProduct(String expectedETag) {
        log.info("Getting product with eTag {}", expectedETag);
        var content = s3Client.getObjectAsBytes(builder -> builder
                        .bucket(properties.s3().bucket())
                        .key(properties.s3().key())
                        .ifMatch(expectedETag))
                .asByteArray();

        var dto = objectMapper.readValue(content, ProductS3Dto.class);

        log.debug("Product {}", dto);
        return ProductS3Mapper.toDomain(dto);
    }

}
