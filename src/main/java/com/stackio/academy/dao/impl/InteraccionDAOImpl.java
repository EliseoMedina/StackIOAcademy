package com.stackio.academy.dao.impl;

import com.stackio.academy.config.ConexionDB;
import com.stackio.academy.dao.InteraccionDAO;
import com.stackio.academy.dao.PersistenciaException;
import com.stackio.academy.modelo.Interaccion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC de {@link InteraccionDAO}.
 */
public class InteraccionDAOImpl implements InteraccionDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO interaccion (id_prospecto, tipo, detalle) VALUES (?, ?, ?)";

    private static final String SQL_LISTAR_PROSPECTO =
            "SELECT i.id_interaccion, i.id_prospecto, i.tipo, i.detalle, i.fecha, p.nombres AS nombre_prospecto "
            + "FROM interaccion i INNER JOIN prospecto p ON i.id_prospecto = p.id_prospecto "
            + "WHERE i.id_prospecto = ? ORDER BY i.fecha DESC, i.id_interaccion DESC";

    private static final String SQL_LISTAR_RECIENTES =
            "SELECT i.id_interaccion, i.id_prospecto, i.tipo, i.detalle, i.fecha, p.nombres AS nombre_prospecto "
            + "FROM interaccion i INNER JOIN prospecto p ON i.id_prospecto = p.id_prospecto "
            + "ORDER BY i.fecha DESC, i.id_interaccion DESC LIMIT ?";

    @Override
    public Interaccion insertar(Interaccion interaccion) {
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, interaccion.getIdProspecto());
            ps.setString(2, interaccion.getTipo());
            ps.setString(3, interaccion.getDetalle());
            ps.executeUpdate();
            try (ResultSet llaves = ps.getGeneratedKeys()) {
                if (llaves.next()) {
                    interaccion.setIdInteraccion(llaves.getInt(1));
                }
            }
            return interaccion;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar la interacción.", e);
        }
    }

    @Override
    public List<Interaccion> listarPorProspecto(int idProspecto) {
        List<Interaccion> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_LISTAR_PROSPECTO)) {
            ps.setInt(1, idProspecto);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearInteraccion(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar interacciones del prospecto.", e);
        }
    }

    @Override
    public List<Interaccion> listarRecientes(int limite) {
        List<Interaccion> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_LISTAR_RECIENTES)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearInteraccion(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar interacciones recientes.", e);
        }
    }

    private Interaccion mapearInteraccion(ResultSet rs) throws SQLException {
        Interaccion interaccion = new Interaccion();
        interaccion.setIdInteraccion(rs.getInt("id_interaccion"));
        interaccion.setIdProspecto(rs.getInt("id_prospecto"));
        interaccion.setTipo(rs.getString("tipo"));
        interaccion.setDetalle(rs.getString("detalle"));
        Timestamp fecha = rs.getTimestamp("fecha");
        if (fecha != null) {
            interaccion.setFecha(fecha.toLocalDateTime());
        }
        interaccion.setNombreProspecto(rs.getString("nombre_prospecto"));
        return interaccion;
    }
}
