package com.gasfgrv.s3retriver.application.ports.out;

import com.gasfgrv.s3retriver.application.models.ProductObjectMetadata;
import com.gasfgrv.s3retriver.domain.models.Product;

public interface ProductStoragePort {

    ProductObjectMetadata getMetadata();

    Product getProduct(String expectedETag);

}
