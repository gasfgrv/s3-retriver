package com.gasfgrv.s3retriver.application.ports.out;

import java.util.Optional;

import com.gasfgrv.s3retriver.application.models.ProductCacheEntry;

public interface ProductCachePort {

    Optional<ProductCacheEntry> find();

    void save(ProductCacheEntry entry);

}
