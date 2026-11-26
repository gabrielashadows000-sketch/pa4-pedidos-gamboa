package com.isil.edu.pe.spedidos.config;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * PA4 - {@link RestClient} dedicado a pedidos-reportes-service, con timeouts explícitos para que
 * una caída del puerto 8083 se detecte rápido y no bloquee la pantalla de supervisión.
 */
@Configuration
public class ReportesHttpConfig {

  @Bean("reportesHttpClient")
  public RestClient reportesHttpClient(
      @Value("${reportes.api.connect-timeout-ms:2000}") long connectTimeout,
      @Value("${reportes.api.read-timeout-ms:3000}") long readTimeout) {

    SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
    factory.setConnectTimeout(Duration.ofMillis(connectTimeout));
    factory.setReadTimeout(Duration.ofMillis(readTimeout));

    return RestClient.builder()
        .requestFactory(factory)
        .build();
  }
}
