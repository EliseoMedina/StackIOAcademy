package com.stackio.academy.dao;

import com.stackio.academy.modelo.ReporteConversion;
import java.util.List;

/**
 * Contrato de acceso a datos para la consulta de métricas de conversión por campaña.
 */
public interface ReporteDAO {

    /**
     * Consulta la vista vw_conversion_campana con filtro opcional por canal.
     *
     * @param canal nombre del canal publicitario o null/vacío para incluir todos.
     * @return lista de filas base de conversión por campaña.
     */
    List<ReporteConversion> consultarConversionPorCanal(String canal);
}
