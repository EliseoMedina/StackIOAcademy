package com.stackio.academy.dao.impl;

import com.stackio.academy.config.ConexionDB;
import com.stackio.academy.dao.PersistenciaException;
import com.stackio.academy.dao.ReporteDAO;
import com.stackio.academy.modelo.ReporteConversion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC de {@link ReporteDAO} sobre la vista vw_conversion_campana.
 */
public class ReporteDAOImpl implements ReporteDAO {

    private static final String SQL_CONSULTA_BASE =
            "SELECT id_campana, campana, canal, presupuesto, prospectos, "
            + "COALESCE(inscritos, 0) AS inscritos "
            + "FROM vw_conversion_campana";

    @Override
    public List<ReporteConversion> consultarConversionPorCanal(String canal) {
        boolean filtrarCanal = canal != null && !canal.isBlank();
        String sql = filtrarCanal
                ? SQL_CONSULTA_BASE + " WHERE canal = ? ORDER BY campana ASC"
                : SQL_CONSULTA_BASE + " ORDER BY campana ASC";

        List<ReporteConversion> resultados = new ArrayList<>();
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (filtrarCanal) {
                ps.setString(1, canal);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ReporteConversion fila = new ReporteConversion();
                    fila.setIdCampana(rs.getInt("id_campana"));
                    fila.setCampana(rs.getString("campana"));
                    fila.setCanal(rs.getString("canal"));
                    fila.setPresupuesto(rs.getBigDecimal("presupuesto"));
                    fila.setProspectos(rs.getInt("prospectos"));
                    fila.setInscritos(rs.getInt("inscritos"));
                    resultados.add(fila);
                }
            }
            return resultados;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar el reporte de conversión.", e);
        }
    }
}
