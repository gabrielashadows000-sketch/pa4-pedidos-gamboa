package com.isil.edu.pe.spedidos.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;

/**
 * PA4 - Evidencia de trazabilidad de la revisión de un pedido.
 *
 * <p>Esta entidad <strong>solo describe el esquema</strong> (Hibernate genera la tabla con
 * {@code ddl-auto}). Las escrituras de negocio se hacen con Spring JDBC en
 * {@code PedidoRevisionJdbcRepository}; no existe un {@code JpaRepository} para esta clase.</p>
 *
 * <ul>
 *   <li>Integridad referencial: {@code pedido_id} es FK hacia {@code pedido(id)}.</li>
 *   <li>Restricción única {@code uq_pedido_revision_pedido} sobre {@code pedido_id}: impide
 *       más de una revisión confirmada por pedido, incluso ante concurrencia.</li>
 * </ul>
 */
@Entity
@Table(
    name = "pedido_revision",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_pedido_revision_pedido",
        columnNames = "pedido_id"
    )
)
public class PedidoRevision {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(
      name = "pedido_id",
      nullable = false,
      foreignKey = @ForeignKey(name = "fk_pedido_revision_pedido")
  )
  private Pedido pedido;

  @Column(nullable = false, length = 500)
  private String observacion;

  @Column(name = "fecha_revision", nullable = false)
  private LocalDateTime fechaRevision;

  protected PedidoRevision() {
  }

  public Long getId() {
    return id;
  }

  public Pedido getPedido() {
    return pedido;
  }

  public String getObservacion() {
    return observacion;
  }

  public LocalDateTime getFechaRevision() {
    return fechaRevision;
  }
}
