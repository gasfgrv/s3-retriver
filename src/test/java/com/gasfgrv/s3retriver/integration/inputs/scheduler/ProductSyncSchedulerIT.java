package com.gasfgrv.s3retriver.integration.inputs.scheduler;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import com.gasfgrv.s3retriver.application.ports.out.ProductCachePort;
import com.gasfgrv.s3retriver.infra.configs.ApplicationConfig;
import com.gasfgrv.s3retriver.infra.configs.AwsS3Config;
import com.gasfgrv.s3retriver.infra.configs.CaffeineConfig;
import com.gasfgrv.s3retriver.infra.inputs.scheduler.ProductSyncScheduler;
import com.gasfgrv.s3retriver.infra.outputs.bucket.adapters.S3ProductStorageAdapter;
import com.gasfgrv.s3retriver.infra.outputs.cache.adapters.CaffeineProductCacheAdapter;
import com.gasfgrv.s3retriver.infra.properties.AppProperties;
import com.gasfgrv.s3retriver.integration.container.LocalstackTestContainerConfiguration;

import tools.jackson.databind.ObjectMapper;

@Import(LocalstackTestContainerConfiguration.class)
@EnableConfigurationProperties(AppProperties.class)
@SpringBootTest(classes = {
        ProductSyncScheduler.class,
        ApplicationConfig.class,
        CaffeineConfig.class,
        CaffeineProductCacheAdapter.class,
        S3ProductStorageAdapter.class,
        AwsS3Config.class,
        ObjectMapper.class
})
public class ProductSyncSchedulerIT {

    @Autowired
    private ProductSyncScheduler productSyncScheduler;

    @Autowired
    private ProductCachePort cachePort;

    @Test
    void syncProductLoadsProductIntoCache() {
        productSyncScheduler.syncProduct();

        assertThat(cachePort.find()).isPresent();
    }

}
