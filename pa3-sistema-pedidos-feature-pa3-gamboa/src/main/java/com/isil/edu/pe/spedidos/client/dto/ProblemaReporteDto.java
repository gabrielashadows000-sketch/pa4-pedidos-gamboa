package com.isil.edu.pe.spedidos.client.dto;

/**
 * PA4 - Cuerpo de error {@code ProblemDetail} (RFC 9457) que publica pedidos-reportes-service.
 */
public record ProblemaReporteDto(String title, int status, String detail) {
}
