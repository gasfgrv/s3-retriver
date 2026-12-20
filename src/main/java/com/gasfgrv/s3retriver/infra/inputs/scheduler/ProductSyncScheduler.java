package com.gasfgrv.s3retriver.infra.inputs.scheduler;

import com.gasfgrv.s3retriver.application.ports.in.SyncProductUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductSyncScheduler {

    private final SyncProductUseCase syncProductUseCase;

    @Scheduled(initialDelayString = "${app.scheduler.initial-delay:0s}",
            fixedDelayString = "${app.scheduler.fixed-delay:30s}")
    public void syncProduct() {
        log.info("Syncing product");
        syncProductUseCase.syncProduct();
    }

}
