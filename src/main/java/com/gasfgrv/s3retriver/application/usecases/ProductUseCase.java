package com.gasfgrv.s3retriver.application.usecases;

import java.util.concurrent.locks.ReentrantLock;

import com.gasfgrv.s3retriver.application.models.ProductCacheEntry;
import com.gasfgrv.s3retriver.application.models.ProductObjectMetadata;
import com.gasfgrv.s3retriver.application.ports.in.GetProductUseCase;
import com.gasfgrv.s3retriver.application.ports.in.SyncProductUseCase;
import com.gasfgrv.s3retriver.application.ports.out.ProductCachePort;
import com.gasfgrv.s3retriver.application.ports.out.ProductStoragePort;
import com.gasfgrv.s3retriver.domain.models.Product;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ProductUseCase implements GetProductUseCase, SyncProductUseCase {

    private final ReentrantLock refreshLock = new ReentrantLock();

    private final ProductCachePort cachePort;
    private final ProductStoragePort storagePort;

    @Override
    public Product getProduct() {
        var cached = cachePort.find();

        if (cached.isPresent()) {
            return getProduct(cached.get());
        }

        refreshLock.lock();

        try {
            cached = cachePort.find();

            if (cached.isPresent()) {
                return getProduct(cached.get());
            }

            return loadAndCacheProduct();
        } finally {
            refreshLock.unlock();
        }
    }

    @Override
    public void syncProduct() {
        refreshLock.lock();

        try {
            var metadata = storagePort.getMetadata();
            var cached = cachePort.find();

            if (cached.isPresent() && eTagIsSameAs(metadata, cached.get())) {
                return;
            }

            loadAndCacheProduct(metadata);
        } finally {
            refreshLock.unlock();
        }
    }

    private Product getProduct(ProductCacheEntry cached) {
        return cached.product();
    }

    private boolean eTagIsSameAs(ProductObjectMetadata metadata, ProductCacheEntry cached) {
        return metadata.eTag().equals(cached.eTag());
    }

    private Product loadAndCacheProduct() {
        var metadata = storagePort.getMetadata();
        return loadAndCacheProduct(metadata);
    }

    private Product loadAndCacheProduct(ProductObjectMetadata metadata) {
        var product = storagePort.getProduct(metadata.eTag());
        var entry = new ProductCacheEntry(product, metadata.eTag(), metadata.lastModified());
        cachePort.save(entry);
        return product;
    }

}
