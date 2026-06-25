package com.backend.test.domain.port;

import com.backend.test.domain.model.ProductDetail;

public interface ProductRepository {
    String [] findSimilarIds(String productId);
    ProductDetail findById(String id);
}
