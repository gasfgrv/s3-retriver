package com.gasfgrv.s3retriver.infra.inputs.web.controllers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.gasfgrv.s3retriver.application.ports.in.GetProductUseCase;
import com.gasfgrv.s3retriver.domain.models.Product;
import com.gasfgrv.s3retriver.infra.inputs.web.dtos.ProductResponse;

class ProductControllerTest {

    @Test
    void returnsProductFromUseCaseAsOkResponse() {
        var useCase = mock(GetProductUseCase.class);
        var product = new Product("id-1", "name", "description", new BigDecimal("10.50"), true);
        doReturn(product).when(useCase).getProduct();
        var controller = new ProductController(useCase);

        var response = controller.getProduct();

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo(new ProductResponse("id-1",
                "name",
                "description",
                new BigDecimal("10.50"),
                true));
        verify(useCase).getProduct();
    }

}
