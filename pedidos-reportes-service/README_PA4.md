# pedidos-reportes-service — cambios de PA4

Recursos nuevos (puerto 8083, context-path `/pedidos-reportes-service`):

- `GET /pedidos-reportes-service/api/v1/pedidos/revisiones[?estado=PENDIENTE|REVISADO]`
- `GET /pedidos-reportes-service/api/v1/pedidos/estadisticas/revisiones`

Estado inválido -> `400` (`ProblemDetail`, campo `detail`).

Permisos MySQL: el usuario `spedidos_reportes` debe poder leer la tabla nueva:

    GRANT SELECT ON pedidosdb.pedido_revision TO 'spedidos_reportes'@'%';

Archivos nuevos: controller/PedidoRevisionReporteController, controller/dto/{PedidoRevisionDto,EstadisticasRevisionDto},
service/{PedidoRevisionReporteService, impl/PedidoRevisionReporteServiceImpl, domain/EstadoRevision},
repository/{PedidoRevisionReporteJdbcRepository, PedidoRevisionProjection, ConteoRevisionProjection},
exception/EstadoRevisionInvalidoException; modificado: exception/ApiExceptionHandler.
