package com.compilador.lexer;

public class Token {

    private TokenType tipo;
    private String    valor;
    private int       posicion;
    private String    idioma;
    private String    sugerencia;      // Si hay corrección ortográfica sugerida
    private boolean   esNombrePropio;  // Si fue detectado como nombre propio

    public Token(TokenType tipo, String valor, int posicion, String idioma) {
        this.tipo     = tipo;
        this.valor    = valor;
        this.posicion = posicion;
        this.idioma   = idioma;
        this.sugerencia = null;
        this.esNombrePropio = false;
    }

    // --- GETTERS ---
    public TokenType getTipo()     { return tipo; }
    public String    getValor()    { return valor; }
    public int       getPosicion() { return posicion; }
    public String    getIdioma()   { return idioma; }
    public String    getSugerencia()   { return sugerencia; }
    public boolean   isEsNombrePropio() { return esNombrePropio; }

    // --- SETTERS ---
    public void setSugerencia(String sugerencia)     { this.sugerencia = sugerencia; }
    public void setEsNombrePropio(boolean esNombrePropio) { this.esNombrePropio = esNombrePropio; }

    @Override
    public String toString() {
        return "[" + tipo + " | " + valor + " | pos=" + posicion + "]";
    }
}
