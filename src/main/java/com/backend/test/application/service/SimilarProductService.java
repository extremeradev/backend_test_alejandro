package com.backend.test.application.service;

import com.backend.test.domain.model.ProductDetail;
import com.backend.test.domain.port.ProductRepository;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.List;

@RequiredArgsConstructor
public class SimilarProductService {

    private final ProductRepository productRepository;

    public List<ProductDetail> getSimilarProducts(String productId) {
        String[] similarIds = productRepository.findSimilarIds(productId);

        return Arrays.stream(similarIds)
                .map(id -> {
                    try {
                        return productRepository.findById(id);
                    } catch (Exception e) {
                        return null;
                    }
                })
                .filter(product -> product != null)
                .toList();
    }

}
