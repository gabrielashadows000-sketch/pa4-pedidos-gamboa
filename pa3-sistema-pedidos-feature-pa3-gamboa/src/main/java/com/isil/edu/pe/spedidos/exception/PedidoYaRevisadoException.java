package com.isil.edu.pe.spedidos.exception;

/**
 * PA4: el pedido ya fue revisado; no se permite una segunda revisión (equivale a HTTP 409).
 */
public class PedidoYaRevisadoException extends PedidoException {

  public PedidoYaRevisadoException(Long pedidoId) {
    super("El pedido " + pedidoId + " ya fue revisado; no se permite una segunda revisión.");
  }
}
