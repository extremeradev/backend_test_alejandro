package com.backend.test.application.service;

import com.backend.test.domain.model.ProductDetail;
import com.backend.test.domain.port.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Servicio de aplicación (caso de uso).
 * Orquesta la obtención de productos similares:
 * 1. Obtiene IDs de productos similares
 * 2. Para cada ID, obtiene el detalle en paralelo con CompletableFuture
 * 3. Timeout global de 5s para toda la operación
 * 4. Timeout individual de 2s por producto (vía el HttpClient configurado)
 * 5. Productos que fallen se ignoran, se devuelven solo los exitosos
 */
@RequiredArgsConstructor
@Service
public class SimilarProductService {

    private final ProductRepository productRepository;
    private final ExecutorService executorService;

    /**
     * Obtiene los productos similares a uno dado.
     * Todas las llamadas findById se lanzan en paralelo.
     * Timeout global de 5s: si algún producto no responde, se cancela todo.
     * Los productos que fallen (timeout, 404, 500) se omiten silenciosamente.
     * @param productId ID del producto de referencia
     * @return lista de productos similares (puede estar vacía)
     */
    public List<ProductDetail> getSimilarProducts(String productId) {
        String[] similarIds = productRepository.findSimilarIds(productId);

        /* Lanza todas las llamadas findById en paralelo */
        List<CompletableFuture<ProductDetail>> futures = Arrays.stream(similarIds)
                .map(id -> CompletableFuture.supplyAsync(() -> {
                    try {
                        return productRepository.findById(id);
                    } catch (Exception e) {
                        return null;
                    }
                }, executorService))
                .toList();

        /* Timeout global: espera un máximo de 5s a que terminen todos */
        CompletableFuture<Void> allFutures = CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0])
        );

        try {
            allFutures.get(5, TimeUnit.SECONDS);
        } catch (Exception e) {
            /* Si se excede el tiempo, cancela los futuros pendientes */
            futures.forEach(f -> f.cancel(true));
        }

        /* Recoge los resultados, ignorando los cancelados por timeout */
        return futures.stream()
                .filter(f -> !f.isCancelled())
                .map(future -> {
                    try {
                        return future.get(100, TimeUnit.MILLISECONDS);
                    } catch (Exception e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .toList();
    }

}
