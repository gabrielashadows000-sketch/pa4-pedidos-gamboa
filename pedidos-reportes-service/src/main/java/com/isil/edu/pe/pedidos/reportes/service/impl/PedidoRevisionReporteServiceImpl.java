package com.isil.edu.pe.pedidos.reportes.service.impl;

import com.isil.edu.pe.pedidos.reportes.controller.dto.EstadisticasRevisionDto;
import com.isil.edu.pe.pedidos.reportes.controller.dto.PedidoRevisionDto;
import com.isil.edu.pe.pedidos.reportes.exception.EstadoRevisionInvalidoException;
import com.isil.edu.pe.pedidos.reportes.repository.ConteoRevisionProjection;
import com.isil.edu.pe.pedidos.reportes.repository.PedidoRevisionReporteJdbcRepository;
import com.isil.edu.pe.pedidos.reportes.service.PedidoRevisionReporteService;
import com.isil.edu.pe.pedidos.reportes.service.domain.EstadoRevision;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PedidoRevisionReporteServiceImpl implements PedidoRevisionReporteService {

  private final PedidoRevisionReporteJdbcRepository repository;

  public PedidoRevisionReporteServiceImpl(PedidoRevisionReporteJdbcRepository repository) {
    this.repository = repository;
  }

  @Override
  @Transactional(readOnly = true)
  public List<PedidoRevisionDto> listarRevisiones(String estado) {
    EstadoRevision filtro = parsearEstado(estado);
    return repository.listarRevisiones(filtro).stream().map(PedidoRevisionDto::from).toList();
  }

  @Override
  @Transactional(readOnly = true)
  public EstadisticasRevisionDto obtenerEstadisticas() {
    ConteoRevisionProjection conteo = repository.contar();
    long total = conteo.totalPedidos();
    long revisados = conteo.totalRevisados();
    long pendientes = total - revisados;
    BigDecimal porcentaje = total == 0
        ? BigDecimal.ZERO.setScale(2)
        : BigDecimal.valueOf(revisados * 100L).divide(BigDecimal.valueOf(total), 2,
            RoundingMode.HALF_UP);
    return new EstadisticasRevisionDto(total, revisados, pendientes, porcentaje);
  }

  private EstadoRevision parsearEstado(String estado) {
    if (estado == null || estado.isBlank()) {
      return null;
    }
    try {
      return EstadoRevision.valueOf(estado.trim().toUpperCase());
    } catch (IllegalArgumentException e) {
      throw new EstadoRevisionInvalidoException("El estado debe ser PENDIENTE o REVISADO.");
    }
  }
}
