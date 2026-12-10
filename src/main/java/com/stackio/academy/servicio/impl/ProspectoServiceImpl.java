package com.stackio.academy.servicio.impl;

import com.stackio.academy.dao.CampanaDAO;
import com.stackio.academy.dao.ProspectoDAO;
import com.stackio.academy.dao.impl.CampanaDAOImpl;
import com.stackio.academy.dao.impl.ProspectoDAOImpl;
import com.stackio.academy.modelo.Prospecto;
import com.stackio.academy.servicio.ProspectoService;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Implementación de la lógica de negocio para la captación y seguimiento de prospectos.
 */
public class ProspectoServiceImpl implements ProspectoService {

    public static final String ESTADO_NUEVO = "NUEVO";
    public static final String ESTADO_CONTACTADO = "CONTACTADO";
    public static final String ESTADO_INSCRITO = "INSCRITO";

    private static final Set<String> ESTADOS_VALIDOS =
            Set.of(ESTADO_NUEVO, ESTADO_CONTACTADO, ESTADO_INSCRITO);

    private static final Pattern PATRON_CORREO =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final ProspectoDAO prospectoDAO;
    private final CampanaDAO campanaDAO;

    /**
     * Constructor por defecto para uso en la aplicación web.
     */
    public ProspectoServiceImpl() {
        this(new ProspectoDAOImpl(), new CampanaDAOImpl());
    }

    /**
     * Constructor con inyección de ProspectoDAO para pruebas unitarias aisladas.
     */
    public ProspectoServiceImpl(ProspectoDAO prospectoDAO) {
        this(prospectoDAO, null);
    }

    /**
     * Constructor con inyección completa de dependencias DAO.
     */
    public ProspectoServiceImpl(ProspectoDAO prospectoDAO, CampanaDAO campanaDAO) {
        this.prospectoDAO = prospectoDAO;
        this.campanaDAO = campanaDAO;
    }

    @Override
    public Prospecto registrarProspecto(Prospecto prospecto) {
        if (prospecto == null) {
            throw new IllegalArgumentException("Los datos del prospecto son obligatorios");
        }
        String nombres = limpiarTexto(prospecto.getNombres());
        if (nombres.isEmpty()) {
            throw new IllegalArgumentException("El nombre del prospecto es obligatorio");
        }
        if (nombres.length() > 80) {
            throw new IllegalArgumentException("El nombre no puede superar los 80 caracteres");
        }

        String correo = limpiarTexto(prospecto.getCorreo()).toLowerCase();
        if (!PATRON_CORREO.matcher(correo).matches() || correo.length() > 100) {
            throw new IllegalArgumentException("Correo inválido");
        }

        String telefono = limpiarTexto(prospecto.getTelefono());
        if (telefono.length() > 15) {
            throw new IllegalArgumentException("El teléfono no puede superar los 15 caracteres");
        }

        if (prospecto.getIdCampana() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar una campaña válida");
        }
        if (campanaDAO != null && campanaDAO.buscarPorId(prospecto.getIdCampana()).isEmpty()) {
            throw new IllegalArgumentException("La campaña seleccionada no existe");
        }

        // Regla de negocio: no permitir correos electrónicos duplicados
        if (prospectoDAO.buscarPorCorreo(correo).isPresent()) {
            throw new IllegalStateException("El prospecto ya está registrado");
        }

        // Regla de negocio: todo prospecto nuevo inicia con estado NUEVO
        prospecto.setNombres(nombres);
        prospecto.setCorreo(correo);
        prospecto.setTelefono(telefono.isEmpty() ? null : telefono);
        prospecto.setEstado(ESTADO_NUEVO);

        return prospectoDAO.insertar(prospecto);
    }

    @Override
    public List<Prospecto> listarProspectos(Integer idCampana, String estado) {
        String estadoNormalizado = null;
        if (estado != null && !estado.isBlank()) {
            estadoNormalizado = estado.trim().toUpperCase();
            if (!ESTADOS_VALIDOS.contains(estadoNormalizado)) {
                throw new IllegalArgumentException("Estado de filtro inválido");
            }
        }
        return prospectoDAO.listarPorFiltros(idCampana, estadoNormalizado);
    }

    @Override
    public Optional<Prospecto> buscarPorId(int idProspecto) {
        if (idProspecto <= 0) {
            return Optional.empty();
        }
        return prospectoDAO.buscarPorId(idProspecto);
    }

    @Override
    public void cambiarEstado(int idProspecto, String nuevoEstado) {
        if (idProspecto <= 0) {
            throw new IllegalArgumentException("Identificador de prospecto inválido");
        }
        String estadoNormalizado = limpiarTexto(nuevoEstado).toUpperCase();
        if (!ESTADOS_VALIDOS.contains(estadoNormalizado)) {
            throw new IllegalArgumentException("Estado inválido. Valores válidos: NUEVO, CONTACTADO o INSCRITO");
        }
        if (prospectoDAO.buscarPorId(idProspecto).isEmpty()) {
            throw new IllegalArgumentException("El prospecto indicado no existe");
        }
        prospectoDAO.actualizarEstado(idProspecto, estadoNormalizado);
    }

    private String limpiarTexto(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
