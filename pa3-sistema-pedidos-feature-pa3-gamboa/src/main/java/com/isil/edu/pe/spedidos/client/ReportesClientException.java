package com.isil.edu.pe.spedidos.client;

/**
 * PA4: pedidos-reportes-service rechazó la solicitud con HTTP 4xx (por ejemplo, estado inválido).
 */
public class ReportesClientException extends RuntimeException {

  private final int status;

  public ReportesClientException(int status, String message) {
    super(message);
    this.status = status;
  }

  public int getStatus() {
    return status;
  }
}
