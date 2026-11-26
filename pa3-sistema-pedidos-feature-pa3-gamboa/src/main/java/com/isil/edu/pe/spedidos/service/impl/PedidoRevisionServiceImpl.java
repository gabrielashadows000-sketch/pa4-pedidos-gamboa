package com.isil.edu.pe.spedidos.service.impl;

import com.isil.edu.pe.spedidos.exception.PedidoException;
import com.isil.edu.pe.spedidos.exception.PedidoNoEncontradoException;
import com.isil.edu.pe.spedidos.exception.PedidoYaRevisadoException;
import com.isil.edu.pe.spedidos.repository.PedidoRevisionJdbcRepository;
import com.isil.edu.pe.spedidos.service.PedidoRevisionService;
import com.isil.edu.pe.spedidos.service.domain.RevisionPedido;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * PA4 - Implementación transaccional de la revisión de pedidos.
 *
 * <p><strong>Frontera transaccional:</strong> el método {@link #revisarPedido} abre una
 * transacción local (MySQL) que contiene exactamente dos escrituras:</p>
 * <ol>
 *   <li>{@code UPDATE pedido SET revisado = TRUE ...}</li>
 *   <li>{@code INSERT INTO pedido_revision ...}</li>
 * </ol>
 * <p>Si cualquiera lanza una excepción de ejecución, Spring revierte ambas
 * ({@code rollback}); si termina sin error, se confirman juntas ({@code commit}).</p>
 *
 * <p>Dentro del bloque <strong>no hay llamadas HTTP</strong> a inventario-service ni a
 * pedidos-reportes-service: una llamada remota no puede revertirse con una transacción local.</p>
 */
@Service
public class PedidoRevisionServiceImpl implements PedidoRevisionService {

  private static final int MAX_OBSERVACION = 500;

  private final PedidoRevisionJdbcRepository repository;

  public PedidoRevisionServiceImpl(PedidoRevisionJdbcRepository repository) {
    this.repository = repository;
  }

  @Override
  @Transactional
  public RevisionPedido revisarPedido(Long pedidoId, String observacion) {
    // 1. Validaciones (sin escrituras).
    if (pedidoId == null || pedidoId <= 0) {
      throw new PedidoException("El identificador del pedido debe ser mayor que cero.");
    }
    if (observacion == null || observacion.isBlank()) {
      throw new PedidoException("La observación de la revisión es obligatoria.");
    }
    String observacionLimpia = observacion.trim();
    if (observacionLimpia.length() > MAX_OBSERVACION) {
      throw new PedidoException(
          "La observación no puede superar los " + MAX_OBSERVACION + " caracteres.");
    }

    // 2. Reglas de negocio: existencia y estado (con bloqueo de la fila).
    Boolean revisado = repository.bloquearYConsultarRevisado(pedidoId);
    if (revisado == null) {
      throw new PedidoNoEncontradoException(pedidoId);
    }
    if (revisado) {
      throw new PedidoYaRevisadoException(pedidoId);
    }

    // 3. Dos escrituras locales: se confirman o se revierten juntas.
    if (repository.marcarComoRevisado(pedidoId) != 1) {
      throw new PedidoYaRevisadoException(pedidoId);
    }
    LocalDateTime fecha = LocalDateTime.now();
    repository.insertarRevision(pedidoId, observacionLimpia, fecha);

    return new RevisionPedido(pedidoId, observacionLimpia, fecha);
  }
}
