package com.isil.edu.pe.spedidos.client;

/**
 * PA4: pedidos-reportes-service no está disponible (conexión rechazada, timeout o HTTP 5xx).
 *
 * <p>El mensaje es apto para mostrarse al usuario; la causa técnica solo viaja en {@code cause}
 * y se registra en el log, nunca en la vista.</p>
 */
public class ReportesNoDisponibleException extends RuntimeException {

  public ReportesNoDisponibleException(String message, Throwable cause) {
    super(message, cause);
  }
}
