package com.stackio.academy.servicio.impl;

import com.stackio.academy.dao.InteraccionDAO;
import com.stackio.academy.dao.ProspectoDAO;
import com.stackio.academy.dao.impl.InteraccionDAOImpl;
import com.stackio.academy.dao.impl.ProspectoDAOImpl;
import com.stackio.academy.modelo.Interaccion;
import com.stackio.academy.servicio.InteraccionService;
import java.util.List;
import java.util.Set;

/**
 * Implementación de la lógica de negocio para el registro de interacciones con prospectos.
 */
public class InteraccionServiceImpl implements InteraccionService {

    private static final Set<String> TIPOS_VALIDOS = Set.of("LLAMADA", "CORREO", "MENSAJE");

    private final InteraccionDAO interaccionDAO;
    private final ProspectoDAO prospectoDAO;

    public InteraccionServiceImpl() {
        this(new InteraccionDAOImpl(), new ProspectoDAOImpl());
    }

    public InteraccionServiceImpl(InteraccionDAO interaccionDAO, ProspectoDAO prospectoDAO) {
        this.interaccionDAO = interaccionDAO;
        this.prospectoDAO = prospectoDAO;
    }

    @Override
    public Interaccion registrarInteraccion(Interaccion interaccion) {
        if (interaccion == null) {
            throw new IllegalArgumentException("Los datos de la interacción son obligatorios");
        }
        if (interaccion.getIdProspecto() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un prospecto válido");
        }
        if (prospectoDAO != null && prospectoDAO.buscarPorId(interaccion.getIdProspecto()).isEmpty()) {
            throw new IllegalArgumentException("El prospecto seleccionado no existe");
        }

        String tipo = interaccion.getTipo() == null ? "" : interaccion.getTipo().trim().toUpperCase();
        if (!TIPOS_VALIDOS.contains(tipo)) {
            throw new IllegalArgumentException("Tipo de interacción inválido. Use LLAMADA, CORREO o MENSAJE");
        }

        String detalle = interaccion.getDetalle() == null ? "" : interaccion.getDetalle().trim();
        if (detalle.isEmpty() || detalle.length() > 200) {
            throw new IllegalArgumentException("El detalle de la interacción es obligatorio (máximo 200 caracteres)");
        }

        interaccion.setTipo(tipo);
        interaccion.setDetalle(detalle);
        return interaccionDAO.insertar(interaccion);
    }

    @Override
    public List<Interaccion> listarPorProspecto(int idProspecto) {
        if (idProspecto <= 0) {
            throw new IllegalArgumentException("Identificador de prospecto inválido");
        }
        return interaccionDAO.listarPorProspecto(idProspecto);
    }

    @Override
    public List<Interaccion> listarRecientes(int limite) {
        int limiteSeguro = limite <= 0 ? 20 : Math.min(limite, 100);
        return interaccionDAO.listarRecientes(limiteSeguro);
    }
}
