package com.isil.edu.pe.spedidos.client;

import com.isil.edu.pe.spedidos.client.dto.EstadisticasRevisionDto;
import com.isil.edu.pe.spedidos.client.dto.PedidoRevisionDto;
import com.isil.edu.pe.spedidos.client.dto.ProblemaReporteDto;
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * PA4 - Implementación con {@link RestClient} del cliente de pedidos-reportes-service.
 *
 * <p>Traduce los fallos técnicos a dos excepciones propias para que el Controller nunca vea
 * (ni muestre) trazas de infraestructura:</p>
 * <ul>
 *   <li>conexión rechazada, timeout, HTTP 5xx o JSON ilegible &rarr;
 *       {@link ReportesNoDisponibleException};</li>
 *   <li>HTTP 4xx &rarr; {@link ReportesClientException}.</li>
 * </ul>
 */
@Component
public class PedidoReporteRestClient implements PedidoReporteClient {

  private static final String MENSAJE_NO_DISPONIBLE =
      "El servicio de reportes no está disponible en este momento. Intente nuevamente más tarde.";

  private final RestClient restClient;
  private final String baseUrl;

  public PedidoReporteRestClient(
      @Qualifier("reportesHttpClient") RestClient restClient,
      @Value("${reportes.api.base-url}") String baseUrl) {
    this.restClient = restClient;
    this.baseUrl = baseUrl;
  }

  @Override
  public List<PedidoRevisionDto> listarRevisiones(String estado) {
    UriComponentsBuilder uri = UriComponentsBuilder.fromUriString(baseUrl)
        .path("/api/v1/pedidos/revisiones");
    if (estado != null && !estado.isBlank()) {
      uri.queryParam("estado", estado.trim());
    }

    try {
      List<PedidoRevisionDto> revisiones = restClient
          .get()
          .uri(uri.build().toUri())
          .retrieve()
          .body(new ParameterizedTypeReference<List<PedidoRevisionDto>>() { });
      return revisiones == null ? List.of() : revisiones;
    } catch (RestClientResponseException e) {
      throw convertir(e);
    } catch (RestClientException e) {
      throw new ReportesNoDisponibleException(MENSAJE_NO_DISPONIBLE, e);
    }
  }

  @Override
  public EstadisticasRevisionDto obtenerEstadisticas() {
    try {
      EstadisticasRevisionDto estadisticas = restClient
          .get()
          .uri(baseUrl + "/api/v1/pedidos/estadisticas/revisiones")
          .retrieve()
          .body(EstadisticasRevisionDto.class);
      if (estadisticas == null) {
        throw new ReportesNoDisponibleException(MENSAJE_NO_DISPONIBLE,
            new IllegalStateException("Respuesta vacía de pedidos-reportes-service"));
      }
      return estadisticas;
    } catch (RestClientResponseException e) {
      throw convertir(e);
    } catch (RestClientException e) {
      throw new ReportesNoDisponibleException(MENSAJE_NO_DISPONIBLE, e);
    }
  }

  /**
   * 5xx se considera indisponibilidad; 4xx es un error de la solicitud con mensaje legible.
   */
  private RuntimeException convertir(RestClientResponseException e) {
    int status = e.getStatusCode().value();
    if (status >= 500) {
      return new ReportesNoDisponibleException(MENSAJE_NO_DISPONIBLE, e);
    }

    String mensaje = "pedidos-reportes-service rechazó la solicitud (HTTP " + status + ").";
    try {
      ProblemaReporteDto error = e.getResponseBodyAs(ProblemaReporteDto.class);
      if (error != null && error.detail() != null && !error.detail().isBlank()) {
        mensaje = error.detail();
      }
    } catch (RuntimeException ignored) {
      // Cuerpo de error no estándar: se conserva el mensaje genérico.
    }
    return new ReportesClientException(status, mensaje);
  }
}
