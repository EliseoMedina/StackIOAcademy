package com.stackio.academy.servicio.impl;

import com.stackio.academy.dao.ReporteDAO;
import com.stackio.academy.dao.impl.ReporteDAOImpl;
import com.stackio.academy.modelo.ReporteConversion;
import com.stackio.academy.servicio.ReporteService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Implementación de la lógica de negocio para métricas de conversión y exportación CSV.
 */
public class ReporteServiceImpl implements ReporteService {

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    private final ReporteDAO reporteDAO;

    public ReporteServiceImpl() {
        this(new ReporteDAOImpl());
    }

    public ReporteServiceImpl(ReporteDAO reporteDAO) {
        this.reporteDAO = reporteDAO;
    }

    @Override
    public List<ReporteConversion> obtenerReporteConversion(String canal) {
        String canalLimpio = (canal == null || canal.isBlank()) ? null : canal.trim();
        List<ReporteConversion> filas = reporteDAO.consultarConversionPorCanal(canalLimpio);

        for (ReporteConversion fila : filas) {
            calcularIndicadores(fila);
        }
        return filas;
    }

    @Override
    public String generarCsv(List<ReporteConversion> filas) {
        StringBuilder csv = new StringBuilder();
        csv.append("Campaña,Canal,Presupuesto,Prospectos,Inscritos,Tasa de Conversión (%),Costo por Prospecto,Costo por Inscrito\n");

        if (filas != null) {
            for (ReporteConversion fila : filas) {
                csv.append(escaparCsv(fila.getCampana())).append(',')
                        .append(escaparCsv(fila.getCanal())).append(',')
                        .append(formatearDecimal(fila.getPresupuesto())).append(',')
                        .append(fila.getProspectos()).append(',')
                        .append(fila.getInscritos()).append(',')
                        .append(formatearDecimal(fila.getTasaConversion())).append(',')
                        .append(formatearDecimal(fila.getCostoPorProspecto())).append(',')
                        .append(formatearDecimal(fila.getCostoPorInscrito())).append('\n');
            }
        }
        return csv.toString();
    }

    private void calcularIndicadores(ReporteConversion fila) {
        BigDecimal presupuesto = fila.getPresupuesto() == null ? BigDecimal.ZERO : fila.getPresupuesto();
        int prospectos = fila.getProspectos();
        int inscritos = fila.getInscritos();

        // Regla de negocio: si presupuesto o número de prospectos es cero, no dividir y devolver 0
        if (prospectos <= 0) {
            fila.setTasaConversion(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        } else {
            BigDecimal tasa = BigDecimal.valueOf(inscritos)
                    .multiply(CIEN)
                    .divide(BigDecimal.valueOf(prospectos), 2, RoundingMode.HALF_UP);
            fila.setTasaConversion(tasa);
        }

        if (presupuesto.compareTo(BigDecimal.ZERO) <= 0 || prospectos <= 0) {
            fila.setCostoPorProspecto(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        } else {
            fila.setCostoPorProspecto(
                    presupuesto.divide(BigDecimal.valueOf(prospectos), 2, RoundingMode.HALF_UP));
        }

        if (presupuesto.compareTo(BigDecimal.ZERO) <= 0 || inscritos <= 0) {
            fila.setCostoPorInscrito(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        } else {
            fila.setCostoPorInscrito(
                    presupuesto.divide(BigDecimal.valueOf(inscritos), 2, RoundingMode.HALF_UP));
        }
    }

    private String formatearDecimal(BigDecimal valor) {
        return valor == null ? "0.00" : valor.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private String escaparCsv(String texto) {
        if (texto == null) {
            return "\"\"";
        }
        boolean requiereComillas = texto.contains(",") || texto.contains("\"")
                || texto.contains("\n") || texto.contains("\r");
        if (!requiereComillas) {
            return texto;
        }
        return "\"" + texto.replace("\"", "\"\"") + "\"";
    }
}
