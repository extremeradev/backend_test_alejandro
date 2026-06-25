package com.backend.test.infrastructure.adapter.inbound;

import com.backend.test.domain.exception.ProductNotFoundException;
import com.backend.test.domain.model.ProductDetail;
import com.backend.test.application.service.SimilarProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Adaptador de entrada (driving adapter) que expone la API REST.
 * Endpoint acordado con el frontend según el contrato similarProducts.yaml.
 */
@RestController
@RequiredArgsConstructor
public class ProductController {

    private final SimilarProductService similarProductService;

    /**
     * GET /product/{productId}/similar
     * Devuelve los productos similares al producto indicado.
     * @param productId ID del producto de referencia
     * @return 200 OK con lista de productos similares
     */
    @GetMapping("/product/{productId}/similar")
    public ResponseEntity<List<ProductDetail>> getSimilarProducts(@PathVariable String productId) {
        List<ProductDetail> products = similarProductService.getSimilarProducts(productId);
        return ResponseEntity.ok(products);
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<Void> handleProductNotFound(ProductNotFoundException e) {
        return ResponseEntity.notFound().build();
    }
}