package com.isil.edu.pe.pedidos.reportes.repository;

import com.isil.edu.pe.pedidos.reportes.service.domain.EstadoRevision;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * PA4 - Consultas de solo lectura sobre revisiones, con Spring JDBC y SQL parametrizado.
 */
@Repository
public class PedidoRevisionReporteJdbcRepository {

  private static final String SELECT_BASE = """
      SELECT p.id, p.cliente, p.producto_nombre, p.total, p.revisado,
             r.observacion, r.fecha_revision
        FROM pedido p
        LEFT JOIN pedido_revision r ON r.pedido_id = p.id
      """;

  private static final RowMapper<PedidoRevisionProjection> MAPPER = (rs, rowNum) -> {
    Timestamp fecha = rs.getTimestamp("fecha_revision");
    return new PedidoRevisionProjection(
        rs.getLong("id"),
        rs.getString("cliente"),
        rs.getString("producto_nombre"),
        rs.getBigDecimal("total"),
        rs.getBoolean("revisado"),
        rs.getString("observacion"),
        fecha == null ? null : fecha.toLocalDateTime());
  };

  private final NamedParameterJdbcTemplate jdbc;

  public PedidoRevisionReporteJdbcRepository(NamedParameterJdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  /** @param estado {@code null} para todos los pedidos */
  public List<PedidoRevisionProjection> listarRevisiones(EstadoRevision estado) {
    if (estado == null) {
      return jdbc.query(SELECT_BASE + " ORDER BY p.id DESC", Map.of(), MAPPER);
    }
    return jdbc.query(
        SELECT_BASE + " WHERE p.revisado = :revisado ORDER BY p.id DESC",
        Map.of("revisado", estado.valorRevisado()),
        MAPPER);
  }

  public ConteoRevisionProjection contar() {
    return jdbc.queryForObject(
        """
        SELECT COUNT(*) AS total,
               COALESCE(SUM(CASE WHEN revisado = TRUE THEN 1 ELSE 0 END), 0) AS revisados
          FROM pedido
        """,
        Map.of(),
        (rs, rowNum) -> new ConteoRevisionProjection(rs.getLong("total"), rs.getLong("revisados")));
  }
}
