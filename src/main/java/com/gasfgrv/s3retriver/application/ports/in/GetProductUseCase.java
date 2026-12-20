package com.gasfgrv.s3retriver.application.ports.in;

import com.gasfgrv.s3retriver.domain.models.Product;

public interface GetProductUseCase {

    Product getProduct();

}
