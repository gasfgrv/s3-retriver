package com.gasfgrv.s3retriver.integration.inputs.inputs.web.filters;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.gasfgrv.s3retriver.application.ports.in.GetProductUseCase;
import com.gasfgrv.s3retriver.domain.models.Product;
import com.gasfgrv.s3retriver.infra.inputs.web.controllers.ProductController;
import com.gasfgrv.s3retriver.infra.inputs.web.filters.RequestLoggingFilter;

@WebMvcTest(ProductController.class)
@Import(RequestLoggingFilter.class)
@ExtendWith(OutputCaptureExtension.class)
public class RequestLoggingFilterIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetProductUseCase getProductUseCase;

    @Test
    void logsRequestAndPassesItToController(CapturedOutput output) throws Exception {
        var product = new Product("12345",
                "Notebook",
                "Notebook para desenvolvimento",
                new BigDecimal("5999.99"),
                true);
        doReturn(product).when(getProductUseCase).getProduct();

        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(product.id()));

        assertThat(output)
                .contains("Request received: GET /api/v1/products")
                .contains("Request processed in");
    }

}
