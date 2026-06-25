package com.backend.test;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

import java.util.List;

/**
 * Test de verificación del contexto Spring.
 * Confirma que JUnit 5, Mockito y AssertJ funcionan correctamente.
 */
@SpringBootTest
class TestApplicationTests {

	@Test
	void contextLoads() {
		/* Verifica que el contexto de Spring arranque sin errores */
	}

	@Test
	void mockitoWorks() {
		/* Verifica que Mockito y AssertJ estén operativos */
		var mock = Mockito.mock(List.class);
		when(mock.size()).thenReturn(5);
		assertThat(mock.size()).isEqualTo(5);
	}
}
