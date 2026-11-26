package com.isil.edu.pe.pedidos.reportes.controller;

import com.isil.edu.pe.pedidos.reportes.controller.dto.EstadisticasRevisionDto;
import com.isil.edu.pe.pedidos.reportes.controller.dto.PedidoRevisionDto;
import com.isil.edu.pe.pedidos.reportes.service.PedidoRevisionReporteService;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * PA4 - Recursos REST nuevos. El Controller solo delega en el Service; no hay SQL ni cálculos.
 */
@RestController
@RequestMapping("/api/v1/pedidos")
public class PedidoRevisionReporteController {

  private final PedidoRevisionReporteService service;

  public PedidoRevisionReporteController(PedidoRevisionReporteService service) {
    this.service = service;
  }

  /** GET /api/v1/pedidos/revisiones?estado=PENDIENTE|REVISADO */
  @GetMapping(value = "/revisiones", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<List<PedidoRevisionDto>> listarRevisiones(
      @RequestParam(required = false) String estado) {
    return ResponseEntity.ok(service.listarRevisiones(estado));
  }

  /** GET /api/v1/pedidos/estadisticas/revisiones */
  @GetMapping(value = "/estadisticas/revisiones", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<EstadisticasRevisionDto> estadisticas() {
    return ResponseEntity.ok(service.obtenerEstadisticas());
  }

}
