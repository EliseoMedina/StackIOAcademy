package com.stackio.academy.controlador;

import com.stackio.academy.modelo.UsuarioInterno;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Set;

/**
 * Filtro de seguridad basado en sesión y rol (ASESOR / ANALISTA).
 * Protege los módulos administrativos y evita acceso directo sin pasar por controladores.
 */
@WebFilter("/*")
public class FiltroAutenticacion implements Filter {

    private static final Set<String> RUTAS_PUBLICAS = Set.of(
            "/", "/index.jsp", "/registro", "/login", "/logout", "/estilos.css"
    );

    private static final Set<String> RUTAS_ASESOR = Set.of(
            "/campanas", "/cursos", "/prospectos", "/interacciones"
    );

    private static final Set<String> RUTAS_ANALISTA = Set.of(
            "/reportes"
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String ruta = req.getServletPath();
        String ctx = req.getContextPath();

        // Redirigir accesos directos a archivos .jsp hacia sus controladores MVC
        if ("/registro.jsp".equals(ruta)) {
            resp.sendRedirect(ctx + "/registro");
            return;
        }
        if ("/login.jsp".equals(ruta)) {
            resp.sendRedirect(ctx + "/login");
            return;
        }
        if ("/campanas.jsp".equals(ruta)) {
            resp.sendRedirect(ctx + "/campanas");
            return;
        }
        if ("/prospectos.jsp".equals(ruta)) {
            resp.sendRedirect(ctx + "/prospectos");
            return;
        }
        if ("/reportes.jsp".equals(ruta)) {
            resp.sendRedirect(ctx + "/reportes");
            return;
        }

        if (RUTAS_PUBLICAS.contains(ruta)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession sesion = req.getSession(false);
        UsuarioInterno usuario = sesion == null
                ? null
                : (UsuarioInterno) sesion.getAttribute("usuarioAutenticado");

        if (usuario == null) {
            resp.sendRedirect(ctx + "/login?requerido=1");
            return;
        }

        String rol = usuario.getRol();
        if (RUTAS_ASESOR.contains(ruta) && !"ASESOR".equals(rol)) {
            denegarAcceso(req, resp, "Este módulo es exclusivo para usuarios con rol ASESOR.");
            return;
        }
        if (RUTAS_ANALISTA.contains(ruta) && !"ANALISTA".equals(rol)) {
            denegarAcceso(req, resp, "Este módulo es exclusivo para usuarios con rol ANALISTA.");
            return;
        }

        chain.doFilter(request, response);
    }

    private void denegarAcceso(HttpServletRequest req, HttpServletResponse resp, String mensaje)
            throws ServletException, IOException {
        resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
        req.setAttribute("error", mensaje);
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }
}
