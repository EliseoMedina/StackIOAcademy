package com.stackio.academy.modelo;

import java.time.LocalDateTime;

/**
 * Entidad que representa una interacción de seguimiento registrada con un prospecto.
 */
public class Interaccion {

    private int idInteraccion;
    private int idProspecto;
    private String tipo;
    private String detalle;
    private LocalDateTime fecha;
    private String nombreProspecto;

    public Interaccion() {
    }

    public Interaccion(int idInteraccion, int idProspecto, String tipo, String detalle, LocalDateTime fecha) {
        this.idInteraccion = idInteraccion;
        this.idProspecto = idProspecto;
        this.tipo = tipo;
        this.detalle = detalle;
        this.fecha = fecha;
    }

    public int getIdInteraccion() {
        return idInteraccion;
    }

    public void setIdInteraccion(int idInteraccion) {
        this.idInteraccion = idInteraccion;
    }

    public int getIdProspecto() {
        return idProspecto;
    }

    public void setIdProspecto(int idProspecto) {
        this.idProspecto = idProspecto;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public String getNombreProspecto() {
        return nombreProspecto;
    }

    public void setNombreProspecto(String nombreProspecto) {
        this.nombreProspecto = nombreProspecto;
    }
}
