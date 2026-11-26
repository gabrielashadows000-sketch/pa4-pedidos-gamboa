package com.isil.edu.pe.spedidos.exception;

/**
 * PA4: el pedido que se desea revisar no existe.
 */
public class PedidoNoEncontradoException extends PedidoException {

  public PedidoNoEncontradoException(Long pedidoId) {
    super("No existe un pedido con id " + pedidoId + ".");
  }
}
