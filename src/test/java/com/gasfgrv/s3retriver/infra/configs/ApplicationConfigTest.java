package com.gasfgrv.s3retriver.infra.configs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.gasfgrv.s3retriver.application.ports.out.ProductCachePort;
import com.gasfgrv.s3retriver.application.ports.out.ProductStoragePort;
import com.gasfgrv.s3retriver.application.usecases.ProductUseCase;

class ApplicationConfigTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(TestConfiguration.class, ApplicationConfig.class);

    @Test
    void createsProductUseCaseWithConfiguredPorts() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(ProductUseCase.class);
            assertThat(context.getBean(ProductUseCase.class))
                    .hasNoNullFieldsOrProperties()
                    .hasFieldOrPropertyWithValue("cachePort", context.getBean(TestConfiguration.CACHE_PORT_BEAN))
                    .hasFieldOrPropertyWithValue("storagePort", context.getBean(TestConfiguration.STORAGE_PORT_BEAN));
        });
    }

    @Configuration(proxyBeanMethods = false)
    static class TestConfiguration {

        static final String CACHE_PORT_BEAN = "productCachePort";
        static final String STORAGE_PORT_BEAN = "productStoragePort";

        @Bean(CACHE_PORT_BEAN)
        ProductCachePort productCachePort() {
            return mock(ProductCachePort.class);
        }

        @Bean(STORAGE_PORT_BEAN)
        ProductStoragePort productStoragePort() {
            return mock(ProductStoragePort.class);
        }

    }

}
