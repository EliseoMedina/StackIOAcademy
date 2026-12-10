<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="paginaActual" value="campanas" scope="request"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Gestión de campañas y cursos | Stack IO Academy</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/estilos.css">
</head>
<body>
<%@ include file="/WEB-INF/jspf/navegacion.jspf" %>

<main id="contenido-principal" class="contenedor">
    <h1>Gestión de campañas y cursos</h1>
    <p class="subtitulo">Administra las campañas publicitarias activas y los cursos ofrecidos por la academia.</p>

    <div aria-live="polite" aria-atomic="true">
        <c:if test="${not empty mensaje}">
            <div class="alerta alerta-exito" role="status">
                Confirmación: <c:out value="${mensaje}"/>
            </div>
        </c:if>
    </div>

    <div aria-live="assertive" aria-atomic="true">
        <c:if test="${not empty error}">
            <div class="alerta alerta-error" role="alert">
                Error: <c:out value="${error}"/>
            </div>
        </c:if>
    </div>

    <section class="tarjeta" aria-labelledby="titulo-form-campana">
        <h2 id="titulo-form-campana">
            <c:choose>
                <c:when test="${not empty campanaEditar}">Editar campaña #<c:out value="${campanaEditar.idCampana}"/></c:when>
                <c:otherwise>Registrar nueva campaña</c:otherwise>
            </c:choose>
        </h2>

        <form method="post" action="${pageContext.request.contextPath}/campanas">
            <c:if test="${not empty campanaEditar}">
                <input type="hidden" name="idCampana" value="${campanaEditar.idCampana}">
            </c:if>

            <div class="fila-campos">
                <div class="campo">
                    <label for="nombre">Nombre de la campaña</label>
                    <input type="text"
                           id="nombre"
                           name="nombre"
                           value="<c:out value='${campanaEditar.nombre}'/>"
                           required
                           maxlength="80"
                           aria-describedby="ayuda-nombre-campana">
                    <small id="ayuda-nombre-campana" class="ayuda">Identificador comercial de la campaña.</small>
                </div>

                <div class="campo">
                    <label for="canal">Canal publicitario</label>
                    <input type="text"
                           id="canal"
                           name="canal"
                           value="<c:out value='${campanaEditar.canal}'/>"
                           required
                           maxlength="30"
                           aria-describedby="ayuda-canal">
                    <small id="ayuda-canal" class="ayuda">Ejemplo: Meta Ads, Google Ads, LinkedIn Ads.</small>
                </div>

                <div class="campo">
                    <label for="presupuesto">Presupuesto (USD)</label>
                    <input type="number"
                           id="presupuesto"
                           name="presupuesto"
                           step="0.01"
                           min="0.01"
                           value="<c:out value='${campanaEditar.presupuesto}'/>"
                           required
                           aria-describedby="ayuda-presupuesto">
                    <small id="ayuda-presupuesto" class="ayuda">Debe ser mayor que cero.</small>
                </div>
            </div>

            <div class="fila-campos">
                <div class="campo">
                    <label for="fechaInicio">Fecha de inicio</label>
                    <input type="date"
                           id="fechaInicio"
                           name="fechaInicio"
                           value="<c:out value='${campanaEditar.fechaInicio}'/>"
                           required>
                </div>

                <div class="campo">
                    <label for="fechaFin">Fecha de fin (opcional)</label>
                    <input type="date"
                           id="fechaFin"
                           name="fechaFin"
                           value="<c:out value='${campanaEditar.fechaFin}'/>">
                </div>

                <div class="campo">
                    <label for="idCurso">Curso asociado</label>
                    <select id="idCurso" name="idCurso" required>
                        <option value="">Selecciona un curso</option>
                        <c:forEach var="cu" items="${cursos}">
                            <option value="${cu.idCurso}"
                                    <c:if test="${not empty campanaEditar and campanaEditar.idCurso == cu.idCurso}">selected</c:if>>
                                <c:out value="${cu.nombre}"/> ($<fmt:formatNumber value="${cu.precio}" minFractionDigits="2" maxFractionDigits="2"/>)
                            </option>
                        </c:forEach>
                    </select>
                </div>
            </div>

            <div class="acciones">
                <button type="submit" class="btn btn-primario">
                    <c:choose>
                        <c:when test="${not empty campanaEditar}">Guardar cambios</c:when>
                        <c:otherwise>Crear campaña</c:otherwise>
                    </c:choose>
                </button>
                <c:if test="${not empty campanaEditar}">
                    <a class="btn btn-neutro" href="${pageContext.request.contextPath}/campanas">Cancelar edición</a>
                </c:if>
            </div>
        </form>
    </section>

    <section class="tarjeta" aria-labelledby="titulo-listado-campanas">
        <h2 id="titulo-listado-campanas">Campañas registradas</h2>
        <div class="tabla-responsive">
            <table>
                <thead>
                <tr>
                    <th scope="col">ID</th>
                    <th scope="col">Campaña</th>
                    <th scope="col">Canal</th>
                    <th scope="col">Curso</th>
                    <th scope="col">Presupuesto</th>
                    <th scope="col">Vigencia</th>
                    <th scope="col">Acciones</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="c" items="${campanas}">
                    <tr>
                        <td><c:out value="${c.idCampana}"/></td>
                        <td><c:out value="${c.nombre}"/></td>
                        <td><c:out value="${c.canal}"/></td>
                        <td><c:out value="${c.nombreCurso}"/></td>
                        <td>$<fmt:formatNumber value="${c.presupuesto}" minFractionDigits="2" maxFractionDigits="2"/></td>
                        <td>
                            <c:out value="${c.fechaInicio}"/>
                            <c:if test="${not empty c.fechaFin}"> al <c:out value="${c.fechaFin}"/></c:if>
                        </td>
                        <td>
                            <a class="btn btn-neutro"
                               href="${pageContext.request.contextPath}/campanas?editar=${c.idCampana}">
                                Editar
                            </a>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty campanas}">
                    <tr>
                        <td colspan="7">No hay campañas registradas en el sistema.</td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>

    <section class="tarjeta" aria-labelledby="titulo-cursos">
        <h2 id="titulo-cursos">Cursos disponibles</h2>
        <form method="post" action="${pageContext.request.contextPath}/cursos" class="fila-campos">
            <div class="campo">
                <label for="nombreCurso">Nombre del curso</label>
                <input type="text" id="nombreCurso" name="nombreCurso" required maxlength="80">
            </div>
            <div class="campo">
                <label for="precioCurso">Precio (USD)</label>
                <input type="number" id="precioCurso" name="precioCurso" step="0.01" min="0.01" required>
            </div>
            <div class="acciones">
                <button type="submit" class="btn btn-secundario">Agregar curso</button>
            </div>
        </form>

        <div class="tabla-responsive">
            <table>
                <thead>
                <tr>
                    <th scope="col">ID</th>
                    <th scope="col">Nombre del curso</th>
                    <th scope="col">Precio</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="cu" items="${cursos}">
                    <tr>
                        <td><c:out value="${cu.idCurso}"/></td>
                        <td><c:out value="${cu.nombre}"/></td>
                        <td>$<fmt:formatNumber value="${cu.precio}" minFractionDigits="2" maxFractionDigits="2"/></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </section>
</main>

<footer class="pie-pagina">
    Stack IO Academy &mdash; Módulo de Asesoría Comercial
</footer>
</body>
</html>
