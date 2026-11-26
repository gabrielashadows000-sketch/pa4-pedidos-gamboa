package com.isil.edu.pe.pedidos.reportes.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.isil.edu.pe.pedidos.reportes.controller.dto.EstadisticasRevisionDto;
import com.isil.edu.pe.pedidos.reportes.exception.EstadoRevisionInvalidoException;
import com.isil.edu.pe.pedidos.reportes.repository.ConteoRevisionProjection;
import com.isil.edu.pe.pedidos.reportes.repository.PedidoRevisionReporteJdbcRepository;
import com.isil.edu.pe.pedidos.reportes.service.domain.EstadoRevision;
import com.isil.edu.pe.pedidos.reportes.service.impl.PedidoRevisionReporteServiceImpl;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PedidoRevisionReporteServiceImplTest {

  @Mock
  private PedidoRevisionReporteJdbcRepository repository;

  @InjectMocks
  private PedidoRevisionReporteServiceImpl service;

  @Test
  @DisplayName("Calculate pending total and revised percentage when 1 of 4 orders is reviewed")
  void calculatePendingTotalAndRevisedPercentageWhen1Of4OrdersIsReviewed() {
    // Arrange
    when(repository.contar()).thenReturn(new ConteoRevisionProjection(4, 1));

    // Act
    EstadisticasRevisionDto dto = service.obtenerEstadisticas();

    // Assert
    assertEquals(4, dto.totalPedidos());
    assertEquals(1, dto.totalRevisados());
    assertEquals(3, dto.totalPendientes());
    assertEquals(0, new BigDecimal("25.00").compareTo(dto.porcentajeRevisado()));
  }

  @Test
  @DisplayName("Return zero percentage without dividing by zero when there are no orders")
  void returnZeroPercentageWithoutDividingByZeroWhenThereAreNoOrders() {
    // Arrange
    when(repository.contar()).thenReturn(new ConteoRevisionProjection(0, 0));

    // Act
    EstadisticasRevisionDto dto = service.obtenerEstadisticas();

    // Assert
    assertEquals(0, BigDecimal.ZERO.compareTo(dto.porcentajeRevisado()));
    assertEquals(0, dto.totalPendientes());
  }

  @Test
  @DisplayName("Accept estado case-insensitively and pass the enum filter to the repository")
  void acceptEstadoCaseInsensitivelyAndPassTheEnumFilterToTheRepository() {
    // Arrange
    when(repository.listarRevisiones(EstadoRevision.REVISADO)).thenReturn(List.of());

    // Act
    service.listarRevisiones("revisado");

    // Assert
    verify(repository).listarRevisiones(EstadoRevision.REVISADO);
  }

  @Test
  @DisplayName("Reject an invalid estado without querying the repository")
  void rejectAnInvalidEstadoWithoutQueryingTheRepository() {
    // Arrange / Act
    assertThrows(EstadoRevisionInvalidoException.class, () -> service.listarRevisiones("XYZ"));

    // Assert
    verify(repository, never()).listarRevisiones(org.mockito.ArgumentMatchers.any());
  }
}
