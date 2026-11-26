package com.isil.edu.pe.spedidos.service;

import com.isil.edu.pe.spedidos.service.domain.RevisionPedido;

/**
 * PA4 - Caso de uso "revisar pedido".
 */
public interface PedidoRevisionService {

  /**
   * Marca un pedido como revisado y registra su trazabilidad en una única transacción local.
   *
   * @param pedidoId identificador del pedido; debe ser mayor que cero
   * @param observacion texto de la revisión; no puede ser nulo ni vacío
   * @return datos de la revisión confirmada
   * @throws com.isil.edu.pe.spedidos.exception.PedidoException si los datos son inválidos
   * @throws com.isil.edu.pe.spedidos.exception.PedidoNoEncontradoException si el pedido no existe
   * @throws com.isil.edu.pe.spedidos.exception.PedidoYaRevisadoException si ya fue revisado
   */
  RevisionPedido revisarPedido(Long pedidoId, String observacion);
}
