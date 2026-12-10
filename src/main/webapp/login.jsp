<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="paginaActual" value="login" scope="request"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Acceso interno | Stack IO Academy</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/estilos.css">
</head>
<body>
<%@ include file="/WEB-INF/jspf/navegacion.jspf" %>

<main id="contenido-principal" class="contenedor">
    <section class="tarjeta tarjeta-angosta" aria-labelledby="titulo-login">
        <h1 id="titulo-login">Acceso para personal de Stack IO Academy</h1>
        <p class="subtitulo">Ingresa con tu cuenta de asesor o analista para administrar campañas, prospectos o reportes.</p>

        <c:if test="${param.requerido == '1'}">
            <div class="alerta alerta-error" role="alert" aria-live="assertive">
                Aviso: Debes iniciar sesión para acceder al módulo solicitado.
            </div>
        </c:if>

        <c:if test="${param.cerrado == '1'}">
            <div class="alerta alerta-exito" role="status" aria-live="polite">
                Estado: Has cerrado sesión correctamente.
            </div>
        </c:if>

        <c:if test="${not empty error}">
            <div class="alerta alerta-error" role="alert" aria-live="assertive">
                Error: <c:out value="${error}"/>
            </div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/login">
            <div class="campo">
                <label for="usuario">Usuario</label>
                <input type="text"
                       id="usuario"
                       name="usuario"
                       value="<c:out value='${usuarioIngresado}'/>"
                       required
                       maxlength="40"
                       autocomplete="username"
                       aria-describedby="ayuda-usuario">
                <small id="ayuda-usuario" class="ayuda">Ejemplo: asesor1 o analista1.</small>
            </div>

            <div class="campo">
                <label for="clave">Contraseña</label>
                <input type="password"
                       id="clave"
                       name="clave"
                       required
                       autocomplete="current-password"
                       aria-describedby="ayuda-clave">
                <small id="ayuda-clave" class="ayuda">La contraseña se valida de forma segura mediante hash BCrypt.</small>
            </div>

            <div class="acciones">
                <button type="submit" class="btn btn-primario">Iniciar sesión</button>
                <a class="btn btn-neutro" href="${pageContext.request.contextPath}/registro">Volver al registro público</a>
            </div>
        </form>
    </section>
</main>

<footer class="pie-pagina">
    Stack IO Academy &mdash; Sistema de Captación de Prospectos y Campañas
</footer>
</body>
</html>
