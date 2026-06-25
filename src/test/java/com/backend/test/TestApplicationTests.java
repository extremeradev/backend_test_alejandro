package com.backend.test;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

import java.util.List;

@SpringBootTest
class TestApplicationTests {

	@Test
	void contextLoads() {
	}

	@Test
	void mockitoWorks() {
		var mock = Mockito.mock(List.class);
		when(mock.size()).thenReturn(5);
		assertThat(mock.size()).isEqualTo(5);
	}
}
