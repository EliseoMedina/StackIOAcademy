package com.stackio.academy.dao;

import com.stackio.academy.modelo.UsuarioInterno;
import java.util.Optional;

/**
 * Contrato de acceso a datos para usuarios internos del sistema.
 */
public interface UsuarioDAO {

    /**
     * Busca un usuario interno por su nombre de usuario.
     */
    Optional<UsuarioInterno> buscarPorUsuario(String usuario);
}
