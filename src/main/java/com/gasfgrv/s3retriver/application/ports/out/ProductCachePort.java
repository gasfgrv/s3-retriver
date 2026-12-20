package com.gasfgrv.s3retriver.application.ports.out;

import com.gasfgrv.s3retriver.application.models.ProductCacheEntry;

import java.util.Optional;

public interface ProductCachePort {

    Optional<ProductCacheEntry> find();

    void save(ProductCacheEntry entry);

}
