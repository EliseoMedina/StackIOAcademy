package com.stackio.academy.servicio;

import com.stackio.academy.dao.ReporteDAO;
import com.stackio.academy.modelo.ReporteConversion;
import com.stackio.academy.servicio.impl.ReporteServiceImpl;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias de {@link ReporteService} para cálculos de conversión y generación CSV.
 */
class ReporteServiceTest {

    @Test
    @DisplayName("Debe devolver 0 sin dividir cuando prospectos, inscritos o presupuesto son cero")
    void calcularIndicadoresConCeros() {
        ReporteDAO daoSimulado = canal -> {
            ReporteConversion sinProspectos = new ReporteConversion();
            sinProspectos.setIdCampana(1);
            sinProspectos.setCampana("Campaña Nueva");
            sinProspectos.setCanal("Meta Ads");
            sinProspectos.setPresupuesto(new BigDecimal("1000.00"));
            sinProspectos.setProspectos(0);
            sinProspectos.setInscritos(0);

            ReporteConversion sinPresupuesto = new ReporteConversion();
            sinPresupuesto.setIdCampana(2);
            sinPresupuesto.setCampana("Campaña Orgánica");
            sinPresupuesto.setCanal("Orgánico");
            sinPresupuesto.setPresupuesto(BigDecimal.ZERO);
            sinPresupuesto.setProspectos(10);
            sinPresupuesto.setInscritos(2);

            return List.of(sinProspectos, sinPresupuesto);
        };

        ReporteService servicio = new ReporteServiceImpl(daoSimulado);
        List<ReporteConversion> resultado = servicio.obtenerReporteConversion(null);

        assertEquals(2, resultado.size());

        ReporteConversion r1 = resultado.get(0);
        assertEquals(new BigDecimal("0.00"), r1.getTasaConversion());
        assertEquals(new BigDecimal("0.00"), r1.getCostoPorProspecto());
        assertEquals(new BigDecimal("0.00"), r1.getCostoPorInscrito());

        ReporteConversion r2 = resultado.get(1);
        assertEquals(new BigDecimal("20.00"), r2.getTasaConversion());
        assertEquals(new BigDecimal("0.00"), r2.getCostoPorProspecto());
        assertEquals(new BigDecimal("0.00"), r2.getCostoPorInscrito());
    }

    @Test
    @DisplayName("Debe calcular métricas correctamente y exportar CSV válido en UTF-8")
    void calcularIndicadoresYExportarCsv() {
        ReporteDAO daoSimulado = canal -> {
            ReporteConversion fila = new ReporteConversion();
            fila.setIdCampana(1);
            fila.setCampana("Lanzamiento Java Q1");
            fila.setCanal("Meta Ads");
            fila.setPresupuesto(new BigDecimal("1500.00"));
            fila.setProspectos(12);
            fila.setInscritos(4);
            return List.of(fila);
        };

        ReporteService servicio = new ReporteServiceImpl(daoSimulado);
        List<ReporteConversion> filas = servicio.obtenerReporteConversion("Meta Ads");

        ReporteConversion r = filas.get(0);
        assertEquals(new BigDecimal("33.33"), r.getTasaConversion());
        assertEquals(new BigDecimal("125.00"), r.getCostoPorProspecto());
        assertEquals(new BigDecimal("375.00"), r.getCostoPorInscrito());

        String csv = servicio.generarCsv(filas);
        assertTrue(csv.contains("Campaña,Canal,Presupuesto,Prospectos,Inscritos"));
        assertTrue(csv.contains("Lanzamiento Java Q1,Meta Ads,1500.00,12,4,33.33,125.00,375.00"));
    }
}
