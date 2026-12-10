<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="paginaActual" value="reportes" scope="request"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Reportes de conversión | Stack IO Academy</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/estilos.css">
</head>
<body>
<%@ include file="/WEB-INF/jspf/navegacion.jspf" %>

<main id="contenido-principal" class="contenedor">
    <h1>Reportes de conversión por campaña</h1>
    <p class="subtitulo">Consulta prospectos captados, inscritos, tasa de conversión y costos unitarios por campaña.</p>

    <div aria-live="assertive" aria-atomic="true">
        <c:if test="${not empty error}">
            <div class="alerta alerta-error" role="alert">
                Error: <c:out value="${error}"/>
            </div>
        </c:if>
    </div>

    <section class="tarjeta" aria-labelledby="titulo-filtro-reporte">
        <h2 id="titulo-filtro-reporte">Filtrar por canal y exportar</h2>
        <form method="get" action="${pageContext.request.contextPath}/reportes" class="fila-campos">
            <div class="campo">
                <label for="canal">Canal publicitario</label>
                <select id="canal" name="canal" aria-describedby="ayuda-canal-reporte">
                    <option value="">Todos los canales</option>
                    <c:forEach var="ca" items="${canales}">
                        <option value="<c:out value='${ca}'/>"
                                <c:if test="${canalSeleccionado == ca}">selected</c:if>>
                            <c:out value="${ca}"/>
                        </option>
                    </c:forEach>
                </select>
                <small id="ayuda-canal-reporte" class="ayuda">El filtro seleccionado también aplica al archivo CSV descargado.</small>
            </div>

            <div class="acciones">
                <button type="submit" class="btn btn-primario">Consultar reporte</button>
                <button type="submit" name="exportar" value="csv" class="btn btn-secundario">Exportar a CSV (UTF-8)</button>
                <a class="btn btn-neutro" href="${pageContext.request.contextPath}/reportes">Ver todos</a>
            </div>
        </form>
    </section>

    <section class="tarjeta" aria-labelledby="titulo-tabla-reporte">
        <h2 id="titulo-tabla-reporte">Indicadores de conversión</h2>
        <div class="tabla-responsive">
            <table>
                <thead>
                <tr>
                    <th scope="col">Campaña</th>
                    <th scope="col">Canal</th>
                    <th scope="col">Presupuesto</th>
                    <th scope="col">Prospectos</th>
                    <th scope="col">Inscritos</th>
                    <th scope="col">Tasa de conversión</th>
                    <th scope="col">Costo por prospecto</th>
                    <th scope="col">Costo por inscrito</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="r" items="${reportes}">
                    <tr>
                        <td><c:out value="${r.campana}"/></td>
                        <td><c:out value="${r.canal}"/></td>
                        <td>$<fmt:formatNumber value="${r.presupuesto}" minFractionDigits="2" maxFractionDigits="2"/></td>
                        <td><c:out value="${r.prospectos}"/></td>
                        <td><c:out value="${r.inscritos}"/></td>
                        <td><fmt:formatNumber value="${r.tasaConversion}" minFractionDigits="2" maxFractionDigits="2"/> %</td>
                        <td>$<fmt:formatNumber value="${r.costoPorProspecto}" minFractionDigits="2" maxFractionDigits="2"/></td>
                        <td>$<fmt:formatNumber value="${r.costoPorInscrito}" minFractionDigits="2" maxFractionDigits="2"/></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty reportes}">
                    <tr>
                        <td colspan="8">No existen campañas para mostrar con el canal seleccionado.</td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>
</main>

<footer class="pie-pagina">
    Stack IO Academy &mdash; Analítica de Marketing Educativo
</footer>
</body>
</html>
