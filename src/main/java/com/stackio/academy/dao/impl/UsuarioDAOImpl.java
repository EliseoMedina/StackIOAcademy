package com.stackio.academy.dao.impl;

import com.stackio.academy.config.ConexionDB;
import com.stackio.academy.dao.PersistenciaException;
import com.stackio.academy.dao.UsuarioDAO;
import com.stackio.academy.modelo.UsuarioInterno;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Implementación JDBC de {@link UsuarioDAO}.
 */
public class UsuarioDAOImpl implements UsuarioDAO {

    private static final String SQL_BUSCAR_USUARIO =
            "SELECT id_usuario, usuario, clave_hash, rol FROM usuario_interno WHERE usuario = ?";

    @Override
    public Optional<UsuarioInterno> buscarPorUsuario(String usuario) {
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_BUSCAR_USUARIO)) {
            ps.setString(1, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    UsuarioInterno u = new UsuarioInterno();
                    u.setIdUsuario(rs.getInt("id_usuario"));
                    u.setUsuario(rs.getString("usuario"));
                    u.setClaveHash(rs.getString("clave_hash"));
                    u.setRol(rs.getString("rol"));
                    return Optional.of(u);
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar el usuario interno.", e);
        }
    }
}
