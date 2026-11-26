<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!doctype html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Supervisión de pedidos - ISIL</title>
    <c:url var="cssUrl" value="/assets/css/app.css"/>
    <link rel="stylesheet" href="${cssUrl}">
    <style>
        .kpis { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; }
        .kpi { background: #f4f6f8; border-radius: 8px; padding: 14px; }
        .kpi strong { display: block; font-size: 1.4rem; }
        .filtro { display: flex; gap: 12px; align-items: end; max-width: 420px; }
        .insignia { display: inline-block; padding: 3px 10px; border-radius: 999px; font-size: .8rem; font-weight: 700; }
        .insignia.revisado { background: #effaf1; border: 1px solid #b8ddbf; }
        .insignia.pendiente { background: #fff8e6; border: 1px solid #ecd596; }
        .form-revisar { display: flex; gap: 8px; }
        .form-revisar input { min-width: 180px; }
        .detalle-revision { color: #5f6368; font-size: .85rem; }
        @media (max-width: 820px) { .kpis { grid-template-columns: 1fr 1fr; } .filtro { max-width: none; } }
    </style>
</head>
<body>
<div class="contenedor">
    <header class="cabecera">
        <div>
            <p class="eyebrow">PA4 · Spring MVC · Spring JDBC transaccional · RestClient</p>
            <h1>Supervisión de pedidos</h1>
            <p class="subtitulo">
                El listado y las estadísticas vienen de pedidos-reportes-service; la revisión se
                confirma en una sola transacción local.
            </p>
        </div>
        <c:url var="logoutUrl" value="/logout"/>
        <form method="post" action="${logoutUrl}">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
            <button type="submit">Cerrar sesión</button>
        </form>
        <div class="flujo">
            Controller → PedidoRevisionService → Repository JDBC → MySQL ·
            Controller → PedidoReporteClient → HTTP → pedidos-reportes-service
        </div>
    </header>

    <c:url var="pedidosUrl" value="/pedidos"/>
    <p><a href="${pedidosUrl}">&larr; Volver a pedidos</a></p>

    <section class="tarjeta">
        <c:if test="${not empty exito}">
            <div class="alerta exito"><c:out value="${exito}"/></div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alerta error"><c:out value="${error}"/></div>
        </c:if>
        <c:if test="${not empty errorServicio}">
            <div class="alerta error"><c:out value="${errorServicio}"/></div>
        </c:if>

        <h2>Resumen de revisiones</h2>
        <c:choose>
            <c:when test="${not empty estadisticas}">
                <div class="kpis">
                    <div class="kpi"><span>Total pedidos</span>
                        <strong><c:out value="${estadisticas.totalPedidos}"/></strong></div>
                    <div class="kpi"><span>Revisados</span>
                        <strong><c:out value="${estadisticas.totalRevisados}"/></strong></div>
                    <div class="kpi"><span>Pendientes</span>
                        <strong><c:out value="${estadisticas.totalPendientes}"/></strong></div>
                    <div class="kpi"><span>% revisado</span>
                        <strong>
                            <fmt:formatNumber value="${estadisticas.porcentajeRevisado}"
                                              minFractionDigits="2" maxFractionDigits="2"/> %
                        </strong></div>
                </div>
            </c:when>
            <c:otherwise>
                <p class="sin-datos">Resumen no disponible.</p>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="tarjeta">
        <h2>Pedidos</h2>

        <c:url var="supervisionUrl" value="/supervision/pedidos"/>
        <form method="get" action="${supervisionUrl}" class="filtro">
            <label>
                Estado
                <select name="estado">
                    <option value="">Todos</option>
                    <option value="PENDIENTE" ${estadoSeleccionado eq 'PENDIENTE' ? 'selected' : ''}>Pendiente</option>
                    <option value="REVISADO" ${estadoSeleccionado eq 'REVISADO' ? 'selected' : ''}>Revisado</option>
                </select>
            </label>
            <button type="submit">Filtrar</button>
        </form>

        <div class="tabla-scroll">
            <table>
                <thead>
                <tr>
                    <th>ID</th>
                    <th>Cliente</th>
                    <th>Producto</th>
                    <th>Total</th>
                    <th>Estado</th>
                    <th>Acción</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="item" items="${revisiones}">
                    <tr>
                        <td><c:out value="${item.pedidoId}"/></td>
                        <td><c:out value="${item.cliente}"/></td>
                        <td><c:out value="${item.productoNombre}"/></td>
                        <td>S/ <fmt:formatNumber value="${item.total}" minFractionDigits="2" maxFractionDigits="2"/></td>
                        <td>
                            <c:choose>
                                <c:when test="${item.revisado}">
                                    <span class="insignia revisado">Revisado</span>
                                    <div class="detalle-revision">
                                        <c:out value="${item.observacion}"/><br>
                                        <c:out value="${item.fechaRevision}"/>
                                    </div>
                                </c:when>
                                <c:otherwise>
                                    <span class="insignia pendiente">Pendiente</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <c:if test="${not item.revisado and puedeRevisar}">
                                <c:url var="revisarUrl" value="/supervision/pedidos/${item.pedidoId}/revisar"/>
                                <form method="post" action="${revisarUrl}" class="form-revisar">
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                    <input name="observacion" required maxlength="500"
                                           placeholder="Observación de la revisión">
                                    <button type="submit">Revisar</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>

                <c:if test="${empty revisiones}">
                    <tr>
                        <td colspan="6" class="sin-datos">No hay pedidos para mostrar.</td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>
</div>
</body>
</html>
