package com.stackio.academy.servicio;

import com.stackio.academy.dao.UsuarioDAO;
import com.stackio.academy.modelo.UsuarioInterno;
import com.stackio.academy.servicio.impl.AuthServiceImpl;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias de {@link AuthService} para verificación de credenciales con BCrypt.
 */
class AuthServiceTest {

    @Test
    @DisplayName("Debe autenticar un usuario con contraseña válida y ocultar el hash en el resultado")
    void autenticarExitoso() {
        String hash = BCrypt.hashpw("StackIO2026!", BCrypt.gensalt(10));
        UsuarioDAO daoSimulado = usuario -> Optional.of(new UsuarioInterno(1, "asesor1", hash, "ASESOR"));
        AuthService authService = new AuthServiceImpl(daoSimulado);

        Optional<UsuarioInterno> resultado = authService.autenticar("asesor1", "StackIO2026!");

        assertTrue(resultado.isPresent());
        assertEquals("ASESOR", resultado.get().getRol());
        assertNull(resultado.get().getClaveHash());
    }

    @Test
    @DisplayName("Debe validar el hash BCrypt incluido en stackio_db.sql para los usuarios iniciales")
    void autenticarConHashInicialSql() {
        String hashSql = "$2a$10$ZNlwG3Mnw9YpL8VMEGqZEufNgwu5jFvt37ajFBp99HsMGHaMZX4Me";
        UsuarioDAO daoSimulado = usuario -> Optional.of(new UsuarioInterno(1, "asesor1", hashSql, "ASESOR"));
        AuthService authService = new AuthServiceImpl(daoSimulado);

        Optional<UsuarioInterno> resultado = authService.autenticar("asesor1", "StackIO2026!");

        assertTrue(resultado.isPresent());
        assertEquals("ASESOR", resultado.get().getRol());
    }

    @Test
    @DisplayName("Debe rechazar una contraseña incorrecta")
    void autenticarClaveIncorrecta() {
        String hash = BCrypt.hashpw("StackIO2026!", BCrypt.gensalt(10));
        UsuarioDAO daoSimulado = usuario -> Optional.of(new UsuarioInterno(1, "analista1", hash, "ANALISTA"));
        AuthService authService = new AuthServiceImpl(daoSimulado);

        Optional<UsuarioInterno> resultado = authService.autenticar("analista1", "ClaveErronea");

        assertTrue(resultado.isEmpty());
    }
}
