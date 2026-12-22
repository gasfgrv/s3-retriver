package com.gasfgrv.s3retriver.infra.inputs.web.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gasfgrv.s3retriver.application.ports.in.GetProductUseCase;
import com.gasfgrv.s3retriver.infra.inputs.web.dtos.ProductResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final GetProductUseCase getProductUseCase;

    @GetMapping
    public ResponseEntity<ProductResponse> getProduct() {
        var product = getProductUseCase.getProduct();
        return ResponseEntity.ok(ProductResponse.from(product));
    }

}
