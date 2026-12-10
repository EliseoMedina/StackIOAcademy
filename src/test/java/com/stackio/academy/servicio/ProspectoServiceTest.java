package com.stackio.academy.servicio;

import com.stackio.academy.dao.CampanaDAO;
import com.stackio.academy.dao.ProspectoDAO;
import com.stackio.academy.modelo.Campana;
import com.stackio.academy.modelo.Prospecto;
import com.stackio.academy.servicio.impl.ProspectoServiceImpl;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias de {@link ProspectoService} usando DAO simulados en memoria.
 */
class ProspectoServiceTest {

    private ProspectoDAOMemoria prospectoDAO;
    private CampanaDAOMemoria campanaDAO;
    private ProspectoService prospectoService;

    @BeforeEach
    void configurar() {
        prospectoDAO = new ProspectoDAOMemoria();
        campanaDAO = new CampanaDAOMemoria();
        campanaDAO.guardar(new Campana(
                1, "Lanzamiento Java Q1", "Meta Ads",
                new BigDecimal("1500.00"), LocalDate.of(2026, 1, 10), null, 1
        ));
        prospectoService = new ProspectoServiceImpl(prospectoDAO, campanaDAO);
    }

    @Test
    @DisplayName("Debe lanzar IllegalArgumentException cuando el correo tiene formato inválido")
    void registrarProspectoCorreoInvalido() {
        Prospecto prospecto = new Prospecto();
        prospecto.setNombres("Ana Gómez");
        prospecto.setCorreo("correo-sin-arroba");
        prospecto.setTelefono("999111222");
        prospecto.setIdCampana(1);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> prospectoService.registrarProspecto(prospecto)
        );
        assertEquals("Correo inválido", ex.getMessage());
        assertEquals(0, prospectoDAO.totalRegistrados());
    }

    @Test
    @DisplayName("Debe lanzar IllegalStateException cuando el correo ya está registrado")
    void registrarProspectoCorreoDuplicado() {
        Prospecto existente = new Prospecto();
        existente.setNombres("Luis Pérez");
        existente.setCorreo("luis.perez@correo.com");
        existente.setIdCampana(1);
        prospectoService.registrarProspecto(existente);

        Prospecto duplicado = new Prospecto();
        duplicado.setNombres("Luis Pérez Copiado");
        duplicado.setCorreo("LUIS.PEREZ@CORREO.COM");
        duplicado.setIdCampana(1);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> prospectoService.registrarProspecto(duplicado)
        );
        assertEquals("El prospecto ya está registrado", ex.getMessage());
        assertEquals(1, prospectoDAO.totalRegistrados());
    }

    @Test
    @DisplayName("Debe registrar prospecto válido con estado inicial NUEVO")
    void registrarProspectoExitoso() {
        Prospecto nuevo = new Prospecto();
        nuevo.setNombres("  María López  ");
        nuevo.setCorreo("  Maria.Lopez@Correo.com ");
        nuevo.setTelefono(" 987654321 ");
        nuevo.setEstado("INSCRITO"); // Debe ser ignorado y forzado a NUEVO
        nuevo.setIdCampana(1);

        Prospecto guardado = prospectoService.registrarProspecto(nuevo);

        assertNotNull(guardado);
        assertTrue(guardado.getIdProspecto() > 0);
        assertEquals("María López", guardado.getNombres());
        assertEquals("maria.lopez@correo.com", guardado.getCorreo());
        assertEquals("987654321", guardado.getTelefono());
        assertEquals("NUEVO", guardado.getEstado());
        assertEquals(1, prospectoDAO.totalRegistrados());
    }

    /**
     * Implementación simulada en memoria de ProspectoDAO para pruebas unitarias.
     */
    private static class ProspectoDAOMemoria implements ProspectoDAO {
        private final Map<Integer, Prospecto> almacenamiento = new HashMap<>();
        private int secuencia = 1;

        @Override
        public Prospecto insertar(Prospecto prospecto) {
            prospecto.setIdProspecto(secuencia++);
            almacenamiento.put(prospecto.getIdProspecto(), prospecto);
            return prospecto;
        }

        @Override
        public Optional<Prospecto> buscarPorCorreo(String correo) {
            return almacenamiento.values().stream()
                    .filter(p -> p.getCorreo().equalsIgnoreCase(correo))
                    .findFirst();
        }

        @Override
        public Optional<Prospecto> buscarPorId(int idProspecto) {
            return Optional.ofNullable(almacenamiento.get(idProspecto));
        }

        @Override
        public List<Prospecto> listarPorFiltros(Integer idCampana, String estado) {
            return new ArrayList<>(almacenamiento.values());
        }

        @Override
        public boolean actualizarEstado(int idProspecto, String nuevoEstado) {
            Prospecto p = almacenamiento.get(idProspecto);
            if (p == null) {
                return false;
            }
            p.setEstado(nuevoEstado);
            return true;
        }

        int totalRegistrados() {
            return almacenamiento.size();
        }
    }

    /**
     * Implementación simulada en memoria de CampanaDAO para pruebas unitarias.
     */
    private static class CampanaDAOMemoria implements CampanaDAO {
        private final Map<Integer, Campana> almacenamiento = new HashMap<>();

        void guardar(Campana campana) {
            almacenamiento.put(campana.getIdCampana(), campana);
        }

        @Override
        public List<Campana> listarTodas() {
            return new ArrayList<>(almacenamiento.values());
        }

        @Override
        public List<String> listarCanales() {
            return List.of("Meta Ads");
        }

        @Override
        public Optional<Campana> buscarPorId(int idCampana) {
            return Optional.ofNullable(almacenamiento.get(idCampana));
        }

        @Override
        public Campana insertar(Campana campana) {
            almacenamiento.put(campana.getIdCampana(), campana);
            return campana;
        }

        @Override
        public boolean actualizar(Campana campana) {
            return almacenamiento.replace(campana.getIdCampana(), campana) != null;
        }
    }
}
