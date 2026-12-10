package com.stackio.academy.modelo;

/**
 * Entidad que representa un usuario interno autenticado (ASESOR o ANALISTA).
 */
public class UsuarioInterno {

    private int idUsuario;
    private String usuario;
    private String claveHash;
    private String rol;

    public UsuarioInterno() {
    }

    public UsuarioInterno(int idUsuario, String usuario, String claveHash, String rol) {
        this.idUsuario = idUsuario;
        this.usuario = usuario;
        this.claveHash = claveHash;
        this.rol = rol;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getClaveHash() {
        return claveHash;
    }

    public void setClaveHash(String claveHash) {
        this.claveHash = claveHash;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}
