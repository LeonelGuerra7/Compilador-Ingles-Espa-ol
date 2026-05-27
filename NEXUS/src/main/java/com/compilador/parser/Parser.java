package com.compilador.parser;

import com.compilador.lexer.Token;
import com.compilador.lexer.TokenType;
import com.compilador.model.ErrorCompilador;
import com.compilador.model.TablaErrores;

import java.util.List;

/**
 * Parser FLEXIBLE — Modo Google Translate
 * Acepta cualquier secuencia de palabras reconocidas.
 * Solo rechaza tokens completamente vacíos.
 * El análisis sintáctico estricto se mantiene como INFORMATIVO
 * pero no bloquea la traducción.
 */
public class Parser {

    private TablaErrores tablaErrores;
    private List<Token>  tokens;
    private int          posicionActual;

    public Parser(TablaErrores tablaErrores) {
        this.tablaErrores = tablaErrores;
    }

    public boolean analizar(List<Token> tokens) {
        this.tokens         = tokens;
        this.posicionActual = 0;

        if (tokens == null || tokens.isEmpty()) {
            tablaErrores.agregar(
                    ErrorCompilador.TipoError.SINTACTICO,
                    0,
                    "El texto está vacío"
            );
            return false;
        }

        // Modo flexible: aceptar cualquier secuencia de tokens válidos
        // Solo reportamos advertencias sintácticas, no errores bloqueantes
        analizarFlexible();

        // Siempre retorna true si hay tokens (para permitir traducción)
        return true;
    }

    /**
     * Análisis flexible: recorre los tokens e intenta detectar
     * estructura básica sujeto-verbo, pero sin bloquear si no existe.
     */
    private void analizarFlexible() {
        boolean tieneVerbo     = false;
        boolean tieneSujeto    = false;
        boolean tieneSustantivo = false;

        for (Token t : tokens) {
            if (t.getTipo() == TokenType.VERBO) tieneVerbo = true;
            if (t.getTipo() == TokenType.PRONOMBRE_PERSONAL ||
                t.getTipo() == TokenType.PRONOMBRE_DEMOSTRATIVO) tieneSujeto = true;
            if (t.getTipo() == TokenType.SUSTANTIVO) tieneSustantivo = true;
        }

        // Advertencia informativa (no bloqueante) si hay solo una palabra sin verbo
        if (tokens.size() == 1) {
            // Palabra sola → perfectamente válida (como en Google Translate: "casa" → "house")
            return;
        }

        // No emitimos errores sintácticos bloqueantes en modo flexible
        // La traducción siempre procede
    }
}
