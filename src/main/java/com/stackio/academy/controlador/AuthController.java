package com.stackio.academy.controlador;

import com.stackio.academy.modelo.UsuarioInterno;
import com.stackio.academy.servicio.AuthService;
import com.stackio.academy.servicio.impl.AuthServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Optional;

/**
 * Controlador MVC para el inicio y cierre de sesión de usuarios internos.
 */
@WebServlet(name = "AuthController", urlPatterns = {"/login", "/logout"})
public class AuthController extends HttpServlet {

    private transient AuthService authService;

    @Override
    public void init() {
        this.authService = new AuthServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String ruta = req.getServletPath();
        if ("/logout".equals(ruta)) {
            cerrarSesion(req, resp);
            return;
        }
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String ruta = req.getServletPath();
        if ("/logout".equals(ruta)) {
            cerrarSesion(req, resp);
            return;
        }

        String usuario = req.getParameter("usuario");
        String clave = req.getParameter("clave");

        try {
            Optional<UsuarioInterno> autenticado = authService.autenticar(usuario, clave);
            if (autenticado.isPresent()) {
                HttpSession sesionAnterior = req.getSession(false);
                if (sesionAnterior != null) {
                    sesionAnterior.invalidate();
                }
                HttpSession nuevaSesion = req.getSession(true);
                UsuarioInterno cuenta = autenticado.get();
                nuevaSesion.setAttribute("usuarioAutenticado", cuenta);

                if ("ANALISTA".equals(cuenta.getRol())) {
                    resp.sendRedirect(req.getContextPath() + "/reportes");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/campanas");
                }
                return;
            }
            req.setAttribute("error", "Usuario o contraseña incorrectos.");
            req.setAttribute("usuarioIngresado", usuario);
        } catch (RuntimeException e) {
            req.setAttribute("error", "No fue posible validar las credenciales: " + e.getMessage());
        }

        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    private void cerrarSesion(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession sesion = req.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
        resp.sendRedirect(req.getContextPath() + "/login?cerrado=1");
    }
}
