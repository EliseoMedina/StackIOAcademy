package com.stackio.academy.dao.impl;

import com.stackio.academy.config.ConexionDB;
import com.stackio.academy.dao.PersistenciaException;
import com.stackio.academy.dao.ProspectoDAO;
import com.stackio.academy.modelo.Prospecto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC de {@link ProspectoDAO}.
 */
public class ProspectoDAOImpl implements ProspectoDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO prospecto (nombres, correo, telefono, estado, id_campana) "
            + "VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_BUSCAR_CORREO =
            "SELECT p.id_prospecto, p.nombres, p.correo, p.telefono, p.estado, p.fecha_registro, "
            + "p.id_campana, c.nombre AS nombre_campana "
            + "FROM prospecto p INNER JOIN campana c ON p.id_campana = c.id_campana "
            + "WHERE LOWER(p.correo) = LOWER(?)";

    private static final String SQL_BUSCAR_ID =
            "SELECT p.id_prospecto, p.nombres, p.correo, p.telefono, p.estado, p.fecha_registro, "
            + "p.id_campana, c.nombre AS nombre_campana "
            + "FROM prospecto p INNER JOIN campana c ON p.id_campana = c.id_campana "
            + "WHERE p.id_prospecto = ?";

    private static final String SQL_ACTUALIZAR_ESTADO =
            "UPDATE prospecto SET estado = ? WHERE id_prospecto = ?";

    @Override
    public Prospecto insertar(Prospecto prospecto) {
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, prospecto.getNombres());
            ps.setString(2, prospecto.getCorreo());
            if (prospecto.getTelefono() != null && !prospecto.getTelefono().isBlank()) {
                ps.setString(3, prospecto.getTelefono());
            } else {
                ps.setNull(3, Types.VARCHAR);
            }
            ps.setString(4, prospecto.getEstado());
            ps.setInt(5, prospecto.getIdCampana());
            ps.executeUpdate();
            try (ResultSet llaves = ps.getGeneratedKeys()) {
                if (llaves.next()) {
                    prospecto.setIdProspecto(llaves.getInt(1));
                }
            }
            return prospecto;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar el prospecto.", e);
        }
    }

    @Override
    public Optional<Prospecto> buscarPorCorreo(String correo) {
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_BUSCAR_CORREO)) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearProspecto(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar prospecto por correo.", e);
        }
    }

    @Override
    public Optional<Prospecto> buscarPorId(int idProspecto) {
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_BUSCAR_ID)) {
            ps.setInt(1, idProspecto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearProspecto(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar prospecto por ID.", e);
        }
    }

    @Override
    public List<Prospecto> listarPorFiltros(Integer idCampana, String estado) {
        StringBuilder sql = new StringBuilder(
                "SELECT p.id_prospecto, p.nombres, p.correo, p.telefono, p.estado, p.fecha_registro, "
                + "p.id_campana, c.nombre AS nombre_campana "
                + "FROM prospecto p INNER JOIN campana c ON p.id_campana = c.id_campana WHERE 1=1");
        List<Object> parametros = new ArrayList<>();

        if (idCampana != null) {
            sql.append(" AND p.id_campana = ?");
            parametros.add(idCampana);
        }
        if (estado != null && !estado.isBlank()) {
            sql.append(" AND p.estado = ?");
            parametros.add(estado);
        }
        sql.append(" ORDER BY p.fecha_registro DESC, p.id_prospecto DESC");

        List<Prospecto> prospectos = new ArrayList<>();
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    prospectos.add(mapearProspecto(rs));
                }
            }
            return prospectos;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los prospectos.", e);
        }
    }

    @Override
    public boolean actualizarEstado(int idProspecto, String nuevoEstado) {
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_ACTUALIZAR_ESTADO)) {
            ps.setString(1, nuevoEstado);
            ps.setInt(2, idProspecto);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el estado del prospecto.", e);
        }
    }

    private Prospecto mapearProspecto(ResultSet rs) throws SQLException {
        Prospecto p = new Prospecto();
        p.setIdProspecto(rs.getInt("id_prospecto"));
        p.setNombres(rs.getString("nombres"));
        p.setCorreo(rs.getString("correo"));
        p.setTelefono(rs.getString("telefono"));
        p.setEstado(rs.getString("estado"));
        Timestamp fecha = rs.getTimestamp("fecha_registro");
        if (fecha != null) {
            p.setFechaRegistro(fecha.toLocalDateTime());
        }
        p.setIdCampana(rs.getInt("id_campana"));
        p.setNombreCampana(rs.getString("nombre_campana"));
        return p;
    }
}
