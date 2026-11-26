package com.isil.edu.pe.spedidos.controller;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.isil.edu.pe.spedidos.client.PedidoReporteClient;
import com.isil.edu.pe.spedidos.client.ReportesClientException;
import com.isil.edu.pe.spedidos.client.ReportesNoDisponibleException;
import com.isil.edu.pe.spedidos.client.dto.EstadisticasRevisionDto;
import com.isil.edu.pe.spedidos.client.dto.PedidoRevisionDto;
import com.isil.edu.pe.spedidos.exception.PedidoYaRevisadoException;
import com.isil.edu.pe.spedidos.service.PedidoRevisionService;
import com.isil.edu.pe.spedidos.service.domain.RevisionPedido;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

/**
 * PA4 - Integración Spring MVC del Controller de supervisión con Service y cliente simulados.
 */
@ExtendWith(MockitoExtension.class)
class PedidoSupervisionControllerTest {

  @Mock
  private PedidoRevisionService revisionService;

  @Mock
  private PedidoReporteClient reporteClient;

  private MockMvc mockMvc;

  private final Authentication operador = new UsernamePasswordAuthenticationToken(
      "operador", "n/a", List.of(new SimpleGrantedAuthority("ROLE_OPERADOR")));

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders
        .standaloneSetup(new PedidoSupervisionController(revisionService, reporteClient))
        .setViewResolvers(new InternalResourceViewResolver("/WEB-INF/views/", ".jsp"))
        .build();
  }

  @Test
  @DisplayName("Render the supervision view with listing and statistics when the reports service is up")
  void renderTheSupervisionViewWithListingAndStatisticsWhenTheReportsServiceIsUp()
      throws Exception {
    // Arrange
    PedidoRevisionDto pendiente = new PedidoRevisionDto(
        1L, "Ana Torres", "Laptop", new BigDecimal("2500.00"), false, null, null);
    when(reporteClient.listarRevisiones(null)).thenReturn(List.of(pendiente));
    when(reporteClient.obtenerEstadisticas())
        .thenReturn(new EstadisticasRevisionDto(1, 0, 1, new BigDecimal("0.00")));

    // Act / Assert
    mockMvc.perform(get("/supervision/pedidos").principal(operador))
        .andExpect(status().isOk())
        .andExpect(view().name("supervision-pedidos"))
        .andExpect(model().attributeExists("revisiones", "estadisticas"))
        .andExpect(model().attribute("puedeRevisar", true))
        .andExpect(model().attributeDoesNotExist("errorServicio"));
  }

  @Test
  @DisplayName("Respond 503 with a friendly message and no exception when the reports service is down")
  void respond503WithAFriendlyMessageAndNoExceptionWhenTheReportsServiceIsDown()
      throws Exception {
    // Arrange
    when(reporteClient.listarRevisiones(null)).thenThrow(new ReportesNoDisponibleException(
        "El servicio de reportes no está disponible en este momento.",
        new IllegalStateException("Connection refused")));

    // Act / Assert: la vista se muestra igual, con estado 503 y sin trazas.
    mockMvc.perform(get("/supervision/pedidos").principal(operador))
        .andExpect(status().isServiceUnavailable())
        .andExpect(view().name("supervision-pedidos"))
        .andExpect(model().attribute("errorServicio",
            "El servicio de reportes no está disponible en este momento."))
        .andExpect(model().attributeDoesNotExist("estadisticas"));
  }

  @Test
  @DisplayName("Respond 400 when the reports service rejects the estado filter")
  void respond400WhenTheReportsServiceRejectsTheEstadoFilter() throws Exception {
    // Arrange
    when(reporteClient.listarRevisiones("XYZ"))
        .thenThrow(new ReportesClientException(400, "El estado debe ser PENDIENTE o REVISADO."));

    // Act / Assert
    mockMvc.perform(get("/supervision/pedidos").param("estado", "XYZ").principal(operador))
        .andExpect(status().isBadRequest())
        .andExpect(model().attribute("errorServicio", "El estado debe ser PENDIENTE o REVISADO."));
  }

  @Test
  @DisplayName("Redirect with a success flash message when the review is confirmed (Post/Redirect/Get)")
  void redirectWithASuccessFlashMessageWhenTheReviewIsConfirmed() throws Exception {
    // Arrange
    when(revisionService.revisarPedido(5L, "Conforme"))
        .thenReturn(new RevisionPedido(5L, "Conforme", LocalDateTime.now()));

    // Act / Assert
    mockMvc.perform(post("/supervision/pedidos/5/revisar").param("observacion", "Conforme"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/supervision/pedidos"))
        .andExpect(flash().attributeExists("exito"));
  }

  @Test
  @DisplayName("Redirect with an error flash message when the order was already reviewed")
  void redirectWithAnErrorFlashMessageWhenTheOrderWasAlreadyReviewed() throws Exception {
    // Arrange
    when(revisionService.revisarPedido(5L, "Otra vez"))
        .thenThrow(new PedidoYaRevisadoException(5L));

    // Act / Assert
    mockMvc.perform(post("/supervision/pedidos/5/revisar").param("observacion", "Otra vez"))
        .andExpect(redirectedUrl("/supervision/pedidos"))
        .andExpect(flash().attributeExists("error"))
        .andExpect(flash().attributeCount(1));
  }

  @Test
  @DisplayName("Redirect with an error and never call the service when the path id is not numeric")
  void redirectWithAnErrorAndNeverCallTheServiceWhenThePathIdIsNotNumeric() throws Exception {
    // Arrange / Act
    mockMvc.perform(post("/supervision/pedidos/abc/revisar").param("observacion", "ok"))
        .andExpect(redirectedUrl("/supervision/pedidos"))
        .andExpect(flash().attributeExists("error"));

    // Assert
    verify(revisionService, never()).revisarPedido(org.mockito.ArgumentMatchers.any(), anyString());
  }
}
