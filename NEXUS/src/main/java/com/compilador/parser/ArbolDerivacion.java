package com.compilador.parser;

import com.compilador.lexer.Token;
import com.compilador.lexer.TokenType;

import java.util.ArrayList;
import java.util.List;

public class ArbolDerivacion {

    // --- NODO INTERNO ---
    // Cada nodo representa una parte de la oración
    public static class Nodo {
        private String       etiqueta;   // nombre del nodo: "ORACION", "SUJETO", etc.
        private String       valor;      // valor real si es hoja: "cat", "runs"
        private List<Nodo>   hijos;
        private boolean      esHoja;     // true si es una palabra real (token)

        // Constructor para nodos internos (ORACION, SUJETO, VERBO_FRASE)
        public Nodo(String etiqueta) {
            this.etiqueta = etiqueta;
            this.valor    = null;
            this.hijos    = new ArrayList<>();
            this.esHoja   = false;
        }

        // Constructor para hojas (palabras reales)
        public Nodo(String etiqueta, String valor) {
            this.etiqueta = etiqueta;
            this.valor    = valor;
            this.hijos    = new ArrayList<>();
            this.esHoja   = true;
        }

        public void agregarHijo(Nodo hijo) {
            hijos.add(hijo);
        }

        // --- GETTERS ---
        public String     getEtiqueta() { return etiqueta; }
        public String     getValor()    { return valor; }
        public List<Nodo> getHijos()    { return hijos; }
        public boolean    esHoja()      { return esHoja; }
    }

    // --- ATRIBUTO RAÍZ ---
    private Nodo raiz;

    // --- CONSTRUCTOR ---
    public ArbolDerivacion() {
        this.raiz = new Nodo("ORACION");
    }

    // --- CONSTRUYE EL ÁRBOL DESDE LA LISTA DE TOKENS ---
    public void construir(List<Token> tokens) {

        raiz = new Nodo("ORACION");

        Nodo nodoSujeto     = new Nodo("SUJETO_FRASE");
        Nodo nodoVerboFrase = new Nodo("VERBO_FRASE");

        boolean sujetoCompleto = false;

        for (Token token : tokens) {

            // Saltamos puntuación en el árbol
            if (token.getTipo() == TokenType.PUNTUACION) {
                Nodo nodoPunt = new Nodo("PUNTUACION", token.getValor());
                raiz.agregarHijo(nodoPunt);
                continue;
            }

            if (!sujetoCompleto) {
                // Todo antes del verbo va al sujeto
                if (token.getTipo() == TokenType.VERBO) {
                    // El verbo marca el inicio del verbo_frase
                    sujetoCompleto = true;
                    Nodo nodoVerbo = new Nodo("VERBO", token.getValor());
                    nodoVerboFrase.agregarHijo(nodoVerbo);
                } else {
                    // Determinantes, sustantivos y adjetivos van al sujeto
                    Nodo nodoHoja = new Nodo(token.getTipo().name(),
                            token.getValor());
                    nodoSujeto.agregarHijo(nodoHoja);
                }
            } else {
                // Todo después del verbo va al complemento
                Nodo nodoComp = new Nodo(token.getTipo().name(),
                        token.getValor());
                nodoVerboFrase.agregarHijo(nodoComp);
            }
        }

        // Agregamos sujeto y verbo_frase a la raíz
        if (!nodoSujeto.getHijos().isEmpty()) {
            raiz.agregarHijo(nodoSujeto);
        }
        if (!nodoVerboFrase.getHijos().isEmpty()) {
            raiz.agregarHijo(nodoVerboFrase);
        }
    }

    // --- DEVUELVE EL ÁRBOL COMO TEXTO (para consola o informe) ---
    public String imprimirArbol() {
        StringBuilder sb = new StringBuilder();
        imprimirNodo(raiz, "", true, sb);
        return sb.toString();
    }

    private void imprimirNodo(Nodo nodo, String prefijo,
                              boolean esUltimo, StringBuilder sb) {
        String conector  = esUltimo ? "└── " : "├── ";
        String etiqueta  = nodo.esHoja()
                ? nodo.getEtiqueta() + ": \"" + nodo.getValor() + "\""
                : nodo.getEtiqueta();

        sb.append(prefijo).append(conector).append(etiqueta).append("\n");

        String nuevoPrefijo = prefijo + (esUltimo ? "    " : "│   ");
        List<Nodo> hijos    = nodo.getHijos();

        for (int i = 0; i < hijos.size(); i++) {
            imprimirNodo(hijos.get(i), nuevoPrefijo,
                    i == hijos.size() - 1, sb);
        }
    }

    // --- GETTER DE LA RAÍZ (para que Bene dibuje el árbol en pantalla) ---
    public Nodo getRaiz() {
        return raiz;
    }
}