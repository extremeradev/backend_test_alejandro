package com.backend.test.domain.model;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

/**
 * Test unitario del modelo ProductDetail.
 * Verifica que el modelo se construye correctamente con lombok.
 */
class ProductDetailTest {

    @Test
    void shouldCreateProductDetail() {
        /* Verifica que el constructor con todos los argumentos funciona */
        var product = new ProductDetail("1", "Shirt", 9.99, true);

        assertThat(product.getId()).isEqualTo("1");
        assertThat(product.getName()).isEqualTo("Shirt");
        assertThat(product.getPrice()).isEqualTo(9.99);
        assertThat(product.isAvailability()).isTrue();
    }
}