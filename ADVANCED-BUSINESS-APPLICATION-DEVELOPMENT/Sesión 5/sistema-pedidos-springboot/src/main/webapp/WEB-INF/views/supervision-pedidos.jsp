<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Supervisión de pedidos - PA4</title>

    <style>
        body {
            font-family: Arial, sans-serif;
            background-color: #f4f6f9;
            margin: 30px;
        }

        h1, h2 {
            color: #243447;
        }

        .estadisticas {
            display: flex;
            flex-wrap: wrap;
            gap: 20px;
            margin: 25px 0;
        }

        .tarjeta {
            background-color: white;
            padding: 20px;
            border-radius: 8px;
            flex: 1;
            min-width: 150px;
            text-align: center;
            box-shadow: 0 2px 5px #ddd;
        }

        .tarjeta h3 {
            margin: 0;
            color: #555;
            font-size: 16px;
        }

        .numero {
            font-size: 32px;
            font-weight: bold;
            margin-top: 12px;
            color: #243447;
        }

        .verde {
            color: #198754;
        }

        .amarillo {
            color: #c47b00;
        }

        .azul {
            color: #0d6efd;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            background-color: white;
            margin-top: 20px;
        }

        th, td {
            padding: 12px;
            border: 1px solid #ddd;
            text-align: left;
        }

        th {
            background-color: #243447;
            color: white;
        }

        .revisado {
            color: green;
            font-weight: bold;
        }

        .pendiente {
            color: #c47b00;
            font-weight: bold;
        }

        .exito {
            background-color: #d4edda;
            color: #155724;
            padding: 12px;
            margin-top: 15px;
            border-radius: 5px;
        }

        .error {
            background-color: #f8d7da;
            color: #721c24;
            padding: 12px;
            margin-top: 15px;
            border-radius: 5px;
        }

        .advertencia {
            background-color: #fff3cd;
            color: #856404;
            padding: 15px;
            margin-top: 15px;
            border-radius: 5px;
        }

        input[type="text"] {
            padding: 8px;
            width: 180px;
            margin-bottom: 5px;
            border: 1px solid #ccc;
            border-radius: 4px;
        }

        button {
            background-color: #198754;
            color: white;
            border: none;
            padding: 9px 15px;
            cursor: pointer;
            border-radius: 4px;
        }

        button:hover {
            background-color: #146c43;
        }

        a {
            color: #0d6efd;
        }

        .pie {
            margin-top: 25px;
            color: #666;
            font-size: 13px;
        }
    </style>
</head>

<body>

<h1>Supervisión de pedidos</h1>

<p>Registro y control de revisión de pedidos - PA4</p>

<a href="${pageContext.request.contextPath}/pedidos">
    Volver al sistema de pedidos
</a>

<c:if test="${not empty exito}">
    <div class="exito">
        <c:out value="${exito}"/>
    </div>
</c:if>

<c:if test="${not empty error}">
    <div class="error">
        <c:out value="${error}"/>
    </div>
</c:if>

<c:if test="${not empty errorReportes}">
    <div class="advertencia">
        <strong>Advertencia:</strong>
        <c:out value="${errorReportes}"/>
    </div>
</c:if>

<c:choose>

    <c:when test="${reportesDisponible}">

        <div class="exito">
            Servicio REST de reportes conectado correctamente.
        </div>

        <h2>Estadísticas de revisión</h2>

        <div class="estadisticas">

            <div class="tarjeta">
                <h3>Total de pedidos</h3>
                <div class="numero">
                    <c:out value="${estadisticas.totalPedidos}"/>
                </div>
            </div>

            <div class="tarjeta">
                <h3>Pedidos revisados</h3>
                <div class="numero verde">
                    <c:out value="${estadisticas.totalRevisados}"/>
                </div>
            </div>

            <div class="tarjeta">
                <h3>Pedidos pendientes</h3>
                <div class="numero amarillo">
                    <c:out value="${estadisticas.totalPendientes}"/>
                </div>
            </div>

            <div class="tarjeta">
                <h3>Porcentaje revisado</h3>
                <div class="numero azul">
                    <fmt:formatNumber
                            value="${estadisticas.porcentajeRevisado}"
                            minFractionDigits="2"
                            maxFractionDigits="2"/>%
                </div>
            </div>

        </div>

    </c:when>

    <c:otherwise>

        <h2>Estadísticas no disponibles</h2>

        <p>
            El listado local permanece disponible.
            Las estadísticas se recuperarán cuando
            el servicio REST vuelva a funcionar.
        </p>

    </c:otherwise>

</c:choose>

<h2>Listado de pedidos</h2>

<table>
    <thead>
    <tr>
        <th>ID</th>
        <th>Cliente</th>
        <th>Producto</th>
        <th>Cantidad</th>
        <th>Total</th>
        <th>Estado</th>
        <th>Observación</th>
        <th>Fecha de revisión</th>
        <th>Acción de supervisión</th>
    </tr>
    </thead>

    <tbody>

    <c:forEach var="pedido" items="${pedidos}">

        <tr>

            <td>
                <c:out value="${pedido.id}"/>
            </td>

            <td>
                <c:out value="${pedido.cliente}"/>
            </td>

            <td>
                <c:out value="${pedido.productoNombre}"/>
            </td>

            <td>
                <c:out value="${pedido.cantidad}"/>
            </td>

            <td>
                S/ <fmt:formatNumber
                        value="${pedido.total}"
                        minFractionDigits="2"
                        maxFractionDigits="2"/>
            </td>

            <td>
                <c:choose>

                    <c:when test="${pedido.revisado}">
                        <span class="revisado">
                            REVISADO
                        </span>
                    </c:when>

                    <c:otherwise>
                        <span class="pendiente">
                            PENDIENTE
                        </span>
                    </c:otherwise>

                </c:choose>
            </td>

            <td>
                <c:choose>

                    <c:when test="${reportesDisponible}">
                        <c:out value="${pedido.observacion}"
                               default="-"/>
                    </c:when>

                    <c:otherwise>
                        No disponible
                    </c:otherwise>

                </c:choose>
            </td>

            <td>
                <c:choose>

                    <c:when test="${reportesDisponible}">
                        <c:out value="${pedido.fechaRevision}"
                               default="-"/>
                    </c:when>

                    <c:otherwise>
                        No disponible
                    </c:otherwise>

                </c:choose>
            </td>

            <td>

                <c:choose>

                    <c:when test="${pedido.revisado}">

                        <span class="revisado">
                            Revisión registrada
                        </span>

                    </c:when>

                    <c:when test="${pageContext.request.isUserInRole('OPERADOR')}">

                        <form method="post"
                              action="${pageContext.request.contextPath}/supervision/pedidos/${pedido.id}/revisar">

                            <input type="hidden"
                                   name="${_csrf.parameterName}"
                                   value="${_csrf.token}"/>

                            <input type="text"
                                   name="observacion"
                                   placeholder="Ingrese observación"
                                   maxlength="255"
                                   required/>

                            <button type="submit">
                                Revisar
                            </button>

                        </form>

                    </c:when>

                    <c:otherwise>
                        Solo consulta
                    </c:otherwise>

                </c:choose>

            </td>

        </tr>

    </c:forEach>

    <c:if test="${empty pedidos}">
        <tr>
            <td colspan="9">
                No existen pedidos registrados.
            </td>
        </tr>
    </c:if>

    </tbody>
</table>

<div class="pie">
    PA4 - Desarrollo de Aplicaciones Empresariales Avanzado |
    Spring Boot, Spring MVC, JDBC, REST y MySQL.
</div>

</body>
</html>
