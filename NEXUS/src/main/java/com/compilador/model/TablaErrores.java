package com.compilador.model;

import java.util.ArrayList;
import java.util.List;

public class TablaErrores {

    // --- ALMACENAMIENTO ---
    private List<ErrorCompilador> errores;

    // --- CONSTRUCTOR ---
    public TablaErrores() {
        this.errores = new ArrayList<>();
    }

    // --- AGREGAR UN ERROR ---
    public void agregar(ErrorCompilador.TipoError tipo, int posicion, String descripcion) {
        errores.add(new ErrorCompilador(tipo, posicion, descripcion));
    }

    // --- OBTENER TODOS LOS ERRORES ---
    public List<ErrorCompilador> getErrores() {
        return errores;
    }

    // --- VERIFICAR SI HAY ERRORES ---
    public boolean tieneErrores() {
        return !errores.isEmpty();
    }

    // --- LIMPIAR ---
    public void limpiar() {
        errores.clear();
    }

    // --- CUÁNTOS ERRORES HAY ---
    public int getTotalErrores() {
        return errores.size();
    }
}