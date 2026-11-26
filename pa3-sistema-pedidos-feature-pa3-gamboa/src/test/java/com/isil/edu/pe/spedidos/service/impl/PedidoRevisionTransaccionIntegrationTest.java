package com.isil.edu.pe.spedidos.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import com.isil.edu.pe.spedidos.exception.PedidoException;
import com.isil.edu.pe.spedidos.exception.PedidoNoEncontradoException;
import com.isil.edu.pe.spedidos.exception.PedidoYaRevisadoException;
import com.isil.edu.pe.spedidos.repository.PedidoRevisionJdbcRepository;
import com.isil.edu.pe.spedidos.service.PedidoRevisionService;
import com.isil.edu.pe.spedidos.service.domain.RevisionPedido;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

/**
 * PA4 - Integración transaccional sobre H2 (modo MySQL).
 *
 * <p>La clase NO es {@code @Transactional}: la transacción que se prueba es la del Service
 * ({@code @Transactional} en {@code revisarPedido}), por lo que el commit y el rollback son
 * reales y se verifican con consultas JDBC posteriores, fuera de esa transacción.</p>
 */
@SpringBootTest
@ActiveProfiles("test")
class PedidoRevisionTransaccionIntegrationTest {

  @Autowired
  private PedidoRevisionService service;

  @Autowired
  private JdbcTemplate jdbc;

  /** Spy: ejecuta el SQL real salvo cuando se le indica fallar (caso de rollback). */
  @MockitoSpyBean
  private PedidoRevisionJdbcRepository repository;

  @BeforeEach
  @AfterEach
  void limpiarTablas() {
    // Orden: primero la tabla hija (FK pedido_revision -> pedido).
    jdbc.update("DELETE FROM pedido_revision");
    jdbc.update("DELETE FROM pedido");
  }

  @Test
  @DisplayName("Commit both writes when a valid review is registered for a pending order")
  void commitBothWritesWhenAValidReviewIsRegisteredForAPendingOrder() {
    // Arrange
    long pedidoId = insertarPedido();

    // Act
    RevisionPedido resultado = service.revisarPedido(pedidoId, "Revisado por supervisión");

    // Assert
    assertEquals(pedidoId, resultado.pedidoId());
    assertTrue(estaRevisado(pedidoId));
    assertEquals(1, contarRevisiones(pedidoId));
    assertEquals("Revisado por supervisión", jdbc.queryForObject(
        "SELECT observacion FROM pedido_revision WHERE pedido_id = ?", String.class, pedidoId));
  }

  @Test
  @DisplayName("Roll back the UPDATE when the INSERT into pedido_revision fails")
  void rollBackTheUpdateWhenTheInsertIntoPedidoRevisionFails() {
    // Arrange: el UPDATE real se ejecuta; el INSERT falla a propósito.
    long pedidoId = insertarPedido();
    doThrow(new DataIntegrityViolationException("Fallo simulado en INSERT pedido_revision"))
        .when(repository).insertarRevision(anyLong(), anyString(), any(LocalDateTime.class));

    // Act
    assertThrows(DataIntegrityViolationException.class,
        () -> service.revisarPedido(pedidoId, "Esta revisión no debe confirmarse"));

    // Assert: el UPDATE sí se ejecutó (primera escritura) pero fue revertido.
    verify(repository).marcarComoRevisado(pedidoId);
    assertFalse(estaRevisado(pedidoId), "revisado debe conservar su valor anterior (false)");
    assertEquals(0, contarRevisiones(pedidoId));
  }

  @Test
  @DisplayName("Reject the second review without creating another row when the order is already reviewed")
  void rejectTheSecondReviewWithoutCreatingAnotherRowWhenTheOrderIsAlreadyReviewed() {
    // Arrange
    long pedidoId = insertarPedido();
    service.revisarPedido(pedidoId, "Primera revisión");

    // Act
    assertThrows(PedidoYaRevisadoException.class,
        () -> service.revisarPedido(pedidoId, "Segunda revisión"));

    // Assert
    assertTrue(estaRevisado(pedidoId));
    assertEquals(1, contarRevisiones(pedidoId));
    assertEquals("Primera revisión", jdbc.queryForObject(
        "SELECT observacion FROM pedido_revision WHERE pedido_id = ?", String.class, pedidoId));
  }

  @Test
  @DisplayName("Write nothing when the id is invalid, the observation is blank or the order does not exist")
  void writeNothingWhenTheIdIsInvalidTheObservationIsBlankOrTheOrderDoesNotExist() {
    // Arrange
    long pedidoId = insertarPedido();

    // Act / Assert
    assertThrows(PedidoException.class, () -> service.revisarPedido(0L, "ok"));
    assertThrows(PedidoException.class, () -> service.revisarPedido(pedidoId, "   "));
    assertThrows(PedidoNoEncontradoException.class, () -> service.revisarPedido(987654L, "ok"));

    assertFalse(estaRevisado(pedidoId));
    assertEquals(0, contarRevisiones(pedidoId));
  }

  // ---------------------------------------------------------------- utilitarios

  private long insertarPedido() {
    jdbc.update(
        """
        INSERT INTO pedido (cliente, producto_codigo, producto_nombre,
                            precio_unitario, cantidad, total, fecha)
        VALUES (?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
        """,
        "Ana Torres", "LAP-001", "Laptop",
        new BigDecimal("2500.00"), 1, new BigDecimal("2500.00"));
    return jdbc.queryForObject("SELECT MAX(id) FROM pedido", Long.class);
  }

  private boolean estaRevisado(long pedidoId) {
    return Boolean.TRUE.equals(jdbc.queryForObject(
        "SELECT revisado FROM pedido WHERE id = ?", Boolean.class, pedidoId));
  }

  private int contarRevisiones(long pedidoId) {
    return jdbc.queryForObject(
        "SELECT COUNT(*) FROM pedido_revision WHERE pedido_id = ?", Integer.class, pedidoId);
  }
}
