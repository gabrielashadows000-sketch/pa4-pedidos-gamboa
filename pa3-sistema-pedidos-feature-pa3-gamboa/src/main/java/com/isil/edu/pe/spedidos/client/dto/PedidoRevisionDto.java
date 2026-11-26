package com.isil.edu.pe.spedidos.client.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * PA4 - DTO de transporte de {@code GET /api/v1/pedidos/revisiones} (pedidos-reportes-service).
 *
 * <p>No es una entidad JPA ni se comparte entre aplicaciones: cada servicio mantiene su propia
 * copia del contrato JSON. {@code observacion} y {@code fechaRevision} son {@code null} mientras el
 * pedido está pendiente.</p>
 */
public record PedidoRevisionDto(
    Long pedidoId,
    String cliente,
    String productoNombre,
    BigDecimal total,
    boolean revisado,
    String observacion,
    LocalDateTime fechaRevision
) {
}
