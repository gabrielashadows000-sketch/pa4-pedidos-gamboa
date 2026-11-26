package com.isil.edu.pe.spedidos.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.isil.edu.pe.spedidos.client.dto.EstadisticasRevisionDto;
import com.isil.edu.pe.spedidos.client.dto.PedidoRevisionDto;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

/**
 * PA4 - Contrato HTTP e indisponibilidad del cliente de pedidos-reportes-service.
 */
class PedidoReporteRestClientTest {

  private static final String BASE = "http://reportes.test";

  private MockRestServiceServer server;
  private PedidoReporteRestClient client;

  @BeforeEach
  void setUp() {
    RestClient.Builder builder = RestClient.builder();
    server = MockRestServiceServer.bindTo(builder).build();
    client = new PedidoReporteRestClient(builder.build(), BASE);
  }

  @Test
  @DisplayName("Map the JSON of the revisiones resource into DTOs when the service responds 200")
  void mapTheJsonOfTheRevisionesResourceIntoDtosWhenTheServiceResponds200() {
    // Arrange
    String json = """
        [
          {"pedidoId":1,"cliente":"Ana Torres","productoNombre":"Laptop","total":2500.00,
           "revisado":true,"observacion":"Conforme","fechaRevision":"2026-11-20T10:15:30"},
          {"pedidoId":2,"cliente":"Luis Rojas","productoNombre":"Mouse","total":50.00,
           "revisado":false,"observacion":null,"fechaRevision":null}
        ]
        """;
    server.expect(requestTo(BASE + "/api/v1/pedidos/revisiones?estado=REVISADO"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

    // Act
    List<PedidoRevisionDto> revisiones = client.listarRevisiones("REVISADO");

    // Assert
    server.verify();
    assertEquals(2, revisiones.size());
    assertTrue(revisiones.get(0).revisado());
    assertEquals("Conforme", revisiones.get(0).observacion());
    assertNotNull(revisiones.get(0).fechaRevision());
    assertFalse(revisiones.get(1).revisado());
    assertEquals(0, new BigDecimal("50.00").compareTo(revisiones.get(1).total()));
  }

  @Test
  @DisplayName("Map the statistics JSON into a DTO when the service responds 200")
  void mapTheStatisticsJsonIntoADtoWhenTheServiceResponds200() {
    // Arrange
    String json = """
        {"totalPedidos":4,"totalRevisados":1,"totalPendientes":3,"porcentajeRevisado":25.00}
        """;
    server.expect(requestTo(BASE + "/api/v1/pedidos/estadisticas/revisiones"))
        .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

    // Act
    EstadisticasRevisionDto estadisticas = client.obtenerEstadisticas();

    // Assert
    assertEquals(4L, estadisticas.totalPedidos());
    assertEquals(1L, estadisticas.totalRevisados());
    assertEquals(3L, estadisticas.totalPendientes());
    assertEquals(0, new BigDecimal("25.00").compareTo(estadisticas.porcentajeRevisado()));
  }

  @Test
  @DisplayName("Translate HTTP 500 into ReportesNoDisponibleException without exposing the technical cause")
  void translateHttp500IntoReportesNoDisponibleExceptionWithoutExposingTheTechnicalCause() {
    // Arrange
    server.expect(requestTo(BASE + "/api/v1/pedidos/revisiones"))
        .andRespond(withServerError());

    // Act
    ReportesNoDisponibleException error = assertThrows(ReportesNoDisponibleException.class,
        () -> client.listarRevisiones(null));

    // Assert: el mensaje para el usuario no contiene trazas ni nombres de clases técnicas.
    assertTrue(error.getMessage().contains("no está disponible"));
    assertFalse(error.getMessage().contains("Exception"));
  }

  @Test
  @DisplayName("Translate HTTP 400 into ReportesClientException carrying the service message")
  void translateHttp400IntoReportesClientExceptionCarryingTheServiceMessage() {
    // Arrange
    String json = "{\"title\":\"Parámetro inválido\",\"status\":400,\"detail\":\"estado inválido\"}";
    server.expect(requestTo(BASE + "/api/v1/pedidos/revisiones?estado=XYZ"))
        .andRespond(withStatus(HttpStatus.BAD_REQUEST)
            .contentType(MediaType.APPLICATION_JSON).body(json));

    // Act
    ReportesClientException error = assertThrows(ReportesClientException.class,
        () -> client.listarRevisiones("XYZ"));

    // Assert
    assertEquals(400, error.getStatus());
    assertEquals("estado inválido", error.getMessage());
  }

  @Test
  @DisplayName("Translate a refused connection into ReportesNoDisponibleException when port 8083 is down")
  void translateARefusedConnectionIntoReportesNoDisponibleExceptionWhenPort8083IsDown() {
    // Arrange: cliente real (sin servidor simulado) apuntando a un puerto cerrado.
    SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
    factory.setConnectTimeout(Duration.ofMillis(500));
    factory.setReadTimeout(Duration.ofMillis(500));
    PedidoReporteRestClient clienteCaido = new PedidoReporteRestClient(
        RestClient.builder().requestFactory(factory).build(), "http://localhost:1");

    // Act / Assert
    assertThrows(ReportesNoDisponibleException.class, clienteCaido::obtenerEstadisticas);
    assertThrows(ReportesNoDisponibleException.class, () -> clienteCaido.listarRevisiones(null));
  }
}
