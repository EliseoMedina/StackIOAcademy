package com.stackio.academy.servicio;

import com.stackio.academy.modelo.ReporteConversion;
import java.util.List;

/**
 * Contrato de lógica de negocio para el cálculo y exportación de reportes de conversión.
 */
public interface ReporteService {

    /**
     * Obtiene los indicadores de conversión por campaña filtrados opcionalmente por canal.
     */
    List<ReporteConversion> obtenerReporteConversion(String canal);

    /**
     * Genera el contenido CSV en UTF-8 de las filas del reporte de conversión.
     */
    String generarCsv(List<ReporteConversion> filas);
}
