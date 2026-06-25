package com.backend.test.infrastructure.adapter.outbound;

import com.backend.test.domain.model.ProductDetail;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.client.HttpClientErrorException;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.*;


/**
 * Test de integración del ProductRestClient usando WireMock.
 * Simula el servidor HTTP de las APIs existentes sin necesidad de docker.
 */
@SpringBootTest
@WireMockTest(httpPort = 3001)
public class ProductRestClientTest {

    @Autowired
    private ProductRestClient productRestClient;

    /** Verifica que findSimilarIds parsea correctamente un array de IDs */
    @Test
    void shouldFindSimilarIds() {
        stubFor(get("/product/1/similarids")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("[\"2\",\"3\",\"4\"]")));

        String[] ids = productRestClient.findSimilarIds("1");
        assertThat(ids).containsExactly("2", "3", "4");
    }

    /** Verifica que findById parsea correctamente un ProductDetail desde JSON */
    @Test
    void shouldFindProductById() {
        stubFor(get("/product/2")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"id\":\"2\",\"name\":\"Dress\",\"price\":19.99,\"availability\":true}")));

        ProductDetail product = productRestClient.findById("2");

        assertThat(product.getId()).isEqualTo("2");
        assertThat(product.getName()).isEqualTo("Dress");
        assertThat(product.getPrice()).isEqualTo(19.99);
        assertThat(product.isAvailability()).isTrue();

    }

    /** Verifica que findById lanza excepción cuando la API devuelve 404 */
    @Test
    void shouldThrowWhenProductNotFound() {
        stubFor(get("/product/999")
                .willReturn(aResponse().withStatus(404)));

        assertThatThrownBy(() -> productRestClient.findById("999"))
                .isInstanceOf(HttpClientErrorException.class);
    }


}
