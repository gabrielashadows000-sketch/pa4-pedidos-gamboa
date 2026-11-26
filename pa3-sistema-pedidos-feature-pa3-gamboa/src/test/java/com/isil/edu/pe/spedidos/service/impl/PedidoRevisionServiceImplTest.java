package com.isil.edu.pe.spedidos.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.isil.edu.pe.spedidos.exception.PedidoException;
import com.isil.edu.pe.spedidos.exception.PedidoNoEncontradoException;
import com.isil.edu.pe.spedidos.exception.PedidoYaRevisadoException;
import com.isil.edu.pe.spedidos.repository.PedidoRevisionJdbcRepository;
import com.isil.edu.pe.spedidos.service.domain.RevisionPedido;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * PA4 - Pruebas unitarias del Service: el Repository se aísla con Mockito.
 */
@ExtendWith(MockitoExtension.class)
class PedidoRevisionServiceImplTest {

  @Mock
  private PedidoRevisionJdbcRepository repository;

  @InjectMocks
  private PedidoRevisionServiceImpl service;

  @Test
  @DisplayName("Execute UPDATE before INSERT and return the review when the order is pending")
  void executeUpdateBeforeInsertAndReturnTheReviewWhenTheOrderIsPending() {
    // Arrange
    when(repository.bloquearYConsultarRevisado(10L)).thenReturn(false);
    when(repository.marcarComoRevisado(10L)).thenReturn(1);
    when(repository.insertarRevision(anyLong(), anyString(), any(LocalDateTime.class)))
        .thenReturn(1);

    // Act
    RevisionPedido resultado = service.revisarPedido(10L, "  Todo conforme  ");

    // Assert
    assertEquals(10L, resultado.pedidoId());
    assertEquals("Todo conforme", resultado.observacion());
    InOrder orden = inOrder(repository);
    orden.verify(repository).marcarComoRevisado(10L);
    orden.verify(repository).insertarRevision(anyLong(), anyString(), any(LocalDateTime.class));
  }

  @Test
  @DisplayName("Reject without touching the database when the order id is zero, negative or null")
  void rejectWithoutTouchingTheDatabaseWhenTheOrderIdIsZeroNegativeOrNull() {
    // Arrange / Act / Assert
    assertThrows(PedidoException.class, () -> service.revisarPedido(0L, "ok"));
    assertThrows(PedidoException.class, () -> service.revisarPedido(-5L, "ok"));
    assertThrows(PedidoException.class, () -> service.revisarPedido(null, "ok"));
    verifyNoInteractions(repository);
  }

  @Test
  @DisplayName("Reject without touching the database when the observation is blank or null")
  void rejectWithoutTouchingTheDatabaseWhenTheObservationIsBlankOrNull() {
    // Arrange / Act / Assert
    assertThrows(PedidoException.class, () -> service.revisarPedido(1L, "   "));
    assertThrows(PedidoException.class, () -> service.revisarPedido(1L, ""));
    assertThrows(PedidoException.class, () -> service.revisarPedido(1L, null));
    verifyNoInteractions(repository);
  }

  @Test
  @DisplayName("Throw PedidoNoEncontradoException and write nothing when the order does not exist")
  void throwPedidoNoEncontradoExceptionAndWriteNothingWhenTheOrderDoesNotExist() {
    // Arrange
    when(repository.bloquearYConsultarRevisado(999L)).thenReturn(null);

    // Act
    assertThrows(PedidoNoEncontradoException.class, () -> service.revisarPedido(999L, "ok"));

    // Assert
    verify(repository, never()).marcarComoRevisado(anyLong());
    verify(repository, never())
        .insertarRevision(anyLong(), anyString(), any(LocalDateTime.class));
  }

  @Test
  @DisplayName("Throw PedidoYaRevisadoException and write nothing when the order was already reviewed")
  void throwPedidoYaRevisadoExceptionAndWriteNothingWhenTheOrderWasAlreadyReviewed() {
    // Arrange
    when(repository.bloquearYConsultarRevisado(7L)).thenReturn(true);

    // Act
    assertThrows(PedidoYaRevisadoException.class, () -> service.revisarPedido(7L, "otra vez"));

    // Assert
    verify(repository, never()).marcarComoRevisado(anyLong());
    verify(repository, never())
        .insertarRevision(anyLong(), anyString(), any(LocalDateTime.class));
  }
}
