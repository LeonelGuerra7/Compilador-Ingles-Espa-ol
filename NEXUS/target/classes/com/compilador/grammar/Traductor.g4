grammar Traductor;

// ============================================================
// REGLAS SINTÁCTICAS (Parser)
// Lo que define la estructura válida de una oración
// ============================================================

// Regla raíz: un programa es una o más oraciones
programa
    : oracion+ EOF
    ;

// Una oración es sujeto + verbo_frase + puntuación opcional
oracion
    : sujetoFrase verboFrase PUNTUACION?
    ;

// Sujeto: determinante opcional + núcleo + adjetivos opcionales
sujetoFrase
    : determinante? nucleoSujeto adjetivo*
    ;

// El núcleo del sujeto puede ser sustantivo o pronombre
nucleoSujeto
    : SUSTANTIVO
    | PRONOMBRE_PERSONAL
    | PRONOMBRE_DEMOSTRATIVO
    | PRONOMBRE_INTERROGATIVO
    ;

// Determinantes posibles
determinante
    : ARTICULO
    | POSESIVO
    | DEMOSTRATIVO
    | INDEFINIDO
    | NUMERAL
    ;

// Adjetivos posibles
adjetivo
    : ADJETIVO
    | CALIFICATIVO
    ;

// Verbo frase: verbo + complemento opcional
verboFrase
    : VERBO complemento*
    ;

// Complemento: todo lo que puede venir después del verbo
complemento
    : SUSTANTIVO
    | ADJETIVO
    | CALIFICATIVO
    | ADVERBIO_TIEMPO
    | ADVERBIO_LUGAR
    | ADVERBIO_CANTIDAD
    | ADVERBIO_MODO
    | ADVERBIO_AFIRMACION
    | ADVERBIO_NEGACION
    | ADVERBIO_DUDA
    | PREPOSICION nucleoSujeto
    | CONTRACCION nucleoSujeto
    ;

// ============================================================
// REGLAS LÉXICAS (Lexer)
// Lo que define cómo se ve cada token
// ============================================================

// --- CATEGORÍAS GRAMATICALES ---
SUSTANTIVO          : [a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+ ;
ADJETIVO            : [a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+ ;
CALIFICATIVO        : [a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+ ;
VERBO               : [a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+ ;
ARTICULO            : [a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+ ;
POSESIVO            : [a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+ ;
DEMOSTRATIVO        : [a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+ ;
INDEFINIDO          : [a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+ ;
NUMERAL             : [0-9]+ ;
PRONOMBRE_PERSONAL      : [a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+ ;
PRONOMBRE_DEMOSTRATIVO  : [a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+ ;
PRONOMBRE_INTERROGATIVO : [a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+ ;
ADVERBIO_TIEMPO     : [a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+ ;
ADVERBIO_LUGAR      : [a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+ ;
ADVERBIO_CANTIDAD   : [a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+ ;
ADVERBIO_MODO       : [a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+ ;
ADVERBIO_AFIRMACION : [a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+ ;
ADVERBIO_NEGACION   : [a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+ ;
ADVERBIO_DUDA       : [a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+ ;
PREPOSICION         : [a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+ ;
CONTRACCION         : [a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+ ;
INTERJECCION        : [a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+ ;

// --- CONJUNCIONES ---
CONJUNCION_COPULATIVA   : [a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+ ;
CONJUNCION_ADVERSATIVA  : [a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+ ;
CONJUNCION_DISYUNTIVA   : [a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+ ;

// --- SIGNOS ---
PUNTUACION  : [.,;:!?¡¿] ;

// --- IGNORAR ESPACIOS ---
WS : [ \t\r\n]+ -> skip ;

// --- CUALQUIER OTRA COSA ES ERROR ---
ERROR_CHAR : . ;