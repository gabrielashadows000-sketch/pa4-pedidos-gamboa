package com.isil.edu.pe.pedidos.reportes.service;

import com.isil.edu.pe.pedidos.reportes.controller.dto.EstadisticasRevisionDto;
import com.isil.edu.pe.pedidos.reportes.controller.dto.PedidoRevisionDto;
import java.util.List;

public interface PedidoRevisionReporteService {

  /**
   * @param estado PENDIENTE, REVISADO (sin distinguir mayúsculas) o nulo/vacío para todos
   * @throws com.isil.edu.pe.pedidos.reportes.exception.EstadoRevisionInvalidoException si no es válido
   */
  List<PedidoRevisionDto> listarRevisiones(String estado);

  EstadisticasRevisionDto obtenerEstadisticas();
}
