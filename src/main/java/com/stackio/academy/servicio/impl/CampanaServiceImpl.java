package com.stackio.academy.servicio.impl;

import com.stackio.academy.dao.CampanaDAO;
import com.stackio.academy.dao.CursoDAO;
import com.stackio.academy.dao.impl.CampanaDAOImpl;
import com.stackio.academy.dao.impl.CursoDAOImpl;
import com.stackio.academy.modelo.Campana;
import com.stackio.academy.servicio.CampanaService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Implementación de la lógica de negocio para la administración de campañas publicitarias.
 */
public class CampanaServiceImpl implements CampanaService {

    private final CampanaDAO campanaDAO;
    private final CursoDAO cursoDAO;

    public CampanaServiceImpl() {
        this(new CampanaDAOImpl(), new CursoDAOImpl());
    }

    public CampanaServiceImpl(CampanaDAO campanaDAO, CursoDAO cursoDAO) {
        this.campanaDAO = campanaDAO;
        this.cursoDAO = cursoDAO;
    }

    @Override
    public List<Campana> listarCampanas() {
        return campanaDAO.listarTodas();
    }

    @Override
    public List<String> listarCanales() {
        return campanaDAO.listarCanales();
    }

    @Override
    public Optional<Campana> buscarPorId(int idCampana) {
        if (idCampana <= 0) {
            return Optional.empty();
        }
        return campanaDAO.buscarPorId(idCampana);
    }

    @Override
    public Campana crearCampana(Campana campana) {
        validarCampana(campana);
        return campanaDAO.insertar(campana);
    }

    @Override
    public void actualizarCampana(Campana campana) {
        if (campana == null || campana.getIdCampana() <= 0) {
            throw new IllegalArgumentException("Identificador de campaña inválido");
        }
        validarCampana(campana);
        if (!campanaDAO.actualizar(campana)) {
            throw new IllegalArgumentException("No se encontró la campaña para actualizar");
        }
    }

    private void validarCampana(Campana campana) {
        if (campana == null) {
            throw new IllegalArgumentException("Los datos de la campaña son obligatorios");
        }
        String nombre = campana.getNombre() == null ? "" : campana.getNombre().trim();
        if (nombre.isEmpty() || nombre.length() > 80) {
            throw new IllegalArgumentException("El nombre de la campaña es obligatorio (máximo 80 caracteres)");
        }
        String canal = campana.getCanal() == null ? "" : campana.getCanal().trim();
        if (canal.isEmpty() || canal.length() > 30) {
            throw new IllegalArgumentException("El canal publicitario es obligatorio (máximo 30 caracteres)");
        }

        // Regla de negocio: el presupuesto debe ser mayor que cero
        if (campana.getPresupuesto() == null || campana.getPresupuesto().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El presupuesto de la campaña debe ser mayor que cero");
        }

        if (campana.getFechaInicio() == null) {
            throw new IllegalArgumentException("La fecha de inicio es obligatoria");
        }
        if (campana.getFechaFin() != null && campana.getFechaFin().isBefore(campana.getFechaInicio())) {
            throw new IllegalArgumentException("La fecha de fin no puede ser anterior a la fecha de inicio");
        }

        if (campana.getIdCurso() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un curso válido");
        }
        if (cursoDAO != null && cursoDAO.buscarPorId(campana.getIdCurso()).isEmpty()) {
            throw new IllegalArgumentException("El curso seleccionado no existe");
        }

        campana.setNombre(nombre);
        campana.setCanal(canal);
    }
}
