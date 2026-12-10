package com.stackio.academy.servicio;

import com.stackio.academy.modelo.Campana;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de lógica de negocio para la gestión de campañas publicitarias.
 */
public interface CampanaService {

    List<Campana> listarCampanas();

    List<String> listarCanales();

    Optional<Campana> buscarPorId(int idCampana);

    Campana crearCampana(Campana campana);

    void actualizarCampana(Campana campana);
}
