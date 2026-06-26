package com.backend.test.infrastructure.config;

/* ══════════════════════════════════════════════════════════════
 * AppConfig — Configuración central de la infraestructura
 * ══════════════════════════════════════════════════════════════
 * - Pool de conexiones HTTP reutilizable
 * - Timeouts para evitar bloqueos ante APIs lentas
 * - RestClient configurado con base URL hacia las APIs existentes
 * ══════════════════════════════════════════════════════════════ */

import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Configuration
public class AppConfig {

    /**
     * Configura el pool de conexiones HTTP compartido.
     *
     * - connectTimeout: tiempo máximo para establecer conexión (500ms)
     * - socketTimeout:  tiempo máximo para recibir respuesta (2s)
     * - MaxTotal:       conexiones simultáneas totales
     * - MaxPerRoute:    conexiones máximas por host
     */
    @Bean
    public CloseableHttpClient httpClient() {
        ConnectionConfig connectionConfig = ConnectionConfig.custom()
                .setConnectTimeout(500, TimeUnit.MILLISECONDS)
                .setSocketTimeout(2000, TimeUnit.MILLISECONDS)
                .build();

        PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager();
        connectionManager.setDefaultConnectionConfig(connectionConfig);
        connectionManager.setMaxTotal(100);
        connectionManager.setDefaultMaxPerRoute(50);

        return HttpClients.custom()
                .setConnectionManager(connectionManager)
                .build();
    }

    /**
     * Cliente HTTP moderno (reemplazo de RestTemplate).
     *
     * - baseUrl: apunta al mock de simulado (puerto 3001)
     * - requestFactory: usa el pool con timeouts definido arriba
     */
    @Bean
    public RestClient restClient() {
        return RestClient.builder()
                .baseUrl("http://localhost:3001")
                .requestFactory(new HttpComponentsClientHttpRequestFactory(httpClient()))
                .build();
    }

    /**
     * Pool de hilos para ejecución paralela de llamadas a la API.
     * 10 hilos permiten lanzar varias peticiones findById simultáneamente.
     */
    @Bean
    public ExecutorService executorService() {
        return Executors.newFixedThreadPool(10);
    }
}