package com.backend.test.application.service;

import com.backend.test.domain.model.ProductDetail;
import com.backend.test.domain.port.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.http.HttpStatus;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SimilarProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private SimilarProductService similarProductService;

    @Test
    void shouldReturnAllSimillarProducts() {
        when(productRepository.findSimilarIds("1")).thenReturn(new String[]{"2", "3"});
        when(productRepository.findById("2")).thenReturn(new ProductDetail("2", "Dress", 19.99, true));
        when(productRepository.findById("3")).thenReturn(new ProductDetail("3", "Blazer", 29.99, false));

        List<ProductDetail> result = similarProductService.getSimilarProducts("1");

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("Dress");
        assertThat(result.get(1).getName()).isEqualTo("Blazer");
    }

    @Test
    void shouldSkipProductWhenNotFound() {
        when(productRepository.findSimilarIds("1")).thenReturn(new String[]{"2", "3"});
        when(productRepository.findById("2")).thenThrow(HttpClientErrorException.create(HttpStatus.NOT_FOUND, "not found", null, null, null));
        when(productRepository.findById("3")).thenReturn(new ProductDetail("3", "Blazer", 29.99, false));

        List<ProductDetail> result = similarProductService.getSimilarProducts("1");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Blazer");

    }

    @Test
    void shouldSkipProductWhenServerError() {
        when(productRepository.findSimilarIds("1")).thenReturn(new String[]{"2", "3"});
        when(productRepository.findById("2")).thenReturn(new ProductDetail("2", "Dress", 19.99, true));
        when(productRepository.findById("3")).thenThrow(HttpServerErrorException.create(HttpStatus.INTERNAL_SERVER_ERROR, "error", null, null, null));

        List<ProductDetail> result = similarProductService.getSimilarProducts("1");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Dress");
    }

    @Test
    void shouldReturnEmptyListWhenNoSimilarIds() {
        when (productRepository.findSimilarIds("1")).thenReturn(new String[]{});

        List<ProductDetail> result = similarProductService.getSimilarProducts("1");

        assertThat(result).isEmpty();
    }
}
