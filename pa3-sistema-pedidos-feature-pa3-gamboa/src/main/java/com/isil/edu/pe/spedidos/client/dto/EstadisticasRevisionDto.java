package com.isil.edu.pe.spedidos.client.dto;

import java.math.BigDecimal;

/**
 * PA4 - DTO de transporte de {@code GET /api/v1/pedidos/estadisticas/revisiones}.
 */
public record EstadisticasRevisionDto(
    long totalPedidos,
    long totalRevisados,
    long totalPendientes,
    BigDecimal porcentajeRevisado
) {
}
