package com.stackio.academy.dao.impl;

import com.stackio.academy.config.ConexionDB;
import com.stackio.academy.dao.CampanaDAO;
import com.stackio.academy.dao.PersistenciaException;
import com.stackio.academy.modelo.Campana;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC de {@link CampanaDAO}.
 */
public class CampanaDAOImpl implements CampanaDAO {

    private static final String SQL_LISTAR =
            "SELECT c.id_campana, c.nombre, c.canal, c.presupuesto, c.fecha_inicio, c.fecha_fin, "
            + "c.id_curso, cu.nombre AS nombre_curso "
            + "FROM campana c INNER JOIN curso cu ON c.id_curso = cu.id_curso "
            + "ORDER BY c.fecha_inicio DESC, c.id_campana DESC";

    private static final String SQL_LISTAR_CANALES =
            "SELECT DISTINCT canal FROM campana ORDER BY canal ASC";

    private static final String SQL_BUSCAR_ID =
            "SELECT c.id_campana, c.nombre, c.canal, c.presupuesto, c.fecha_inicio, c.fecha_fin, "
            + "c.id_curso, cu.nombre AS nombre_curso "
            + "FROM campana c INNER JOIN curso cu ON c.id_curso = cu.id_curso "
            + "WHERE c.id_campana = ?";

    private static final String SQL_INSERTAR =
            "INSERT INTO campana (nombre, canal, presupuesto, fecha_inicio, fecha_fin, id_curso) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE campana SET nombre = ?, canal = ?, presupuesto = ?, fecha_inicio = ?, "
            + "fecha_fin = ?, id_curso = ? WHERE id_campana = ?";

    @Override
    public List<Campana> listarTodas() {
        List<Campana> campanas = new ArrayList<>();
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                campanas.add(mapearCampana(rs));
            }
            return campanas;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar las campañas.", e);
        }
    }

    @Override
    public List<String> listarCanales() {
        List<String> canales = new ArrayList<>();
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_LISTAR_CANALES);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                canales.add(rs.getString("canal"));
            }
            return canales;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los canales de campaña.", e);
        }
    }

    @Override
    public Optional<Campana> buscarPorId(int idCampana) {
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_BUSCAR_ID)) {
            ps.setInt(1, idCampana);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearCampana(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar la campaña con ID " + idCampana, e);
        }
    }

    @Override
    public Campana insertar(Campana campana) {
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            asignarParametros(ps, campana);
            ps.executeUpdate();
            try (ResultSet llaves = ps.getGeneratedKeys()) {
                if (llaves.next()) {
                    campana.setIdCampana(llaves.getInt(1));
                }
            }
            return campana;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar la campaña.", e);
        }
    }

    @Override
    public boolean actualizar(Campana campana) {
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_ACTUALIZAR)) {
            asignarParametros(ps, campana);
            ps.setInt(7, campana.getIdCampana());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la campaña.", e);
        }
    }

    private void asignarParametros(PreparedStatement ps, Campana campana) throws SQLException {
        ps.setString(1, campana.getNombre());
        ps.setString(2, campana.getCanal());
        ps.setBigDecimal(3, campana.getPresupuesto());
        ps.setDate(4, Date.valueOf(campana.getFechaInicio()));
        if (campana.getFechaFin() != null) {
            ps.setDate(5, Date.valueOf(campana.getFechaFin()));
        } else {
            ps.setNull(5, Types.DATE);
        }
        ps.setInt(6, campana.getIdCurso());
    }

    private Campana mapearCampana(ResultSet rs) throws SQLException {
        Campana campana = new Campana();
        campana.setIdCampana(rs.getInt("id_campana"));
        campana.setNombre(rs.getString("nombre"));
        campana.setCanal(rs.getString("canal"));
        campana.setPresupuesto(rs.getBigDecimal("presupuesto"));
        Date inicio = rs.getDate("fecha_inicio");
        if (inicio != null) {
            campana.setFechaInicio(inicio.toLocalDate());
        }
        Date fin = rs.getDate("fecha_fin");
        if (fin != null) {
            campana.setFechaFin(fin.toLocalDate());
        }
        campana.setIdCurso(rs.getInt("id_curso"));
        campana.setNombreCurso(rs.getString("nombre_curso"));
        return campana;
    }
}
