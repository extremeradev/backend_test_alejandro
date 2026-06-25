package com.backend.test.application.service;

import com.backend.test.domain.model.ProductDetail;
import com.backend.test.domain.port.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * Servicio de aplicación (caso de uso).
 * Orquesta la obtención de productos similares:
 * 1. Obtiene IDs de productos similares
 * 2. Para cada ID, obtiene el detalle (ignorando fallos)
 * 3. Devuelve la lista filtrada
 */
@RequiredArgsConstructor
@Service
public class SimilarProductService {

    private final ProductRepository productRepository;

    /**
     * Obtiene los productos similares a uno dado.
     * Los productos que fallen al obtener su detalle se omiten silenciosamente.
     * @param productId ID del producto de referencia
     * @return lista de productos similares (puede estar vacía)
     */
    public List<ProductDetail> getSimilarProducts(String productId) {
        String[] similarIds = productRepository.findSimilarIds(productId);

        return Arrays.stream(similarIds)
                .map(id -> {
                    try {
                        return productRepository.findById(id);
                    } catch (Exception e) {
                        /* Si un producto falla (timeout, 404, 500), lo ignoramos */
                        return null;
                    }
                })
                .filter(product -> product != null)
                .toList();
    }

}
