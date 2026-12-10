package com.stackio.academy.dao;

import com.stackio.academy.modelo.Prospecto;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos para la gestión de prospectos.
 */
public interface ProspectoDAO {

    /**
     * Registra un nuevo prospecto en la base de datos.
     */
    Prospecto insertar(Prospecto prospecto);

    /**
     * Busca un prospecto por su correo electrónico (comparación insensible a mayúsculas).
     */
    Optional<Prospecto> buscarPorCorreo(String correo);

    /**
     * Busca un prospecto por su identificador.
     */
    Optional<Prospecto> buscarPorId(int idProspecto);

    /**
     * Lista prospectos filtrando opcionalmente por campaña y estado.
     */
    List<Prospecto> listarPorFiltros(Integer idCampana, String estado);

    /**
     * Actualiza el estado de un prospecto existente.
     */
    boolean actualizarEstado(int idProspecto, String nuevoEstado);
}
