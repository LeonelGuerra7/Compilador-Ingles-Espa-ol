package com.compilador.model;

public class ErrorCompilador {

    // --- TIPOS DE ERROR POSIBLES ---
    public enum TipoError {
        LEXICO,
        SINTACTICO,
        SEMANTICO
    }

    // --- ATRIBUTOS ---
    private TipoError tipoError;
    private int posicion;
    private String descripcion;

    // --- CONSTRUCTOR ---
    public ErrorCompilador(TipoError tipoError, int posicion, String descripcion) {
        this.tipoError   = tipoError;
        this.posicion    = posicion;
        this.descripcion = descripcion;
    }

    // --- GETTERS ---
    public TipoError getTipoError()   { return tipoError; }
    public int       getPosicion()    { return posicion; }
    public String    getDescripcion() { return descripcion; }

    // --- UTILIDAD ---
    @Override
    public String toString() {
        return "[" + tipoError + " | pos:" + posicion + " | " + descripcion + "]";
    }
}