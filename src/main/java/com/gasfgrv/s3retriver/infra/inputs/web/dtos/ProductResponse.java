package com.gasfgrv.s3retriver.infra.inputs.web.dtos;

import java.math.BigDecimal;

import com.gasfgrv.s3retriver.domain.models.Product;

public record ProductResponse(String id, String name, String description, BigDecimal price, boolean active) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(product.id(),
                product.name(),
                product.description(),
                product.price(),
                product.active());
    }

}
