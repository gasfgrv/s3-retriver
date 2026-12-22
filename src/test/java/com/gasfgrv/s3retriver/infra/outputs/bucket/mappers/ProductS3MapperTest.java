package com.gasfgrv.s3retriver.infra.outputs.bucket.mappers;

import com.gasfgrv.s3retriver.domain.models.Product;
import com.gasfgrv.s3retriver.infra.outputs.bucket.dtos.ProductS3Dto;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ProductS3MapperTest {

    @ParameterizedTest
    @CsvSource({
            "true, true",
            "false, false"
    })
    void mapsEveryDtoFieldToDomainProduct(boolean active, boolean expectedActive) {
        var dto = new ProductS3Dto("product-123",
                "Keyboard",
                "Mechanical keyboard",
                new BigDecimal("249.90"),
                active);

        var result = ProductS3Mapper.toDomain(dto);

        assertThat(result).isEqualTo(new Product("product-123",
                "Keyboard",
                "Mechanical keyboard",
                new BigDecimal("249.90"),
                expectedActive));
    }

}
