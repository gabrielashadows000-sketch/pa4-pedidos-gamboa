package com.isil.edu.pe.pedidos.reportes.exception;

/** El parámetro {@code estado} no es PENDIENTE ni REVISADO (se traduce a HTTP 400). */
public class EstadoRevisionInvalidoException extends RuntimeException {

  public EstadoRevisionInvalidoException(String mensaje) {
    super(mensaje);
  }
}
