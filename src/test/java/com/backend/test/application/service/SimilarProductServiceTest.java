package com.backend.test.application.service;

import com.backend.test.domain.model.ProductDetail;
import com.backend.test.domain.port.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios del servicio SimilarProductService.
 * Usa Mockito para simular el repositorio y aislar la lógica de negocio.
 */
@ExtendWith(MockitoExtension.class)
public class SimilarProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    private SimilarProductService similarProductService;

    private final ExecutorService executorService = Executors.newFixedThreadPool(2);

    @BeforeEach
    void setUp() {
        similarProductService = new SimilarProductService(productRepository, executorService);
    }

    @Test
    void shouldReturnAllSimillarProducts() {
        /* Simula que el producto "1" tiene dos similares: "2" y "3" */
        when(productRepository.findSimilarIds("1")).thenReturn(new String[]{"2", "3"});
        when(productRepository.findById("2")).thenReturn(new ProductDetail("2", "Dress", 19.99, true));
        when(productRepository.findById("3")).thenReturn(new ProductDetail("3", "Blazer", 29.99, false));

        List<ProductDetail> result = similarProductService.getSimilarProducts("1");

        /* Verifica que se devuelven ambos productos */
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("Dress");
        assertThat(result.get(1).getName()).isEqualTo("Blazer");
    }

    @Test
    void shouldSkipProductWhenNotFound() {
        /* Simula que el producto "2" devuelve 404 */
        when(productRepository.findSimilarIds("1")).thenReturn(new String[]{"2", "3"});
        when(productRepository.findById("2")).thenThrow(HttpClientErrorException.create(HttpStatus.NOT_FOUND, "not found", null, null, null));
        when(productRepository.findById("3")).thenReturn(new ProductDetail("3", "Blazer", 29.99, false));

        List<ProductDetail> result = similarProductService.getSimilarProducts("1");

        /* Verifica que ignora el 404 y solo devuelve el "3" */
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Blazer");

    }

    @Test
    void shouldSkipProductWhenServerError() {
        /* Simula que el producto "3" devuelve 500 */
        when(productRepository.findSimilarIds("1")).thenReturn(new String[]{"2", "3"});
        when(productRepository.findById("2")).thenReturn(new ProductDetail("2", "Dress", 19.99, true));
        when(productRepository.findById("3")).thenThrow(HttpServerErrorException.create(HttpStatus.INTERNAL_SERVER_ERROR, "error", null, null, null));

        List<ProductDetail> result = similarProductService.getSimilarProducts("1");

        /* Verifica que ignora el 500 y solo devuelve el "2" */
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Dress");
    }

    @Test
    void shouldReturnEmptyListWhenNoSimilarIds() {
        /* Simula que el producto no tiene similares */
        when (productRepository.findSimilarIds("1")).thenReturn(new String[]{});

        List<ProductDetail> result = similarProductService.getSimilarProducts("1");

        /* Verifica que devuelve lista vacía */
        assertThat(result).isEmpty();
    }
}
