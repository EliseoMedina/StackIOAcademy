package com.stackio.academy.controlador;

import com.stackio.academy.modelo.Curso;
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

/**
 * Controlador MVC para el registro de cursos disponibles en la academia.
 */
@WebServlet(name = "CursoController", urlPatterns = {"/cursos"})
public class CursoController extends HttpServlet {

    private transient CursoService cursoService;
    private transient CampanaService campanaService;

    @Override
    public void init() {
        this.cursoService = new CursoServiceImpl();
        this.campanaService = new CampanaServiceImpl();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            Curso curso = new Curso();
            curso.setNombre(req.getParameter("nombreCurso"));
            String precioTexto = req.getParameter("precioCurso");
            try {
                curso.setPrecio(new BigDecimal(precioTexto == null ? "" : precioTexto.trim()));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("El precio del curso debe ser un número válido");
            }
            cursoService.crearCurso(curso);
            req.setAttribute("mensaje", "Curso registrado correctamente.");
        } catch (RuntimeException e) {
            req.setAttribute("error", e.getMessage());
        }

        req.setAttribute("campanas", campanaService.listarCampanas());
        req.setAttribute("cursos", cursoService.listarCursos());
        req.getRequestDispatcher("/campanas.jsp").forward(req, resp);
    }
}
