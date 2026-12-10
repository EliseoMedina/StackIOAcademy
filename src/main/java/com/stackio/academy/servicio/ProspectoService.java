package com.stackio.academy.servicio;

import com.stackio.academy.modelo.Prospecto;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de lógica de negocio para la gestión de prospectos.
 */
public interface ProspectoService {

    /**
     * Registra un nuevo prospecto aplicando las validaciones de negocio.
     *
     * @param prospecto datos del prospecto a registrar.
     * @return el prospecto persistido con estado inicial NUEVO.
     */
    Prospecto registrarProspecto(Prospecto prospecto);

    /**
     * Lista prospectos aplicando filtros opcionales por campaña y estado.
     */
    List<Prospecto> listarProspectos(Integer idCampana, String estado);

    /**
     * Busca un prospecto por su identificador.
     */
    Optional<Prospecto> buscarPorId(int idProspecto);

    /**
     * Actualiza el estado de un prospecto validando los estados permitidos.
     */
    void cambiarEstado(int idProspecto, String nuevoEstado);
}
