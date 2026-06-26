package com.backend.test.infrastructure.adapter.outbound;

import com.backend.test.domain.exception.ProductNotFoundException;
import com.backend.test.domain.model.ProductDetail;
import com.backend.test.domain.port.ProductRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Adaptador de salida (driven adapter) que implementa ProductRepository.
 * Se comunica con las APIs existentes (mocks en :3001) usando RestClient.
 */
@Component
@RequiredArgsConstructor
public class ProductRestClient implements ProductRepository {

    private final RestClient restClient;

    /**
     * Llama a GET /product/{productId}/similarids para obtener los IDs similares.
     */
    @Override
    public String[] findSimilarIds(String productId) {
        return restClient.get()
                .uri("/product/{productId}/similarids", productId)
                .retrieve()
                .onStatus(status -> status == HttpStatus.NOT_FOUND, (req, res) -> {
                    throw new ProductNotFoundException(productId);
                })
                .body(String[].class);
    }

    /**
     * Llama a GET /product/{productId} para obtener el detalle de un producto.
     * Protegido con CircuitBreaker: si hay 3 fallos en 5 llamadas, abre el circuito 10s.
     */
    @Override
    @CircuitBreaker(name = "productService", fallbackMethod = "fallback")
    public ProductDetail findById(String id) {
        return restClient.get()
                .uri("/product/{productId}", id)
                .retrieve()
                .body(ProductDetail.class);
    }

    /** Fallback del CircuitBreaker: devuelve null para que el servicio ignore el fallo */
    public ProductDetail fallback(String id, Exception e) {
        return null;
    }
}
