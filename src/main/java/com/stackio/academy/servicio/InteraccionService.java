package com.stackio.academy.servicio;

import com.stackio.academy.modelo.Interaccion;
import java.util.List;

/**
 * Contrato de lógica de negocio para el registro de interacciones con prospectos.
 */
public interface InteraccionService {

    Interaccion registrarInteraccion(Interaccion interaccion);

    List<Interaccion> listarPorProspecto(int idProspecto);

    List<Interaccion> listarRecientes(int limite);
}
