package com.gasfgrv.s3retriver.infra.outputs.bucket.mappers;


import com.gasfgrv.s3retriver.domain.models.Product;
import com.gasfgrv.s3retriver.infra.outputs.bucket.dtos.ProductS3Dto;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ProductS3Mapper {

    public static Product toDomain(ProductS3Dto dto) {
        return new Product(dto.id(),
                dto.name(),
                dto.description(),
                dto.price(),
                dto.active());
    }

}
