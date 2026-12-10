package com.stackio.academy.servicio;

import com.stackio.academy.modelo.Curso;
import java.util.List;

/**
 * Contrato de lógica de negocio para la gestión de cursos.
 */
public interface CursoService {

    List<Curso> listarCursos();

    Curso crearCurso(Curso curso);
}
