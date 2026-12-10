package com.stackio.academy.servicio.impl;

import com.stackio.academy.dao.UsuarioDAO;
import com.stackio.academy.dao.impl.UsuarioDAOImpl;
import com.stackio.academy.modelo.UsuarioInterno;
import com.stackio.academy.servicio.AuthService;
import java.util.Optional;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Implementación del servicio de autenticación usando verificación BCrypt.
 */
public class AuthServiceImpl implements AuthService {

    private final UsuarioDAO usuarioDAO;

    public AuthServiceImpl() {
        this(new UsuarioDAOImpl());
    }

    public AuthServiceImpl(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    @Override
    public Optional<UsuarioInterno> autenticar(String usuario, String clavePlana) {
        if (usuario == null || usuario.isBlank() || clavePlana == null || clavePlana.isEmpty()) {
            return Optional.empty();
        }
        Optional<UsuarioInterno> encontrado = usuarioDAO.buscarPorUsuario(usuario.trim());
        if (encontrado.isEmpty()) {
            return Optional.empty();
        }
        UsuarioInterno cuenta = encontrado.get();
        if (cuenta.getClaveHash() == null || !BCrypt.checkpw(clavePlana, cuenta.getClaveHash())) {
            return Optional.empty();
        }
        // Limpiar el hash antes de devolver la entidad hacia controladores/sesión
        UsuarioInterno usuarioSeguro = new UsuarioInterno(
                cuenta.getIdUsuario(), cuenta.getUsuario(), null, cuenta.getRol());
        return Optional.of(usuarioSeguro);
    }
}
