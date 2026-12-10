package com.stackio.academy.servicio;

import com.stackio.academy.modelo.UsuarioInterno;
import java.util.Optional;

/**
 * Contrato de lógica de negocio para la autenticación de usuarios internos.
 */
public interface AuthService {

    /**
     * Valida usuario y contraseña frente al hash BCrypt almacenado.
     */
    Optional<UsuarioInterno> autenticar(String usuario, String clavePlana);
}
