package com.isil.edu.pe.spedidos.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * PA4 - Seguridad y CSRF de la supervisión, con el contexto completo (puerto 8083 cerrado en test).
 */
@SpringBootTest
@ActiveProfiles("test")
class PedidoSupervisionSecurityIntegrationTest {

  private MockMvc mockMvc;

  @Autowired
  private WebApplicationContext context;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
  }

  @Test
  @DisplayName("Redirect anonymous user to login when accessing the supervision page")
  void redirectAnonymousUserToLoginWhenAccessingTheSupervisionPage() throws Exception {
    // Arrange / Act / Assert
    mockMvc.perform(get("/supervision/pedidos")).andExpect(status().is3xxRedirection());
  }

  @Test
  @DisplayName("Reject the review POST when OPERADOR omits the CSRF token")
  void rejectTheReviewPostWhenOperadorOmitsTheCsrfToken() throws Exception {
    // Arrange / Act / Assert
    mockMvc.perform(post("/supervision/pedidos/1/revisar")
            .with(user("operador").roles("OPERADOR"))
            .param("observacion", "ok"))
        .andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("Reject the review POST when CONSULTA submits a valid CSRF token")
  void rejectTheReviewPostWhenConsultaSubmitsAValidCsrfToken() throws Exception {
    // Arrange / Act / Assert
    mockMvc.perform(post("/supervision/pedidos/1/revisar")
            .with(user("consulta").roles("CONSULTA"))
            .with(csrf())
            .param("observacion", "ok"))
        .andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("Redirect with an error message when OPERADOR reviews a non-existent order")
  void redirectWithAnErrorMessageWhenOperadorReviewsANonExistentOrder() throws Exception {
    // Arrange / Act / Assert: ID no registrado -> PRG con mensaje, sin escrituras.
    mockMvc.perform(post("/supervision/pedidos/987654/revisar")
            .with(user("operador").roles("OPERADOR"))
            .with(csrf())
            .param("observacion", "Revisión de prueba"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/supervision/pedidos"))
        .andExpect(flash().attributeExists("error"));
  }

  @Test
  @DisplayName("Show the view with HTTP 503 when CONSULTA opens the page and the reports service is down")
  void showTheViewWithHttp503WhenConsultaOpensThePageAndTheReportsServiceIsDown()
      throws Exception {
    // Arrange / Act / Assert
    mockMvc.perform(get("/supervision/pedidos").with(user("consulta").roles("CONSULTA")))
        .andExpect(status().isServiceUnavailable())
        .andExpect(forwardedUrl("/WEB-INF/views/supervision-pedidos.jsp"))
        .andExpect(model().attributeExists("errorServicio"))
        .andExpect(model().attribute("puedeRevisar", false));
  }
}
