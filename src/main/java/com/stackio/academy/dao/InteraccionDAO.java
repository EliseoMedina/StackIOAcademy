package com.stackio.academy.dao;

import com.stackio.academy.modelo.Interaccion;
import java.util.List;

/**
 * Contrato de acceso a datos para el historial de interacciones con prospectos.
 */
public interface InteraccionDAO {

    /**
     * Registra una nueva interacción asociada a un prospecto.
     */
    Interaccion insertar(Interaccion interaccion);

    /**
     * Lista todas las interacciones de un prospecto ordenadas de la más reciente a la más antigua.
     */
    List<Interaccion> listarPorProspecto(int idProspecto);

    /**
     * Lista las interacciones más recientes del sistema.
     */
    List<Interaccion> listarRecientes(int limite);
}
