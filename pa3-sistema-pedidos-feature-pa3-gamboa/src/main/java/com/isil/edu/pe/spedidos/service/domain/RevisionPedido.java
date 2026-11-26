package com.isil.edu.pe.spedidos.service.domain;

import java.time.LocalDateTime;

/**
 * PA4: resultado de negocio de una revisión confirmada.
 */
public record RevisionPedido(Long pedidoId, String observacion, LocalDateTime fechaRevision) {
}
