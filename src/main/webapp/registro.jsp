<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="paginaActual" value="registro" scope="request"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Registro de prospectos | Stack IO Academy</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/estilos.css">
</head>
<body>
<%@ include file="/WEB-INF/jspf/navegacion.jspf" %>

<main id="contenido-principal" class="contenedor">
    <section class="tarjeta tarjeta-angosta" aria-labelledby="titulo-registro">
        <h1 id="titulo-registro">Solicita información de nuestros programas</h1>
        <p class="subtitulo">Completa estos cuatro datos y un asesor de Stack IO Academy se comunicará contigo.</p>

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
                    Error en el registro: <c:out value="${error}"/>
                </div>
            </c:if>
        </div>

        <form method="post" action="${pageContext.request.contextPath}/registro" novalidate>
            <div class="campo">
                <label for="nombres">Nombres y apellidos</label>
                <input type="text"
                       id="nombres"
                       name="nombres"
                       value="<c:out value='${nombresIngresado}'/>"
                       required
                       maxlength="80"
                       autocomplete="name"
                       aria-describedby="ayuda-nombres">
                <small id="ayuda-nombres" class="ayuda">Escribe tu nombre completo (máximo 80 caracteres).</small>
            </div>

            <div class="campo">
                <label for="correo">Correo electrónico</label>
                <input type="email"
                       id="correo"
                       name="correo"
                       value="<c:out value='${correoIngresado}'/>"
                       required
                       maxlength="100"
                       autocomplete="email"
                       aria-describedby="ayuda-correo">
                <small id="ayuda-correo" class="ayuda">Ejemplo: nombre@dominio.com. Solo se permite un registro por correo.</small>
            </div>

            <div class="campo">
                <label for="telefono">Teléfono de contacto (opcional)</label>
                <input type="tel"
                       id="telefono"
                       name="telefono"
                       value="<c:out value='${telefonoIngresado}'/>"
                       maxlength="15"
                       autocomplete="tel"
                       aria-describedby="ayuda-telefono">
                <small id="ayuda-telefono" class="ayuda">Número de celular o fijo con hasta 15 dígitos.</small>
            </div>

            <div class="campo">
                <label for="idCampana">Campaña o programa de interés</label>
                <select id="idCampana"
                        name="idCampana"
                        required
                        aria-describedby="ayuda-campana">
                    <option value="">Selecciona una campaña</option>
                    <c:forEach var="c" items="${campanas}">
                        <option value="${c.idCampana}"
                                <c:if test="${campanaSeleccionada == c.idCampana}">selected</c:if>>
                            <c:out value="${c.nombre}"/> &mdash; <c:out value="${c.nombreCurso}"/> (<c:out value="${c.canal}"/>)
                        </option>
                    </c:forEach>
                </select>
                <small id="ayuda-campana" class="ayuda">Indica la campaña publicitaria o curso por el que llegaste.</small>
            </div>

            <div class="acciones">
                <button type="submit" class="btn btn-primario">Registrarme ahora</button>
            </div>
        </form>
    </section>
</main>

<footer class="pie-pagina">
    Stack IO Academy &mdash; Formación tecnológica especializada
</footer>
</body>
</html>
