package com.backend.test.domain.port;

import com.backend.test.domain.model.ProductDetail;

/**
 * Puerto de salida (driven port) definido en la capa de dominio.
 * Define el contrato para obtener datos de productos desde fuentes externas.
 */
public interface ProductRepository {
    /**
     * Obtiene los IDs de productos similares a uno dado.
     * @param productId ID del producto de referencia
     * @return array de IDs de productos similares
     */
    String [] findSimilarIds(String productId);

    /**
     * Obtiene el detalle completo de un producto por su ID.
     * @param id ID del producto
     * @return detalle del producto
     */
    ProductDetail findById(String id);
}
