package com.compilador.lexer;

public enum TokenType {

    // --- SUSTANTIVOS Y ADJETIVOS ---
    SUSTANTIVO,         // perro, casa, libro / dog, house, book
    ADJETIVO,           // rápido, bonito / fast, beautiful
    CALIFICATIVO,       // mejor, peor / better, worse

    // --- DETERMINANTES ---
    ARTICULO,           // el, la, los / the, a, an
    POSESIVO,           // mi, tu, su / my, your, his
    DEMOSTRATIVO,       // este, ese, aquel / this, that
    INDEFINIDO,         // algún, ningún / some, any
    NUMERAL,            // uno, dos, three / one, two, three

    // --- PRONOMBRES ---
    PRONOMBRE_PERSONAL,     // yo, tú, él / I, you, he
    PRONOMBRE_NUMERAL,      // ambos, todos / both, all
    PRONOMBRE_DEMOSTRATIVO, // este, aquello / this, that
    PRONOMBRE_INTERROGATIVO,// ¿quién?, ¿qué? / who?, what?

    // --- VERBOS Y ADVERBIOS ---
    VERBO,              // correr, saltar / run, jump
    ADVERBIO_TIEMPO,    // hoy, ayer / today, yesterday
    ADVERBIO_LUGAR,     // aquí, allá / here, there
    ADVERBIO_CANTIDAD,  // mucho, poco / much, little
    ADVERBIO_MODO,      // rápidamente / quickly
    ADVERBIO_AFIRMACION,// sí, claro / yes, sure
    ADVERBIO_NEGACION,  // no, nunca / no, never
    ADVERBIO_DUDA,      // quizás, tal vez / maybe, perhaps

    // --- PREPOSICIONES Y CONJUNCIONES ---
    PREPOSICION,        // en, de, con / in, of, with
    CONJUNCION_COPULATIVA,      // y, e / and
    CONJUNCION_ADVERSATIVA,     // pero, sino / but
    CONJUNCION_DISYUNTIVA,      // o, u / or
    CONJUNCION_DISTRIBUTIVA,    // ya...ya / either...or
    CONJUNCION_EXPLICATIVA,     // es decir / that is
    CONJUNCION_CONDICIONAL,     // si / if
    CONJUNCION_CAUSAL,          // porque / because
    CONJUNCION_CONSECUTIVA,     // entonces / then
    CONJUNCION_CONCESIVA,       // aunque / although
    CONJUNCION_COMPARATIVA,     // como, tan / as, like
    CONJUNCION_FINAL,           // para que / so that

    // --- OTROS ---
    INTERJECCION,       // ¡ay!, ¡oh! / oh!, wow!
    CONTRACCION,        // del, al / don't, can't
    PUNTUACION,         // . , ; : ! ?
    DESCONOCIDO         // cualquier cosa que no se reconozca → error léxico
}