package com.gasfgrv.s3retriver.infra.outputs.bucket.dtos;

import java.math.BigDecimal;

public record ProductS3Dto(
        String id,
        String name,
        String description,
        BigDecimal price,
        boolean active
) { }
