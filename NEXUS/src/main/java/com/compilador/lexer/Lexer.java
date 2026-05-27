package com.compilador.lexer;
import com.compilador.model.ErrorCompilador;
import com.compilador.model.TablaErrores;
import com.compilador.model.TablaSimbolos;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Lexer {

    // --- DEPENDENCIAS ---
    private TablaSimbolos tablaSimbolos;
    private TablaErrores  tablaErrores;
    private Map<String, TokenType> diccionario;
    private String idioma;

    // Sugerencias generadas durante el análisis
    private List<String> sugerencias = new ArrayList<>();

    // --- CONSTRUCTOR ---
    public Lexer(Map<String, TokenType> diccionario, String idioma,
                 TablaSimbolos tablaSimbolos, TablaErrores tablaErrores) {
        this.diccionario   = diccionario;
        this.idioma        = idioma;
        this.tablaSimbolos = tablaSimbolos;
        this.tablaErrores  = tablaErrores;
    }

    // --- MÉTODO PRINCIPAL ---
    public List<Token> analizar(String texto) {

        // Limpiamos las tablas por si hay un análisis previo
        tablaSimbolos.limpiar();
        tablaErrores.limpiar();
        sugerencias.clear();

        List<Token> tokens = new ArrayList<>();

        // Separamos el texto en palabras y signos de puntuación
        String[] partes = tokenizarTexto(texto);

        int posicion = 0;

        for (String parte : partes) {

            // Ignoramos espacios vacíos
            if (parte.isBlank()) {
                posicion++;
                continue;
            }

            // ¿Es un signo de puntuación?
            if (esPuntuacion(parte)) {
                Token token = new Token(TokenType.PUNTUACION, parte, posicion, idioma);
                tokens.add(token);
                tablaSimbolos.agregar(token);

            // ¿Es un número?
            } else if (esNumero(parte)) {
                Token token = new Token(TokenType.NUMERAL, parte, posicion, idioma);
                tokens.add(token);
                tablaSimbolos.agregar(token);

            // ¿Está en el diccionario (exacto)?
            } else if (diccionario.containsKey(parte.toLowerCase())) {
                TokenType tipo  = diccionario.get(parte.toLowerCase());
                Token token     = new Token(tipo, parte, posicion, idioma);
                tokens.add(token);
                tablaSimbolos.agregar(token);

            } else {
                // Intentar corrección ortográfica / sugerencia
                String mejorSugerencia = buscarSugerencia(parte.toLowerCase());

                if (mejorSugerencia != null && distanciaEdicion(parte.toLowerCase(), mejorSugerencia) <= 2) {
                    // Palabra similar encontrada → sugerir y usar la sugerencia
                    sugerencias.add("¿Quisiste decir \"" + mejorSugerencia + "\" en lugar de \"" + parte + "\"?");
                    TokenType tipo = diccionario.get(mejorSugerencia);
                    Token token = new Token(tipo, parte, posicion, idioma);
                    token.setSugerencia(mejorSugerencia);
                    tokens.add(token);
                    tablaSimbolos.agregar(token);
                } else {
                    // Nombre propio o palabra desconocida → tratarla como SUSTANTIVO
                    // (igual que Google Translate: traduce aunque no la conozca)
                    Token token = new Token(TokenType.SUSTANTIVO, parte, posicion, idioma);
                    token.setEsNombrePropio(true);
                    tokens.add(token);
                    tablaSimbolos.agregar(token);
                }
            }

            posicion++;
        }

        return tokens;
    }

    public List<String> getSugerencias() {
        return sugerencias;
    }

    // --- BUSCAR PALABRA MÁS CERCANA EN EL DICCIONARIO ---
    private String buscarSugerencia(String palabra) {
        String mejor = null;
        int mejorDist = Integer.MAX_VALUE;

        for (String clave : diccionario.keySet()) {
            // Solo comparar palabras de longitud similar (±3 caracteres)
            if (Math.abs(clave.length() - palabra.length()) > 3) continue;
            int dist = distanciaEdicion(palabra, clave);
            if (dist < mejorDist) {
                mejorDist = dist;
                mejor = clave;
            }
        }

        return (mejorDist <= 2) ? mejor : null;
    }

    // --- DISTANCIA DE EDICIÓN (Levenshtein) ---
    private int distanciaEdicion(String a, String b) {
        int[] dp = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) dp[j] = j;

        for (int i = 1; i <= a.length(); i++) {
            int prev = dp[0];
            dp[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int temp = dp[j];
                if (a.charAt(i - 1) == b.charAt(j - 1)) {
                    dp[j] = prev;
                } else {
                    dp[j] = 1 + Math.min(prev, Math.min(dp[j], dp[j - 1]));
                }
                prev = temp;
            }
        }
        return dp[b.length()];
    }

    // --- PARTE EL TEXTO EN PALABRAS Y SIGNOS ---
    private String[] tokenizarTexto(String texto) {
        // Agrega espacios alrededor de signos de puntuación para separarlos
        texto = texto.replaceAll("([.,;:!?¡¿])", " $1 ");
        // Divide por espacios
        return texto.trim().split("\\s+");
    }

    // --- VERIFICA SI ES SIGNO DE PUNTUACIÓN ---
    private boolean esPuntuacion(String parte) {
        return parte.matches("[.,;:!?¡¿]");
    }

    // --- VERIFICA SI ES NÚMERO ---
    private boolean esNumero(String parte) {
        return parte.matches("\\d+(\\.\\d+)?");
    }
}
