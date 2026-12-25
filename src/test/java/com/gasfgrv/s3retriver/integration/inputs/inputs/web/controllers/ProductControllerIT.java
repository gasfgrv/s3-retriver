package com.gasfgrv.s3retriver.integration.inputs.inputs.web.controllers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import com.gasfgrv.s3retriver.S3RetriverApplication;
import com.gasfgrv.s3retriver.infra.configs.ApplicationConfig;
import com.gasfgrv.s3retriver.infra.configs.AwsS3Config;
import com.gasfgrv.s3retriver.infra.configs.CaffeineConfig;
import com.gasfgrv.s3retriver.integration.container.LocalstackTestContainerConfiguration;

@AutoConfigureMockMvc
@Import(LocalstackTestContainerConfiguration.class)
@SpringBootTest(classes = {
        S3RetriverApplication.class,
        ApplicationConfig.class,
        CaffeineConfig.class,
        AwsS3Config.class
})
public class ProductControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getProductReturnsStoredProduct() throws Exception {
        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("12345"))
                .andExpect(jsonPath("$.name").value("Notebook"));
    }

}
