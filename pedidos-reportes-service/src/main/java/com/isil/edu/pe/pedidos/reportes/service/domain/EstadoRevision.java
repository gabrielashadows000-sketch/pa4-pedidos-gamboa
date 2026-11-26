package com.isil.edu.pe.pedidos.reportes.service.domain;

/** Filtro permitido para el listado de revisiones. */
public enum EstadoRevision {
  PENDIENTE(false),
  REVISADO(true);

  private final boolean valorRevisado;

  EstadoRevision(boolean valorRevisado) {
    this.valorRevisado = valorRevisado;
  }

  public boolean valorRevisado() {
    return valorRevisado;
  }
}
