package com.gasfgrv.s3retriver.infra.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.gasfgrv.s3retriver.application.ports.out.ProductCachePort;
import com.gasfgrv.s3retriver.application.ports.out.ProductStoragePort;
import com.gasfgrv.s3retriver.application.usecases.ProductUseCase;

@Configuration
public class ApplicationConfig {

    @Bean
    ProductUseCase productUseCase(ProductCachePort cachePort, ProductStoragePort storagePort) {
        return new ProductUseCase(cachePort, storagePort);
    }

}
