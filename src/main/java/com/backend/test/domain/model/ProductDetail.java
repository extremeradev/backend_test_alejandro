package com.backend.test.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Modelo de dominio que representa el detalle de un producto.
 * Inmutable vía lombok, con todos los campos requeridos según el contrato OpenAPI.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductDetail {
    private String id;
    private String name;
    private double price;
    private boolean availability;

}