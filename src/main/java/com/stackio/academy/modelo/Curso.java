package com.stackio.academy.modelo;

import java.math.BigDecimal;

/**
 * Entidad que representa un curso ofrecido por Stack IO Academy.
 */
public class Curso {

    private int idCurso;
    private String nombre;
    private BigDecimal precio;

    public Curso() {
    }

    public Curso(int idCurso, String nombre, BigDecimal precio) {
        this.idCurso = idCurso;
        this.nombre = nombre;
        this.precio = precio;
    }

    public int getIdCurso() {
        return idCurso;
    }

    public void setIdCurso(int idCurso) {
        this.idCurso = idCurso;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }
}
