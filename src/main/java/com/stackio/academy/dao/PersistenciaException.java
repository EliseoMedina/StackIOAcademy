package com.stackio.academy.dao;

/**
 * Excepción de acceso a datos que encapsula fallos JDBC sin exponer detalles SQL a capas superiores.
 */
public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
