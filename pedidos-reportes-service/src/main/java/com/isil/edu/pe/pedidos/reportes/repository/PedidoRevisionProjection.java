package com.isil.edu.pe.pedidos.reportes.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Fila del LEFT JOIN pedido / pedido_revision. */
public record PedidoRevisionProjection(
    Long pedidoId, String cliente, String productoNombre, BigDecimal total,
    boolean revisado, String observacion, LocalDateTime fechaRevision) {
}
