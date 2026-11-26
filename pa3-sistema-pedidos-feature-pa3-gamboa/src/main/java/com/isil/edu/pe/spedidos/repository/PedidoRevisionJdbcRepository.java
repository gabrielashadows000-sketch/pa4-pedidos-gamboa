package com.isil.edu.pe.spedidos.repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * PA4 - Escrituras locales de la revisión de pedidos con Spring JDBC.
 *
 * <p>Todo el SQL es parametrizado (parámetros con nombre); ningún valor del usuario se
 * concatena en la sentencia. Este repositorio <strong>no abre ni cierra transacciones</strong>:
 * participa de la transacción iniciada por {@code PedidoRevisionServiceImpl}, porque
 * {@link NamedParameterJdbcTemplate} usa la conexión asociada al hilo por el
 * {@code DataSourceTransactionManager}/{@code JpaTransactionManager}.</p>
 */
@Repository
public class PedidoRevisionJdbcRepository {

  private final NamedParameterJdbcTemplate jdbc;

  public PedidoRevisionJdbcRepository(NamedParameterJdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  /**
   * Bloquea la fila del pedido (SELECT ... FOR UPDATE) y devuelve su indicador {@code revisado}.
   * El bloqueo evita que dos revisiones simultáneas pasen la validación a la vez.
   *
   * @return {@code null} si el pedido no existe; si existe, {@code true}/{@code false}
   */
  public Boolean bloquearYConsultarRevisado(long pedidoId) {
    List<Boolean> resultado = jdbc.query(
        "SELECT revisado FROM pedido WHERE id = :id FOR UPDATE",
        Map.of("id", pedidoId),
        (rs, rowNum) -> rs.getBoolean("revisado")
    );
    return resultado.isEmpty() ? null : resultado.get(0);
  }

  /**
   * Primera escritura: marca el pedido como revisado (solo si aún no lo estaba).
   *
   * @return filas afectadas (1 si se actualizó)
   */
  public int marcarComoRevisado(long pedidoId) {
    return jdbc.update(
        "UPDATE pedido SET revisado = TRUE WHERE id = :id AND revisado = FALSE",
        Map.of("id", pedidoId)
    );
  }

  /**
   * Segunda escritura: registra la evidencia de la revisión.
   *
   * @return filas insertadas (1 si se insertó)
   */
  public int insertarRevision(long pedidoId, String observacion, LocalDateTime fechaRevision) {
    MapSqlParameterSource parametros = new MapSqlParameterSource()
        .addValue("pedidoId", pedidoId)
        .addValue("observacion", observacion)
        .addValue("fecha", Timestamp.valueOf(fechaRevision));

    return jdbc.update(
        """
        INSERT INTO pedido_revision (pedido_id, observacion, fecha_revision)
        VALUES (:pedidoId, :observacion, :fecha)
        """,
        parametros
    );
  }
}
