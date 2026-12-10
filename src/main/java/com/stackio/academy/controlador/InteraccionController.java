package com.stackio.academy.controlador;

import com.stackio.academy.modelo.Interaccion;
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

/**
 * Controlador MVC para registrar y consultar interacciones con prospectos.
 */
@WebServlet(name = "InteraccionController", urlPatterns = {"/interacciones"})
public class InteraccionController extends HttpServlet {

    private transient InteraccionService interaccionService;
    private transient ProspectoService prospectoService;
    private transient CampanaService campanaService;

    @Override
    public void init() {
        this.interaccionService = new InteraccionServiceImpl();
        this.prospectoService = new ProspectoServiceImpl();
        this.campanaService = new CampanaServiceImpl();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String idProspectoTexto = req.getParameter("idProspecto");

        try {
            int idProspecto;
            try {
                idProspecto = Integer.parseInt(idProspectoTexto == null ? "" : idProspectoTexto.trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Identificador de prospecto inválido");
            }

            Interaccion interaccion = new Interaccion();
            interaccion.setIdProspecto(idProspecto);
            interaccion.setTipo(req.getParameter("tipo"));
            interaccion.setDetalle(req.getParameter("detalle"));

            interaccionService.registrarInteraccion(interaccion);
            req.setAttribute("mensaje", "Interacción registrada correctamente.");

            prospectoService.buscarPorId(idProspecto).ifPresent(p -> {
                req.setAttribute("prospectoSeleccionado", p);
                req.setAttribute("interacciones", interaccionService.listarPorProspecto(p.getIdProspecto()));
            });
        } catch (RuntimeException e) {
            req.setAttribute("error", e.getMessage());
        }

        req.setAttribute("campanas", campanaService.listarCampanas());
        req.setAttribute("prospectos", prospectoService.listarProspectos(null, null));
        req.getRequestDispatcher("/prospectos.jsp").forward(req, resp);
    }
}
