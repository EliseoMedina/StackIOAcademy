package com.stackio.academy.modelo;

import java.time.LocalDateTime;

/**
 * Entidad que representa un prospecto interesado en un curso y captado por una campaña.
 */
public class Prospecto {

    private int idProspecto;
    private String nombres;
    private String correo;
    private String telefono;
    private String estado;
    private LocalDateTime fechaRegistro;
    private int idCampana;
    private String nombreCampana;

    public Prospecto() {
    }

    public Prospecto(int idProspecto, String nombres, String correo, String telefono,
                     String estado, LocalDateTime fechaRegistro, int idCampana) {
        this.idProspecto = idProspecto;
        this.nombres = nombres;
        this.correo = correo;
        this.telefono = telefono;
        this.estado = estado;
        this.fechaRegistro = fechaRegistro;
        this.idCampana = idCampana;
    }

    public int getIdProspecto() {
        return idProspecto;
    }

    public void setIdProspecto(int idProspecto) {
        this.idProspecto = idProspecto;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public int getIdCampana() {
        return idCampana;
    }

    public void setIdCampana(int idCampana) {
        this.idCampana = idCampana;
    }

    public String getNombreCampana() {
        return nombreCampana;
    }

    public void setNombreCampana(String nombreCampana) {
        this.nombreCampana = nombreCampana;
    }
}
