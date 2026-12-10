package com.stackio.academy.controlador;

import com.stackio.academy.modelo.Campana;
import com.stackio.academy.servicio.CampanaService;
import com.stackio.academy.servicio.CursoService;
import com.stackio.academy.servicio.impl.CampanaServiceImpl;
import com.stackio.academy.servicio.impl.CursoServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Controlador MVC para crear, listar y editar campañas publicitarias.
 */
@WebServlet(name = "CampanaController", urlPatterns = {"/campanas"})
public class CampanaController extends HttpServlet {

    private transient CampanaService campanaService;
    private transient CursoService cursoService;

    @Override
    public void init() {
        this.campanaService = new CampanaServiceImpl();
        this.cursoService = new CursoServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        cargarVistaCampanas(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String idCampanaTexto = req.getParameter("idCampana");

        try {
            Campana campana = construirDesdePeticion(req);
            if (idCampanaTexto != null && !idCampanaTexto.isBlank()) {
                campana.setIdCampana(Integer.parseInt(idCampanaTexto.trim()));
                campanaService.actualizarCampana(campana);
                req.setAttribute("mensaje", "Campaña actualizada correctamente.");
            } else {
                campanaService.crearCampana(campana);
                req.setAttribute("mensaje", "Campaña registrada correctamente.");
            }
        } catch (RuntimeException e) {
            req.setAttribute("error", e.getMessage());
        }

        cargarVistaCampanas(req, resp);
    }

    private void cargarVistaCampanas(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            String editarTexto = req.getParameter("editar");
            if (editarTexto != null && !editarTexto.isBlank()) {
                int idEditar = Integer.parseInt(editarTexto.trim());
                campanaService.buscarPorId(idEditar)
                        .ifPresent(c -> req.setAttribute("campanaEditar", c));
            }
            req.setAttribute("campanas", campanaService.listarCampanas());
            req.setAttribute("cursos", cursoService.listarCursos());
        } catch (RuntimeException e) {
            req.setAttribute("error", e.getMessage());
        }
        req.getRequestDispatcher("/campanas.jsp").forward(req, resp);
    }

    private Campana construirDesdePeticion(HttpServletRequest req) {
        Campana campana = new Campana();
        campana.setNombre(req.getParameter("nombre"));
        campana.setCanal(req.getParameter("canal"));

        String presupuestoTexto = req.getParameter("presupuesto");
        try {
            campana.setPresupuesto(new BigDecimal(presupuestoTexto == null ? "" : presupuestoTexto.trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El presupuesto debe ser un número válido");
        }

        String inicioTexto = req.getParameter("fechaInicio");
        try {
            campana.setFechaInicio(LocalDate.parse(inicioTexto == null ? "" : inicioTexto.trim()));
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("La fecha de inicio es inválida");
        }

        String finTexto = req.getParameter("fechaFin");
        if (finTexto != null && !finTexto.isBlank()) {
            try {
                campana.setFechaFin(LocalDate.parse(finTexto.trim()));
            } catch (RuntimeException e) {
                throw new IllegalArgumentException("La fecha de fin es inválida");
            }
        }

        String cursoTexto = req.getParameter("idCurso");
        try {
            campana.setIdCurso(Integer.parseInt(cursoTexto == null ? "" : cursoTexto.trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Debe seleccionar un curso válido");
        }

        return campana;
    }
}
