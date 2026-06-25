package com.backend.test.domain.exception;

/**
 * Excepción de dominio lanzada cuando un producto no existe.
 * Se usa para diferenciar errores de negocio de errores técnicos.
 */
public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(String productId) {
        super("Product not found: " + productId);
    }
}