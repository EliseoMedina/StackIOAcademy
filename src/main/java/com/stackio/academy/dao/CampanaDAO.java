package com.stackio.academy.dao;

import com.stackio.academy.modelo.Campana;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos para la gestión de campañas publicitarias.
 */
public interface CampanaDAO {

    /**
     * Lista todas las campañas junto con el nombre del curso asociado.
     */
    List<Campana> listarTodas();

    /**
     * Lista los distintos canales publicitarios registrados.
     */
    List<String> listarCanales();

    /**
     * Busca una campaña por su identificador.
     */
    Optional<Campana> buscarPorId(int idCampana);

    /**
     * Inserta una nueva campaña en la base de datos.
     */
    Campana insertar(Campana campana);

    /**
     * Actualiza los datos de una campaña existente.
     */
    boolean actualizar(Campana campana);
}
