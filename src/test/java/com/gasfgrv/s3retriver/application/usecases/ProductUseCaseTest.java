package com.gasfgrv.s3retriver.application.usecases;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

import com.gasfgrv.s3retriver.application.models.ProductCacheEntry;
import com.gasfgrv.s3retriver.application.models.ProductObjectMetadata;
import com.gasfgrv.s3retriver.application.ports.out.ProductCachePort;
import com.gasfgrv.s3retriver.application.ports.out.ProductStoragePort;
import com.gasfgrv.s3retriver.domain.models.Product;

class ProductUseCaseTest {

    private ProductCachePort cachePort;
    private ProductStoragePort storagePort;
    private ProductUseCase useCase;

    @BeforeEach
    void setUp() {
        cachePort = mock(ProductCachePort.class);
        storagePort = mock(ProductStoragePort.class);
        useCase = new ProductUseCase(cachePort, storagePort);
    }

    @Test
    void returnsCachedProductWithoutReadingStorage() {
        var cachedProduct = product("cached");
        when(cachePort.find()).thenReturn(Optional.of(entry(cachedProduct, "etag-1")));

        var result = useCase.getProduct();

        assertThat(result).isSameAs(cachedProduct);
        verifyNoInteractions(storagePort);
    }

    @Test
    void loadsAndCachesProductWhenCacheIsEmpty() {
        var metadata = metadata("etag-2");
        var loadedProduct = product("loaded");
        when(cachePort.find()).thenReturn(Optional.empty());
        when(storagePort.getMetadata()).thenReturn(metadata);
        when(storagePort.getProduct("etag-2")).thenReturn(loadedProduct);

        var result = useCase.getProduct();

        assertThat(result).isSameAs(loadedProduct);
        var captor = ArgumentCaptor.forClass(ProductCacheEntry.class);
        verify(cachePort).save(captor.capture());
        assertThat(captor.getValue())
                .isEqualTo(new ProductCacheEntry(loadedProduct, "etag-2", metadata.lastModified()));
    }

    @Test
    void syncSkipsDownloadWhenETagMatchesCache() {
        when(storagePort.getMetadata()).thenReturn(metadata("same"));
        when(cachePort.find()).thenReturn(Optional.of(entry(product("cached"), "same")));

        useCase.syncProduct();

        verify(storagePort, never()).getProduct(anyString());
        verify(cachePort, never()).save(any());
    }

    @Test
    void syncRefreshesCacheWhenETagChanges() {
        var metadata = metadata("new-etag");
        var loadedProduct = product("updated");
        when(storagePort.getMetadata()).thenReturn(metadata);
        when(cachePort.find()).thenReturn(Optional.of(entry(product("old"), "old-etag")));
        when(storagePort.getProduct("new-etag")).thenReturn(loadedProduct);

        useCase.syncProduct();

        var captor = ArgumentCaptor.forClass(ProductCacheEntry.class);
        verify(cachePort).save(captor.capture());
        assertThat(captor.getValue())
                .isEqualTo(new ProductCacheEntry(loadedProduct, "new-etag", metadata.lastModified()));
    }

    @ParameterizedTest
    @ValueSource(strings = { "etag-a", "etag-b", "etag-c" })
    void usesMetadataETagToFetchProduct(String eTag) {
        when(cachePort.find()).thenReturn(Optional.empty());
        when(storagePort.getMetadata()).thenReturn(metadata(eTag));
        when(storagePort.getProduct(eTag)).thenReturn(product("p"));

        useCase.getProduct();

        verify(storagePort).getProduct(eTag);
    }

    private static Product product(String id) {
        return new Product(id, "name", "description", BigDecimal.ONE, true);
    }

    private static ProductObjectMetadata metadata(String eTag) {
        return new ProductObjectMetadata(eTag, Instant.parse("2026-01-01T00:00:00Z"));
    }

    private static ProductCacheEntry entry(Product product, String eTag) {
        return new ProductCacheEntry(product, eTag, Instant.parse("2026-01-01T00:00:00Z"));
    }

}
