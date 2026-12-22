package com.gasfgrv.s3retriver.infra.inputs.scheduler;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;

import com.gasfgrv.s3retriver.application.ports.in.SyncProductUseCase;

class ProductSyncSchedulerTest {

    @Test
    void delegatesSyncToUseCase() {
        var useCase = mock(SyncProductUseCase.class);
        var scheduler = new ProductSyncScheduler(useCase);

        scheduler.syncProduct();

        verify(useCase).syncProduct();
    }

}
