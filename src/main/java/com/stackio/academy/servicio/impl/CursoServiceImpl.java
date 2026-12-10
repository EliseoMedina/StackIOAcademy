package com.stackio.academy.servicio.impl;

import com.stackio.academy.dao.CursoDAO;
import com.stackio.academy.dao.impl.CursoDAOImpl;
import com.stackio.academy.modelo.Curso;
import com.stackio.academy.servicio.CursoService;
import java.math.BigDecimal;
import java.util.List;

/**
 * Implementación de la lógica de negocio para los cursos de la academia.
 */
public class CursoServiceImpl implements CursoService {

    private final CursoDAO cursoDAO;

    public CursoServiceImpl() {
        this(new CursoDAOImpl());
    }

    public CursoServiceImpl(CursoDAO cursoDAO) {
        this.cursoDAO = cursoDAO;
    }

    @Override
    public List<Curso> listarCursos() {
        return cursoDAO.listarTodos();
    }

    @Override
    public Curso crearCurso(Curso curso) {
        if (curso == null) {
            throw new IllegalArgumentException("Los datos del curso son obligatorios");
        }
        String nombre = curso.getNombre() == null ? "" : curso.getNombre().trim();
        if (nombre.isEmpty() || nombre.length() > 80) {
            throw new IllegalArgumentException("El nombre del curso es obligatorio (máximo 80 caracteres)");
        }
        if (curso.getPrecio() == null || curso.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio del curso debe ser mayor que cero");
        }
        curso.setNombre(nombre);
        return cursoDAO.insertar(curso);
    }
}
