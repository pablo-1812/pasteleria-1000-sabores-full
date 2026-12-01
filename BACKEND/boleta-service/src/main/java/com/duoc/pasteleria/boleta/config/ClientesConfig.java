package com.duoc.pasteleria.boleta.config;

import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class ClientesConfig {

    private static final String HEADER_CLAVE_INTERNA = "X-Internal-Key";

    @Value("${app.internal-key}")
    private String claveInterna;

    @Value("${app.http.connect-timeout-ms}")
    private long connectTimeoutMs;

    @Value("${app.http.read-timeout-ms}")
    private long readTimeoutMs;

    @Bean
    public RestClient productoRestClient(@Value("${app.producto-url}") String url) {
        return construir(url);
    }

    @Bean
    public RestClient detalleRestClient(@Value("${app.detalle-url}") String url) {
        return construir(url);
    }

    private RestClient construir(String url) {
        HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofMillis(connectTimeoutMs))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofMillis(readTimeoutMs));
        return RestClient.builder()
                .baseUrl(url)
                .requestFactory(factory)
                .defaultHeader(HEADER_CLAVE_INTERNA, claveInterna)
                .build();
    }
}
