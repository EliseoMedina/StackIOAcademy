package com.stackio.academy.dao.impl;

import com.stackio.academy.config.ConexionDB;
import com.stackio.academy.dao.CursoDAO;
import com.stackio.academy.dao.PersistenciaException;
import com.stackio.academy.modelo.Curso;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC de {@link CursoDAO}.
 */
public class CursoDAOImpl implements CursoDAO {

    private static final String SQL_LISTAR =
            "SELECT id_curso, nombre, precio FROM curso ORDER BY nombre ASC";
    private static final String SQL_BUSCAR_ID =
            "SELECT id_curso, nombre, precio FROM curso WHERE id_curso = ?";
    private static final String SQL_INSERTAR =
            "INSERT INTO curso (nombre, precio) VALUES (?, ?)";

    @Override
    public List<Curso> listarTodos() {
        List<Curso> cursos = new ArrayList<>();
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cursos.add(mapearCurso(rs));
            }
            return cursos;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los cursos.", e);
        }
    }

    @Override
    public Optional<Curso> buscarPorId(int idCurso) {
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_BUSCAR_ID)) {
            ps.setInt(1, idCurso);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearCurso(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el curso con ID " + idCurso, e);
        }
    }

    @Override
    public Curso insertar(Curso curso) {
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, curso.getNombre());
            ps.setBigDecimal(2, curso.getPrecio());
            ps.executeUpdate();
            try (ResultSet llaves = ps.getGeneratedKeys()) {
                if (llaves.next()) {
                    curso.setIdCurso(llaves.getInt(1));
                }
            }
            return curso;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar el curso.", e);
        }
    }

    private Curso mapearCurso(ResultSet rs) throws SQLException {
        Curso curso = new Curso();
        curso.setIdCurso(rs.getInt("id_curso"));
        curso.setNombre(rs.getString("nombre"));
        curso.setPrecio(rs.getBigDecimal("precio"));
        return curso;
    }
}
