<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="paginaActual" value="prospectos" scope="request"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Gestión de prospectos | Stack IO Academy</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/estilos.css">
</head>
<body>
<%@ include file="/WEB-INF/jspf/navegacion.jspf" %>

<main id="contenido-principal" class="contenedor">
    <h1>Gestión de prospectos e interacciones</h1>
    <p class="subtitulo">Filtra prospectos por campaña o estado, actualiza su etapa y registra llamadas, correos o mensajes.</p>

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

    <section class="tarjeta" aria-labelledby="titulo-filtros">
        <h2 id="titulo-filtros">Filtrar prospectos</h2>
        <form method="get" action="${pageContext.request.contextPath}/prospectos" class="fila-campos">
            <div class="campo">
                <label for="filtroCampana">Campaña</label>
                <select id="filtroCampana" name="idCampana">
                    <option value="">Todas las campañas</option>
                    <c:forEach var="c" items="${campanas}">
                        <option value="${c.idCampana}"
                                <c:if test="${filtroCampana == c.idCampana}">selected</c:if>>
                            <c:out value="${c.nombre}"/> (<c:out value="${c.canal}"/>)
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="campo">
                <label for="filtroEstado">Estado</label>
                <select id="filtroEstado" name="estado">
                    <option value="">Todos los estados</option>
                    <option value="NUEVO" <c:if test="${filtroEstado == 'NUEVO'}">selected</c:if>>NUEVO</option>
                    <option value="CONTACTADO" <c:if test="${filtroEstado == 'CONTACTADO'}">selected</c:if>>CONTACTADO</option>
                    <option value="INSCRITO" <c:if test="${filtroEstado == 'INSCRITO'}">selected</c:if>>INSCRITO</option>
                </select>
            </div>

            <div class="acciones">
                <button type="submit" class="btn btn-primario">Aplicar filtros</button>
                <a class="btn btn-neutro" href="${pageContext.request.contextPath}/prospectos">Limpiar</a>
            </div>
        </form>
    </section>

    <section class="tarjeta" aria-labelledby="titulo-tabla-prospectos">
        <h2 id="titulo-tabla-prospectos">Listado de prospectos</h2>
        <div class="tabla-responsive">
            <table>
                <thead>
                <tr>
                    <th scope="col">ID</th>
                    <th scope="col">Nombres</th>
                    <th scope="col">Correo</th>
                    <th scope="col">Teléfono</th>
                    <th scope="col">Campaña</th>
                    <th scope="col">Estado actual</th>
                    <th scope="col">Cambiar estado</th>
                    <th scope="col">Interacciones</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="p" items="${prospectos}">
                    <tr>
                        <td><c:out value="${p.idProspecto}"/></td>
                        <td><c:out value="${p.nombres}"/></td>
                        <td><c:out value="${p.correo}"/></td>
                        <td><c:out value="${empty p.telefono ? 'No registrado' : p.telefono}"/></td>
                        <td><c:out value="${p.nombreCampana}"/></td>
                        <td>
                            <span class="insignia
                                <c:choose>
                                    <c:when test="${p.estado == 'INSCRITO'}">insignia-inscrito</c:when>
                                    <c:when test="${p.estado == 'CONTACTADO'}">insignia-contactado</c:when>
                                    <c:otherwise>insignia-nuevo</c:otherwise>
                                </c:choose>">
                                <c:out value="${p.estado}"/>
                            </span>
                        </td>
                        <td>
                            <form method="post" action="${pageContext.request.contextPath}/prospectos" class="form-en-linea">
                                <input type="hidden" name="idProspecto" value="${p.idProspecto}">
                                <label for="estado-${p.idProspecto}" class="skip-link">Nuevo estado para <c:out value="${p.nombres}"/></label>
                                <select id="estado-${p.idProspecto}" name="estado">
                                    <option value="NUEVO" <c:if test="${p.estado == 'NUEVO'}">selected</c:if>>NUEVO</option>
                                    <option value="CONTACTADO" <c:if test="${p.estado == 'CONTACTADO'}">selected</c:if>>CONTACTADO</option>
                                    <option value="INSCRITO" <c:if test="${p.estado == 'INSCRITO'}">selected</c:if>>INSCRITO</option>
                                </select>
                                <button type="submit" class="btn btn-neutro">Actualizar</button>
                            </form>
                        </td>
                        <td>
                            <a class="btn btn-secundario"
                               href="${pageContext.request.contextPath}/prospectos?idProspecto=${p.idProspecto}#panel-interacciones">
                                Seguimiento
                            </a>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty prospectos}">
                    <tr>
                        <td colspan="8">No se encontraron prospectos con los filtros seleccionados.</td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>

    <section id="panel-interacciones" class="tarjeta" aria-labelledby="titulo-interacciones">
        <h2 id="titulo-interacciones">
            <c:choose>
                <c:when test="${not empty prospectoSeleccionado}">
                    Registrar interacción con <c:out value="${prospectoSeleccionado.nombres}"/>
                </c:when>
                <c:otherwise>Registrar interacción con prospecto</c:otherwise>
            </c:choose>
        </h2>

        <form method="post" action="${pageContext.request.contextPath}/interacciones">
            <div class="fila-campos">
                <div class="campo">
                    <label for="idProspectoInteraccion">Prospecto</label>
                    <select id="idProspectoInteraccion" name="idProspecto" required>
                        <option value="">Selecciona un prospecto</option>
                        <c:forEach var="p" items="${prospectos}">
                            <option value="${p.idProspecto}"
                                    <c:if test="${not empty prospectoSeleccionado and prospectoSeleccionado.idProspecto == p.idProspecto}">selected</c:if>>
                                #<c:out value="${p.idProspecto}"/> &mdash; <c:out value="${p.nombres}"/> (<c:out value="${p.correo}"/>)
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="campo">
                    <label for="tipoInteraccion">Tipo de interacción</label>
                    <select id="tipoInteraccion" name="tipo" required>
                        <option value="LLAMADA">LLAMADA</option>
                        <option value="CORREO">CORREO</option>
                        <option value="MENSAJE">MENSAJE</option>
                    </select>
                </div>
            </div>

            <div class="campo">
                <label for="detalleInteraccion">Detalle del contacto</label>
                <textarea id="detalleInteraccion"
                          name="detalle"
                          rows="3"
                          maxlength="200"
                          required
                          aria-describedby="ayuda-detalle"></textarea>
                <small id="ayuda-detalle" class="ayuda">Resumen breve de la conversación o acuerdo (máximo 200 caracteres).</small>
            </div>

            <div class="acciones">
                <button type="submit" class="btn btn-primario">Guardar interacción</button>
            </div>
        </form>

        <c:if test="${not empty prospectoSeleccionado}">
            <h3>Historial reciente de <c:out value="${prospectoSeleccionado.nombres}"/></h3>
            <div class="tabla-responsive">
                <table>
                    <thead>
                    <tr>
                        <th scope="col">Fecha</th>
                        <th scope="col">Tipo</th>
                        <th scope="col">Detalle</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="i" items="${interacciones}">
                        <tr>
                            <td><c:out value="${i.fecha}"/></td>
                            <td><span class="insignia"><c:out value="${i.tipo}"/></span></td>
                            <td><c:out value="${i.detalle}"/></td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty interacciones}">
                        <tr>
                            <td colspan="3">Este prospecto aún no registra interacciones.</td>
                        </tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </c:if>
    </section>
</main>

<footer class="pie-pagina">
    Stack IO Academy &mdash; Seguimiento Comercial
</footer>
</body>
</html>
