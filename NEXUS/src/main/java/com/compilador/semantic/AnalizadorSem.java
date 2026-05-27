package com.compilador.semantic;

import com.compilador.lexer.Token;
import com.compilador.lexer.TokenType;
import com.compilador.model.ErrorCompilador;
import com.compilador.model.TablaErrores;

import java.util.List;

/**
 * Analizador Semántico FLEXIBLE
 * Solo emite advertencias informativas, nunca bloquea la traducción.
 */
public class AnalizadorSem {

    private TablaErrores tablaErrores;

    public AnalizadorSem(TablaErrores tablaErrores) {
        this.tablaErrores = tablaErrores;
    }

    public boolean analizar(List<Token> tokens) {
        if (tokens == null || tokens.isEmpty()) return true;

        // Las verificaciones semánticas son INFORMATIVAS, no bloqueantes
        // Igual que Google Translate que traduce aunque la gramática no sea perfecta
        verificarArticuloFinal(tokens);

        // Siempre retorna true para no bloquear la traducción
        return true;
    }

    // Solo advertimos si termina en artículo (es claramente incompleto)
    private void verificarArticuloFinal(List<Token> tokens) {
        Token ultimo = null;
        for (int i = tokens.size() - 1; i >= 0; i--) {
            if (tokens.get(i).getTipo() != TokenType.PUNTUACION) {
                ultimo = tokens.get(i);
                break;
            }
        }

        if (ultimo != null && ultimo.getTipo() == TokenType.ARTICULO) {
            tablaErrores.agregar(
                    ErrorCompilador.TipoError.SEMANTICO,
                    ultimo.getPosicion(),
                    "⚠ Advertencia: La oración termina con artículo '" +
                            ultimo.getValor() + "' (posiblemente incompleta)"
            );
        }
    }
}
