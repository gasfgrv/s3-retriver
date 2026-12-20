package com.gasfgrv.s3retriver.domain.models;

import java.math.BigDecimal;

public record Product(
        String id,
        String name,
        String description,
        BigDecimal price,
        boolean active
) { }
