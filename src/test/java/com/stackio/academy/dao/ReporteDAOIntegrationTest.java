package com.stackio.academy.dao;

import com.stackio.academy.config.ConexionDB;
import com.stackio.academy.dao.impl.ReporteDAOImpl;
import com.stackio.academy.modelo.ReporteConversion;
import java.util.List;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prueba de integración de {@link ReporteDAOImpl} contra MySQL 8 usando variables de entorno.
 * Requiere DB_URL, DB_USER y DB_PASS configuradas con el esquema stackio_db cargado.
 */
class ReporteDAOIntegrationTest {

    @Test
    @DisplayName("Debe consultar vw_conversion_campana en MySQL 8 y permitir filtro por canal")
    void consultarConversionEnMysql() {
        Assumptions.assumeTrue(
                ConexionDB.estaConfigurada(),
                "Omitida: configure DB_URL, DB_USER y DB_PASS para ejecutar la prueba de integración MySQL."
        );

        ReporteDAO reporteDAO = new ReporteDAOImpl();
        List<ReporteConversion> todas = reporteDAO.consultarConversionPorCanal(null);

        assertNotNull(todas);
        assertFalse(todas.isEmpty(), "La vista vw_conversion_campana debe devolver las campañas de ejemplo.");

        String canalExistente = todas.get(0).getCanal();
        List<ReporteConversion> filtradas = reporteDAO.consultarConversionPorCanal(canalExistente);

        assertFalse(filtradas.isEmpty());
        assertTrue(filtradas.stream().allMatch(r -> canalExistente.equals(r.getCanal())));
    }
}
