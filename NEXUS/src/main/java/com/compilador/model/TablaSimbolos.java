package com.compilador.model;

import com.compilador.lexer.Token;
import java.util.ArrayList;
import java.util.List;

public class TablaSimbolos {

    // --- ALMACENAMIENTO ---
    private List<Token> tokens;

    // --- CONSTRUCTOR ---
    public TablaSimbolos() {
        this.tokens = new ArrayList<>();
    }

    // --- AGREGAR UN TOKEN ---
    public void agregar(Token token) {
        tokens.add(token);
    }

    // --- OBTENER TODOS LOS TOKENS ---
    public List<Token> getTokens() {
        return tokens;
    }

    // --- LIMPIAR (para cuando el usuario analiza un nuevo texto) ---
    public void limpiar() {
        tokens.clear();
    }

    // --- CUÁNTOS TOKENS HAY ---
    public int getTotalTokens() {
        return tokens.size();
    }

    // --- BUSCAR UN TOKEN POR VALOR ---
    public Token buscarPorValor(String valor) {
        for (Token t : tokens) {
            if (t.getValor().equalsIgnoreCase(valor)) {
                return t;
            }
        }
        return null;
    }
}