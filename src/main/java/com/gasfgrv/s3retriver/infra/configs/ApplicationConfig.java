package com.gasfgrv.s3retriver.infra.configs;

import com.gasfgrv.s3retriver.application.ports.out.ProductCachePort;
import com.gasfgrv.s3retriver.application.ports.out.ProductStoragePort;
import com.gasfgrv.s3retriver.application.usecases.ProductUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {

    @Bean
    public ProductUseCase productUseCase(ProductCachePort cachePort, ProductStoragePort storagePort) {
        return new ProductUseCase(cachePort, storagePort);
    }

}
