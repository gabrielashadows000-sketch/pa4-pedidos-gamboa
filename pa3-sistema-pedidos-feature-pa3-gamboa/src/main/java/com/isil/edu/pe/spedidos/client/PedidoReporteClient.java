package com.isil.edu.pe.spedidos.client;

import com.isil.edu.pe.spedidos.client.dto.EstadisticasRevisionDto;
import com.isil.edu.pe.spedidos.client.dto.PedidoRevisionDto;
import java.util.List;

/**
 * PA4 - Contrato del cliente HTTP hacia pedidos-reportes-service.
 */
public interface PedidoReporteClient {

  /**
   * Consume {@code GET /api/v1/pedidos/revisiones[?estado=PENDIENTE|REVISADO]}.
   *
   * @param estado {@code PENDIENTE}, {@code REVISADO} o {@code null}/vacío para todos
   * @throws ReportesNoDisponibleException si el servicio no responde o responde 5xx
   * @throws ReportesClientException si el servicio responde 4xx
   */
  List<PedidoRevisionDto> listarRevisiones(String estado);

  /**
   * Consume {@code GET /api/v1/pedidos/estadisticas/revisiones}.
   *
   * @throws ReportesNoDisponibleException si el servicio no responde o responde 5xx
   */
  EstadisticasRevisionDto obtenerEstadisticas();
}
