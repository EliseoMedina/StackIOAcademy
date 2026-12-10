package com.stackio.academy.controlador;

import com.stackio.academy.modelo.Interaccion;
import com.stackio.academy.modelo.Prospecto;
import com.stackio.academy.servicio.CampanaService;
import com.stackio.academy.servicio.InteraccionService;
import com.stackio.academy.servicio.ProspectoService;
import com.stackio.academy.servicio.impl.CampanaServiceImpl;
import com.stackio.academy.servicio.impl.InteraccionServiceImpl;
import com.stackio.academy.servicio.impl.ProspectoServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Controlador MVC para el registro público de prospectos y su gestión interna por el asesor.
 */
@WebServlet(name = "ProspectoController", urlPatterns = {"/registro", "/prospectos"})
public class ProspectoController extends HttpServlet {

    private transient ProspectoService prospectoService;
    private transient CampanaService campanaService;
    private transient InteraccionService interaccionService;

    @Override
    public void init() {
        this.prospectoService = new ProspectoServiceImpl();
        this.campanaService = new CampanaServiceImpl();
        this.interaccionService = new InteraccionServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String ruta = req.getServletPath();
        if ("/registro".equals(ruta)) {
            mostrarFormularioPublico(req, resp);
            return;
        }
        mostrarListadoProspectos(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String ruta = req.getServletPath();
        if ("/registro".equals(ruta)) {
            procesarRegistroPublico(req, resp);
            return;
        }
        procesarCambioEstado(req, resp);
    }

    private void mostrarFormularioPublico(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("campanas", campanaService.listarCampanas());
        } catch (RuntimeException e) {
            req.setAttribute("error", "No se pudieron cargar las campañas disponibles: " + e.getMessage());
        }
        req.getRequestDispatcher("/registro.jsp").forward(req, resp);
    }

    private void procesarRegistroPublico(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String nombres = req.getParameter("nombres");
        String correo = req.getParameter("correo");
        String telefono = req.getParameter("telefono");
        String idCampanaTexto = req.getParameter("idCampana");

        try {
            int idCampana = parsearEntero(idCampanaTexto, "Debe seleccionar una campaña válida");
            Prospecto nuevo = new Prospecto();
            nuevo.setNombres(nombres);
            nuevo.setCorreo(correo);
            nuevo.setTelefono(telefono);
            nuevo.setIdCampana(idCampana);

            prospectoService.registrarProspecto(nuevo);
            req.setAttribute("mensaje", "Registro exitoso");
        } catch (RuntimeException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("nombresIngresado", nombres);
            req.setAttribute("correoIngresado", correo);
            req.setAttribute("telefonoIngresado", telefono);
            req.setAttribute("campanaSeleccionada", parsearEnteroOpcional(idCampanaTexto));
        }

        mostrarFormularioPublico(req, resp);
    }

    private void mostrarListadoProspectos(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Integer idCampanaFiltro = parsearEnteroOpcional(req.getParameter("idCampana"));
        String estadoFiltro = req.getParameter("estado");
        Integer idProspectoDetalle = parsearEnteroOpcional(req.getParameter("idProspecto"));

        try {
            req.setAttribute("campanas", campanaService.listarCampanas());
            List<Prospecto> prospectos = prospectoService.listarProspectos(idCampanaFiltro, estadoFiltro);
            req.setAttribute("prospectos", prospectos);
            req.setAttribute("filtroCampana", idCampanaFiltro);
            req.setAttribute("filtroEstado", estadoFiltro == null ? "" : estadoFiltro.trim());

            if (idProspectoDetalle != null) {
                prospectoService.buscarPorId(idProspectoDetalle).ifPresent(p -> {
                    req.setAttribute("prospectoSeleccionado", p);
                    List<Interaccion> historial = interaccionService.listarPorProspecto(p.getIdProspecto());
                    req.setAttribute("interacciones", historial);
                });
            }
        } catch (RuntimeException e) {
            req.setAttribute("error", e.getMessage());
        }

        req.getRequestDispatcher("/prospectos.jsp").forward(req, resp);
    }

    private void procesarCambioEstado(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            int idProspecto = parsearEntero(req.getParameter("idProspecto"), "Prospecto inválido");
            String nuevoEstado = req.getParameter("estado");
            prospectoService.cambiarEstado(idProspecto, nuevoEstado);
            req.setAttribute("mensaje", "Estado del prospecto actualizado correctamente.");
        } catch (RuntimeException e) {
            req.setAttribute("error", e.getMessage());
        }
        mostrarListadoProspectos(req, resp);
    }

    private int parsearEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto == null ? "" : texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private Integer parsearEnteroOpcional(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            int valor = Integer.parseInt(texto.trim());
            return valor > 0 ? valor : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
