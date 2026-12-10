package com.stackio.academy.dao;

import com.stackio.academy.modelo.Curso;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos para la gestión de cursos.
 */
public interface CursoDAO {

    /**
     * Lista todos los cursos ordenados alfabéticamente.
     */
    List<Curso> listarTodos();

    /**
     * Busca un curso por su identificador.
     */
    Optional<Curso> buscarPorId(int idCurso);

    /**
     * Registra un nuevo curso y retorna la entidad con su identificador generado.
     */
    Curso insertar(Curso curso);
}
