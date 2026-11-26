package com.isil.edu.pe.pedidos.reportes.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.isil.edu.pe.pedidos.reportes.controller.dto.EstadisticasRevisionDto;
import com.isil.edu.pe.pedidos.reportes.controller.dto.PedidoRevisionDto;
import com.isil.edu.pe.pedidos.reportes.exception.ApiExceptionHandler;
import com.isil.edu.pe.pedidos.reportes.exception.EstadoRevisionInvalidoException;
import com.isil.edu.pe.pedidos.reportes.service.PedidoRevisionReporteService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** Contrato REST (JSON y códigos HTTP) con el Service simulado. */
@ExtendWith(MockitoExtension.class)
class PedidoRevisionReporteControllerTest {

  @Mock
  private PedidoRevisionReporteService service;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.standaloneSetup(new PedidoRevisionReporteController(service))
        .setControllerAdvice(new ApiExceptionHandler())
        .build();
  }

  @Test
  @DisplayName("Return 200 JSON with observation and date when the order is reviewed")
  void return200JsonWithObservationAndDateWhenTheOrderIsReviewed() throws Exception {
    // Arrange
    when(service.listarRevisiones("REVISADO")).thenReturn(List.of(new PedidoRevisionDto(
        1L, "Ana Torres", "Laptop", new BigDecimal("2500.00"), true, "Conforme",
        LocalDateTime.of(2026, 11, 20, 10, 15, 30))));

    // Act / Assert
    mockMvc.perform(get("/api/v1/pedidos/revisiones").param("estado", "REVISADO"))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$[0].pedidoId").value(1))
        .andExpect(jsonPath("$[0].revisado").value(true))
        .andExpect(jsonPath("$[0].observacion").value("Conforme"))
        .andExpect(jsonPath("$[0].fechaRevision").exists());
  }

  @Test
  @DisplayName("Return 400 JSON error when the estado parameter is invalid")
  void return400JsonErrorWhenTheEstadoParameterIsInvalid() throws Exception {
    // Arrange
    when(service.listarRevisiones("XYZ"))
        .thenThrow(new EstadoRevisionInvalidoException("El estado debe ser PENDIENTE o REVISADO."));

    // Act / Assert
    mockMvc.perform(get("/api/v1/pedidos/revisiones").param("estado", "XYZ"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.detail").value("El estado debe ser PENDIENTE o REVISADO."));
  }

  @Test
  @DisplayName("Return the four statistics fields in JSON when the statistics resource is requested")
  void returnTheFourStatisticsFieldsInJsonWhenTheStatisticsResourceIsRequested() throws Exception {
    // Arrange
    when(service.obtenerEstadisticas())
        .thenReturn(new EstadisticasRevisionDto(4, 1, 3, new BigDecimal("25.00")));

    // Act / Assert
    mockMvc.perform(get("/api/v1/pedidos/estadisticas/revisiones"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalPedidos").value(4))
        .andExpect(jsonPath("$.totalRevisados").value(1))
        .andExpect(jsonPath("$.totalPendientes").value(3))
        .andExpect(jsonPath("$.porcentajeRevisado").value(25.00));
  }
}
