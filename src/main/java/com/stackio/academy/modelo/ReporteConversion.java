package com.stackio.academy.modelo;

import java.math.BigDecimal;

/**
 * Modelo de datos para el reporte de conversión e indicadores de costo por campaña.
 */
public class ReporteConversion {

    private int idCampana;
    private String campana;
    private String canal;
    private BigDecimal presupuesto;
    private int prospectos;
    private int inscritos;
    private BigDecimal tasaConversion;
    private BigDecimal costoPorProspecto;
    private BigDecimal costoPorInscrito;

    public ReporteConversion() {
    }

    public int getIdCampana() {
        return idCampana;
    }

    public void setIdCampana(int idCampana) {
        this.idCampana = idCampana;
    }

    public String getCampana() {
        return campana;
    }

    public void setCampana(String campana) {
        this.campana = campana;
    }

    public String getCanal() {
        return canal;
    }

    public void setCanal(String canal) {
        this.canal = canal;
    }

    public BigDecimal getPresupuesto() {
        return presupuesto;
    }

    public void setPresupuesto(BigDecimal presupuesto) {
        this.presupuesto = presupuesto;
    }

    public int getProspectos() {
        return prospectos;
    }

    public void setProspectos(int prospectos) {
        this.prospectos = prospectos;
    }

    public int getInscritos() {
        return inscritos;
    }

    public void setInscritos(int inscritos) {
        this.inscritos = inscritos;
    }

    public BigDecimal getTasaConversion() {
        return tasaConversion;
    }

    public void setTasaConversion(BigDecimal tasaConversion) {
        this.tasaConversion = tasaConversion;
    }

    public BigDecimal getCostoPorProspecto() {
        return costoPorProspecto;
    }

    public void setCostoPorProspecto(BigDecimal costoPorProspecto) {
        this.costoPorProspecto = costoPorProspecto;
    }

    public BigDecimal getCostoPorInscrito() {
        return costoPorInscrito;
    }

    public void setCostoPorInscrito(BigDecimal costoPorInscrito) {
        this.costoPorInscrito = costoPorInscrito;
    }
}
