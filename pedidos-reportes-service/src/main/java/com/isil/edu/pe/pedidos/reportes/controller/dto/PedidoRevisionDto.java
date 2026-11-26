package com.isil.edu.pe.pedidos.reportes.controller.dto;

import com.isil.edu.pe.pedidos.reportes.repository.PedidoRevisionProjection;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PedidoRevisionDto(
    Long pedidoId, String cliente, String productoNombre, BigDecimal total,
    boolean revisado, String observacion, LocalDateTime fechaRevision) {

  public static PedidoRevisionDto from(PedidoRevisionProjection p) {
    return new PedidoRevisionDto(p.pedidoId(), p.cliente(), p.productoNombre(), p.total(),
        p.revisado(), p.observacion(), p.fechaRevision());
  }
}
