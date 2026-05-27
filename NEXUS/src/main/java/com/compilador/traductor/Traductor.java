package com.compilador.traductor;

import com.compilador.lexer.Token;
import com.compilador.lexer.TokenType;

import java.util.*;

/**
 * NEXUS — Fase de Síntesis / Traducción
 * Traduce token por token usando un diccionario bidireccional EN↔ES.
 * Solo se ejecuta si los tres análisis previos (léxico, sintáctico,
 * semántico) pasaron sin errores.
 */
public class Traductor {

    // -------------------------------------------------------
    // DICCIONARIO BIDIRECCIONAL
    // Clave: palabra en minúsculas del idioma origen
    // Valor: traducción al idioma destino
    // -------------------------------------------------------

    /** Inglés → Español */
    private static final Map<String, String> EN_A_ES = new LinkedHashMap<>();

    /** Español → Inglés */
    private static final Map<String, String> ES_A_EN = new LinkedHashMap<>();

    static {

        // ── ARTÍCULOS ──────────────────────────────────────────
        agregar("the",  "el/la/los/las");
        agregar("a",    "un/una");
        agregar("an",   "un/una");
        agregar("el",   "the");
        agregar("la",   "the");
        agregar("los",  "the");
        agregar("las",  "the");
        agregar("un",   "a");
        agregar("una",  "a");
        agregar("unos", "some");
        agregar("unas", "some");

        // ── POSESIVOS ──────────────────────────────────────────
        agregar("my",    "mi");
        agregar("your",  "tu/su");
        agregar("his",   "su");
        agregar("her",   "su");
        agregar("its",   "su");
        agregar("our",   "nuestro/nuestra");
        agregar("their", "su/sus");
        agregar("mi",    "my");
        agregar("tu",    "your");
        agregar("su",    "his/her/its");
        agregar("nuestro", "our");
        agregar("nuestra", "our");
        agregar("sus",   "their");

        // ── DEMOSTRATIVOS ──────────────────────────────────────
        agregar("this",  "este/esta");
        agregar("that",  "ese/esa/aquel");
        agregar("these", "estos/estas");
        agregar("those", "esos/esas/aquellos");
        agregar("este",  "this");
        agregar("esta",  "this");
        agregar("estos", "these");
        agregar("estas", "these");
        agregar("ese",   "that");
        agregar("esa",   "that");
        agregar("esos",  "those");
        agregar("esas",  "those");
        agregar("aquel", "that");
        agregar("aquella", "that");
        agregar("aquellos", "those");

        // ── INDEFINIDOS ─────────────────────────────────────────
        agregar("some",  "algún/alguna/algunos");
        agregar("any",   "algún/ningún");
        agregar("every", "cada/todo");
        agregar("each",  "cada");
        agregar("algún", "some");
        agregar("alguna","some");
        agregar("ningún","none/any");
        agregar("todo",  "everything/all");
        agregar("todos", "all/everyone");
        agregar("cada",  "each/every");

        // ── PRONOMBRES PERSONALES ───────────────────────────────
        agregar("i",    "yo");
        agregar("you",  "tú/usted");
        agregar("he",   "él");
        agregar("she",  "ella");
        agregar("it",   "ello/lo");
        agregar("we",   "nosotros");
        agregar("they", "ellos/ellas");
        agregar("yo",   "I");
        agregar("tú",   "you");
        agregar("él",   "he");
        agregar("ella", "she");
        agregar("nosotros", "we");
        agregar("nosotras",  "we");
        agregar("ellos", "they");
        agregar("ellas", "they");
        agregar("usted", "you");
        agregar("ustedes","you");

        // ── PRONOMBRES DEMOSTRATIVOS ────────────────────────────
        agregar("esto",  "this");
        agregar("eso",   "that");
        agregar("aquello","that");

        // ── PRONOMBRES INTERROGATIVOS ───────────────────────────
        agregar("who",   "quién");
        agregar("what",  "qué");
        agregar("where", "dónde");
        agregar("when",  "cuándo");
        agregar("why",   "por qué");
        agregar("how",   "cómo");
        agregar("which", "cuál");
        agregar("quién", "who");
        agregar("qué",   "what");
        agregar("dónde", "where");
        agregar("cuándo","when");
        agregar("cómo",  "how");
        agregar("cuál",  "which");

        // ── SUSTANTIVOS ─────────────────────────────────────────
        agregar("cat",     "gato");
        agregar("cats",    "gatos");
        agregar("dog",     "perro");
        agregar("dogs",    "perros");
        agregar("house",   "casa");
        agregar("houses",  "casas");
        agregar("book",    "libro");
        agregar("books",   "libros");
        agregar("car",     "carro/auto");
        agregar("cars",    "carros/autos");
        agregar("school",  "escuela");
        agregar("university","universidad");
        agregar("teacher", "maestro/profesor");
        agregar("student", "estudiante");
        agregar("students","estudiantes");
        agregar("friend",  "amigo/amiga");
        agregar("friends", "amigos/amigas");
        agregar("family",  "familia");
        agregar("mother",  "madre");
        agregar("father",  "padre");
        agregar("brother", "hermano");
        agregar("sister",  "hermana");
        agregar("child",   "niño/niña");
        agregar("children","niños/niñas");
        agregar("man",     "hombre");
        agregar("men",     "hombres");
        agregar("woman",   "mujer");
        agregar("women",   "mujeres");
        agregar("boy",     "niño/chico");
        agregar("girl",    "niña/chica");
        agregar("city",    "ciudad");
        agregar("cities",  "ciudades");
        agregar("country", "país");
        agregar("world",   "mundo");
        agregar("time",    "tiempo");
        agregar("day",     "día");
        agregar("night",   "noche");
        agregar("morning", "mañana");
        agregar("afternoon","tarde");
        agregar("year",    "año");
        agregar("month",   "mes");
        agregar("week",    "semana");
        agregar("water",   "agua");
        agregar("food",    "comida");
        agregar("money",   "dinero");
        agregar("work",    "trabajo");
        agregar("life",    "vida");
        agregar("hand",    "mano");
        agregar("eye",     "ojo");
        agregar("head",    "cabeza");
        agregar("heart",   "corazón");
        agregar("door",    "puerta");
        agregar("window",  "ventana");
        agregar("table",   "mesa");
        agregar("chair",   "silla");
        agregar("computer","computadora");
        agregar("phone",   "teléfono");
        agregar("road",    "camino/carretera");
        agregar("flower",  "flor");
        agregar("tree",    "árbol");
        agregar("sun",     "sol");
        agregar("moon",    "luna");
        agregar("sky",     "cielo");
        agregar("rain",    "lluvia");
        agregar("wind",    "viento");
        // Español → Inglés sustantivos
        agregar("gato",    "cat");
        agregar("gatos",   "cats");
        agregar("perro",   "dog");
        agregar("perros",  "dogs");
        agregar("casa",    "house");
        agregar("casas",   "houses");
        agregar("libro",   "book");
        agregar("libros",  "books");
        agregar("carro",   "car");
        agregar("auto",    "car");
        agregar("escuela", "school");
        agregar("universidad","university");
        agregar("maestro", "teacher");
        agregar("profesor","teacher");
        agregar("estudiante","student");
        agregar("amigo",   "friend");
        agregar("amiga",   "friend");
        agregar("familia", "family");
        agregar("madre",   "mother");
        agregar("padre",   "father");
        agregar("hermano", "brother");
        agregar("hermana", "sister");
        agregar("niño",    "boy/child");
        agregar("niña",    "girl/child");
        agregar("hombre",  "man");
        agregar("mujer",   "woman");
        agregar("ciudad",  "city");
        agregar("país",    "country");
        agregar("mundo",   "world");
        agregar("tiempo",  "time/weather");
        agregar("día",     "day");
        agregar("noche",   "night");
        agregar("mañana",  "morning/tomorrow");
        agregar("tarde",   "afternoon");
        agregar("año",     "year");
        agregar("mes",     "month");
        agregar("semana",  "week");
        agregar("agua",    "water");
        agregar("comida",  "food");
        agregar("dinero",  "money");
        agregar("trabajo", "work/job");
        agregar("vida",    "life");
        agregar("mano",    "hand");
        agregar("ojo",     "eye");
        agregar("cabeza",  "head");
        agregar("corazón", "heart");
        agregar("puerta",  "door");
        agregar("ventana", "window");
        agregar("mesa",    "table");
        agregar("silla",   "chair");
        agregar("computadora","computer");
        agregar("teléfono","phone");
        agregar("camino",  "road/path");
        agregar("flor",    "flower");
        agregar("árbol",   "tree");
        agregar("sol",     "sun");
        agregar("luna",    "moon");
        agregar("cielo",   "sky");
        agregar("lluvia",  "rain");
        agregar("viento",  "wind");

        // ── VERBOS ──────────────────────────────────────────────
        agregar("run",     "correr");
        agregar("runs",    "corre");
        agregar("ran",     "corrió");
        agregar("jump",    "saltar");
        agregar("jumps",   "salta");
        agregar("eat",     "comer");
        agregar("eats",    "come");
        agregar("ate",     "comió");
        agregar("sleep",   "dormir");
        agregar("sleeps",  "duerme");
        agregar("walk",    "caminar");
        agregar("walks",   "camina");
        agregar("talk",    "hablar");
        agregar("talks",   "habla");
        agregar("play",    "jugar");
        agregar("plays",   "juega");
        agregar("work",    "trabajar");
        agregar("works",   "trabaja");
        agregar("read",    "leer");
        agregar("reads",   "lee");
        agregar("write",   "escribir");
        agregar("writes",  "escribe");
        agregar("think",   "pensar");
        agregar("thinks",  "piensa");
        agregar("know",    "saber/conocer");
        agregar("knows",   "sabe");
        agregar("go",      "ir");
        agregar("goes",    "va");
        agregar("went",    "fue");
        agregar("come",    "venir");
        agregar("comes",   "viene");
        agregar("came",    "vino");
        agregar("see",     "ver");
        agregar("sees",    "ve");
        agregar("saw",     "vio");
        agregar("look",    "mirar/buscar");
        agregar("looks",   "mira");
        agregar("want",    "querer");
        agregar("wants",   "quiere");
        agregar("need",    "necesitar");
        agregar("needs",   "necesita");
        agregar("have",    "tener");
        agregar("has",     "tiene");
        agregar("had",     "tuvo/tenía");
        agregar("be",      "ser/estar");
        agregar("is",      "es/está");
        agregar("are",     "son/están");
        agregar("was",     "era/estaba");
        agregar("were",    "eran/estaban");
        agregar("make",    "hacer");
        agregar("makes",   "hace");
        agregar("made",    "hizo");
        agregar("take",    "tomar");
        agregar("takes",   "toma");
        agregar("give",    "dar");
        agregar("gives",   "da");
        agregar("find",    "encontrar");
        agregar("finds",   "encuentra");
        agregar("love",    "amar/querer");
        agregar("loves",   "ama");
        agregar("live",    "vivir");
        agregar("lives",   "vive");
        agregar("study",   "estudiar");
        agregar("studies", "estudia");
        agregar("learn",   "aprender");
        agregar("learns",  "aprende");
        agregar("teach",   "enseñar");
        agregar("teaches", "enseña");
        agregar("help",    "ayudar");
        agregar("helps",   "ayuda");
        agregar("ask",     "preguntar/pedir");
        agregar("asks",    "pregunta");
        agregar("say",     "decir");
        agregar("says",    "dice");
        agregar("said",    "dijo");
        agregar("feel",    "sentir");
        agregar("feels",   "siente");
        agregar("hear",    "escuchar/oír");
        agregar("hears",   "escucha");
        agregar("bring",   "traer");
        agregar("brings",  "trae");
        agregar("buy",     "comprar");
        agregar("buys",    "compra");
        agregar("sell",    "vender");
        agregar("sells",   "vende");
        agregar("open",    "abrir");
        agregar("opens",   "abre");
        agregar("close",   "cerrar");
        agregar("closes",  "cierra");
        agregar("start",   "empezar/comenzar");
        agregar("starts",  "empieza");
        agregar("finish",  "terminar");
        agregar("finishes","termina");
        agregar("wait",    "esperar");
        agregar("waits",   "espera");
        agregar("leave",   "salir/dejar");
        agregar("leaves",  "sale");
        agregar("arrive",  "llegar");
        agregar("arrives", "llega");
        // Español → Inglés verbos
        agregar("correr",   "run");
        agregar("corre",    "runs");
        agregar("corrió",   "ran");
        agregar("saltar",   "jump");
        agregar("salta",    "jumps");
        agregar("comer",    "eat");
        agregar("come",     "eats");
        agregar("comió",    "ate");
        agregar("dormir",   "sleep");
        agregar("duerme",   "sleeps");
        agregar("caminar",  "walk");
        agregar("camina",   "walks");
        agregar("hablar",   "talk/speak");
        agregar("habla",    "talks");
        agregar("jugar",    "play");
        agregar("juega",    "plays");
        agregar("trabajar", "work");
        agregar("trabaja",  "works");
        agregar("leer",     "read");
        agregar("lee",      "reads");
        agregar("escribir", "write");
        agregar("escribe",  "writes");
        agregar("pensar",   "think");
        agregar("piensa",   "thinks");
        agregar("saber",    "know");
        agregar("sabe",     "knows");
        agregar("ir",       "go");
        agregar("va",       "goes");
        agregar("fue",      "went");
        agregar("venir",    "come");
        agregar("viene",    "comes");
        agregar("vino",     "came");
        agregar("ver",      "see");
        agregar("ve",       "sees");
        agregar("vio",      "saw");
        agregar("mirar",    "look/watch");
        agregar("mira",     "looks");
        agregar("querer",   "want/love");
        agregar("quiere",   "wants");
        agregar("necesitar","need");
        agregar("necesita", "needs");
        agregar("tener",    "have");
        agregar("tiene",    "has");
        agregar("ser",      "be");
        agregar("estar",    "be");
        agregar("es",       "is");
        agregar("son",      "are");
        agregar("hacer",    "make/do");
        agregar("hace",     "makes/does");
        agregar("hizo",     "made/did");
        agregar("tomar",    "take");
        agregar("toma",     "takes");
        agregar("dar",      "give");
        agregar("da",       "gives");
        agregar("encontrar","find");
        agregar("encuentra","finds");
        agregar("amar",     "love");
        agregar("ama",      "loves");
        agregar("vivir",    "live");
        agregar("vive",     "lives");
        agregar("estudiar", "study");
        agregar("estudia",  "studies");
        agregar("aprender", "learn");
        agregar("aprende",  "learns");
        agregar("enseñar",  "teach");
        agregar("enseña",   "teaches");
        agregar("ayudar",   "help");
        agregar("ayuda",    "helps");
        agregar("preguntar","ask");
        agregar("pregunta", "asks");
        agregar("decir",    "say");
        agregar("dice",     "says");
        agregar("dijo",     "said");
        agregar("sentir",   "feel");
        agregar("siente",   "feels");
        agregar("escuchar", "hear/listen");
        agregar("escucha",  "hears");
        agregar("traer",    "bring");
        agregar("trae",     "brings");
        agregar("comprar",  "buy");
        agregar("compra",   "buys");
        agregar("vender",   "sell");
        agregar("vende",    "sells");
        agregar("abrir",    "open");
        agregar("abre",     "opens");
        agregar("cerrar",   "close");
        agregar("cierra",   "closes");
        agregar("empezar",  "start");
        agregar("comenzar", "start");
        agregar("empieza",  "starts");
        agregar("terminar", "finish");
        agregar("termina",  "finishes");
        agregar("esperar",  "wait/hope");
        agregar("espera",   "waits");
        agregar("salir",    "leave/go out");
        agregar("sale",     "leaves");
        agregar("llegar",   "arrive");
        agregar("llega",    "arrives");
        // Formas de primera persona singular (yo)
        agregar("necesito", "need");
        agregar("quiero",   "want");
        agregar("tengo",    "have");
        agregar("soy",      "am/I am");
        agregar("estoy",    "am/I am");
        agregar("voy",      "go/I go");
        agregar("hablo",    "speak/talk");
        agregar("como",     "eat");
        agregar("leo",      "read");
        agregar("escribo",  "write");
        agregar("pienso",   "think");
        agregar("sé",       "know");
        agregar("veo",      "see");
        agregar("doy",      "give");
        agregar("hago",     "make/do");
        agregar("puedo",    "can");
        agregar("debo",     "must/should");
        agregar("vivo",     "live");
        agregar("amo",      "love");
        agregar("ayudo",    "help");
        agregar("aprendo",  "learn");
        agregar("enseño",   "teach");
        agregar("compro",   "buy");
        agregar("vendo",    "sell");
        agregar("abro",     "open");
        agregar("cierro",   "close");
        agregar("espero",   "wait/hope");
        agregar("llego",    "arrive");
        agregar("salgo",    "leave/go out");
        agregar("traigo",   "bring");
        agregar("siento",   "feel");
        agregar("escucho",  "listen/hear");
        agregar("miro",     "look/watch");
        agregar("busco",    "look for/search");
        agregar("encuentro","find");
        agregar("tomo",     "take");
        agregar("digo",     "say");
        agregar("pregunto", "ask");
        agregar("empiezo",  "start");
        agregar("termino",  "finish");
        agregar("corro",    "run");
        agregar("salto",    "jump");
        agregar("duermo",   "sleep");
        agregar("camino",   "walk");
        agregar("juego",    "play");
        agregar("trabajo",  "work");
        agregar("estudio",  "study");
        agregar("entiendo", "understand");
        agregar("recuerdo", "remember");
        agregar("olvido",   "forget");
        agregar("prefiero", "prefer");
        agregar("intento",  "try");
        agregar("consigo",  "get/achieve");
        agregar("uso",      "use");
        agregar("creo",     "believe/create");
        agregar("espero",   "hope/wait");
        agregar("conozco",  "know/meet");
        agregar("recibo",   "receive");
        agregar("envío",    "send");
        agregar("llamo",    "call");
        agregar("visito",   "visit");

        // ── ADJETIVOS ───────────────────────────────────────────
        agregar("big",       "grande");
        agregar("small",     "pequeño/pequeña");
        agregar("fast",      "rápido/rápida");
        agregar("slow",      "lento/lenta");
        agregar("good",      "bueno/buena");
        agregar("bad",       "malo/mala");
        agregar("beautiful", "hermoso/hermosa/bello");
        agregar("ugly",      "feo/fea");
        agregar("old",       "viejo/vieja/antiguo");
        agregar("young",     "joven");
        agregar("new",       "nuevo/nueva");
        agregar("hot",       "caliente");
        agregar("cold",      "frío/fría");
        agregar("happy",     "feliz/contento");
        agregar("sad",       "triste");
        agregar("angry",     "enojado/enojada");
        agregar("tired",     "cansado/cansada");
        agregar("strong",    "fuerte");
        agregar("weak",      "débil");
        agregar("tall",      "alto/alta");
        agregar("short",     "bajo/baja/corto");
        agregar("long",      "largo/larga");
        agregar("easy",      "fácil");
        agregar("hard",      "difícil/duro");
        agregar("important", "importante");
        agregar("interesting","interesante");
        agregar("funny",     "gracioso/divertido");
        agregar("clean",     "limpio/limpia");
        agregar("dirty",     "sucio/sucia");
        agregar("open",      "abierto/abierta");
        agregar("closed",    "cerrado/cerrada");
        agregar("rich",      "rico/rica");
        agregar("poor",      "pobre");
        agregar("smart",     "inteligente/listo");
        agregar("kind",      "amable/gentil");
        // Español → Inglés adjetivos
        agregar("grande",    "big/large");
        agregar("pequeño",   "small");
        agregar("pequeña",   "small");
        agregar("rápido",    "fast");
        agregar("rápida",    "fast");
        agregar("lento",     "slow");
        agregar("lenta",     "slow");
        agregar("bueno",     "good");
        agregar("buena",     "good");
        agregar("malo",      "bad");
        agregar("mala",      "bad");
        agregar("hermoso",   "beautiful");
        agregar("hermosa",   "beautiful");
        agregar("bello",     "beautiful");
        agregar("bella",     "beautiful");
        agregar("feo",       "ugly");
        agregar("fea",       "ugly");
        agregar("viejo",     "old");
        agregar("vieja",     "old");
        agregar("joven",     "young");
        agregar("nuevo",     "new");
        agregar("nueva",     "new");
        agregar("caliente",  "hot");
        agregar("frío",      "cold");
        agregar("fría",      "cold");
        agregar("feliz",     "happy");
        agregar("contento",  "happy");
        agregar("triste",    "sad");
        agregar("enojado",   "angry");
        agregar("cansado",   "tired");
        agregar("fuerte",    "strong");
        agregar("débil",     "weak");
        agregar("alto",      "tall");
        agregar("alta",      "tall");
        agregar("bajo",      "short/low");
        agregar("largo",     "long");
        agregar("larga",     "long");
        agregar("fácil",     "easy");
        agregar("difícil",   "hard/difficult");
        agregar("importante","important");
        agregar("interesante","interesting");
        agregar("gracioso",  "funny");
        agregar("divertido", "fun/funny");
        agregar("limpio",    "clean");
        agregar("limpia",    "clean");
        agregar("sucio",     "dirty");
        agregar("sucia",     "dirty");
        agregar("rico",      "rich/delicious");
        agregar("rica",      "rich/delicious");
        agregar("pobre",     "poor");
        agregar("inteligente","smart/intelligent");
        agregar("amable",    "kind");

        // ── ADVERBIOS ───────────────────────────────────────────
        // Tiempo
        agregar("today",     "hoy");
        agregar("yesterday", "ayer");
        agregar("tomorrow",  "mañana");
        agregar("now",       "ahora");
        agregar("soon",      "pronto");
        agregar("already",   "ya");
        agregar("still",     "todavía/aún");
        agregar("always",    "siempre");
        agregar("never",     "nunca");
        agregar("often",     "frecuentemente");
        agregar("sometimes", "a veces");
        agregar("usually",   "normalmente");
        agregar("lately",    "últimamente");
        agregar("hoy",       "today");
        agregar("ayer",      "yesterday");
        agregar("ahora",     "now");
        agregar("pronto",    "soon");
        agregar("ya",        "already");
        agregar("todavía",   "still");
        agregar("siempre",   "always");
        agregar("nunca",     "never");
        agregar("antes",     "before");
        agregar("después",   "after/later");
        agregar("luego",     "then/later");
        // Lugar
        agregar("here",      "aquí");
        agregar("there",     "allí/allá");
        agregar("everywhere","en todas partes");
        agregar("nowhere",   "en ningún lugar");
        agregar("inside",    "adentro");
        agregar("outside",   "afuera");
        agregar("above",     "arriba");
        agregar("below",     "abajo");
        agregar("near",      "cerca");
        agregar("far",       "lejos");
        agregar("aquí",      "here");
        agregar("allí",      "there");
        agregar("allá",      "there");
        agregar("adentro",   "inside");
        agregar("afuera",    "outside");
        agregar("arriba",    "up/above");
        agregar("abajo",     "down/below");
        agregar("cerca",     "near/close");
        agregar("lejos",     "far");
        // Cantidad
        agregar("much",      "mucho");
        agregar("many",      "muchos");
        agregar("little",    "poco");
        agregar("few",       "pocos");
        agregar("more",      "más");
        agregar("less",      "menos");
        agregar("very",      "muy");
        agregar("too",       "demasiado");
        agregar("enough",    "suficiente");
        agregar("mucho",     "much/a lot");
        agregar("muchos",    "many");
        agregar("poco",      "little");
        agregar("pocos",     "few");
        agregar("más",       "more");
        agregar("menos",     "less/fewer");
        agregar("muy",       "very");
        agregar("demasiado", "too much/too");
        agregar("suficiente","enough");
        // Modo
        agregar("quickly",       "rápidamente");
        agregar("slowly",        "lentamente");
        agregar("well",          "bien");
        agregar("badly",         "mal");
        agregar("carefully",     "cuidadosamente");
        agregar("easily",        "fácilmente");
        agregar("together",      "juntos");
        agregar("rápidamente",   "quickly");
        agregar("lentamente",    "slowly");
        agregar("bien",          "well");
        agregar("mal",           "badly");
        agregar("cuidadosamente","carefully");
        agregar("fácilmente",    "easily");
        agregar("juntos",        "together");
        // Afirmación
        agregar("yes",   "sí");
        agregar("sure",  "claro");
        agregar("okay",  "bien/de acuerdo");
        agregar("sí",    "yes");
        agregar("claro", "of course/sure");
        // Negación
        agregar("no",     "no");
        agregar("not",    "no");
        agregar("neither","tampoco");
        agregar("tampoco","neither/not either");
        // Duda
        agregar("maybe",   "tal vez/quizás");
        agregar("perhaps", "quizás/tal vez");
        agregar("probably","probablemente");
        agregar("possibly","posiblemente");
        agregar("quizás",  "maybe/perhaps");
        agregar("tal vez", "maybe/perhaps");
        agregar("probablemente","probably");

        // ── PREPOSICIONES ────────────────────────────────────────
        agregar("in",     "en");
        agregar("on",     "en/sobre");
        agregar("at",     "en/a");
        agregar("to",     "a/para");
        agregar("from",   "de/desde");
        agregar("with",   "con");
        agregar("without","sin");
        agregar("of",     "de");
        agregar("for",    "para/por");
        agregar("by",     "por");
        agregar("about",  "sobre/acerca de");
        agregar("after",  "después de");
        agregar("before", "antes de");
        agregar("between","entre");
        agregar("through","a través de");
        agregar("during", "durante");
        agregar("under",  "bajo/debajo de");
        agregar("over",   "sobre/encima de");
        agregar("against","contra");
        agregar("within", "dentro de");
        agregar("around", "alrededor de");
        agregar("behind", "detrás de");
        agregar("beside", "al lado de");
        agregar("beyond", "más allá de");
        agregar("en",     "in/on/at");
        agregar("de",     "of/from");
        agregar("a",      "to/at");
        agregar("con",    "with");
        agregar("sin",    "without");
        agregar("para",   "for/to");
        agregar("por",    "for/by/through");
        agregar("sobre",  "about/on/over");
        agregar("entre",  "between/among");
        agregar("durante","during");
        agregar("bajo",   "under/below");
        agregar("contra", "against");
        agregar("hasta",  "until/up to");
        agregar("desde",  "from/since");
        agregar("hacia",  "toward");
        agregar("según",  "according to");
        agregar("ante",   "before/in front of");

        // ── CONJUNCIONES ─────────────────────────────────────────
        // Copulativas
        agregar("and",    "y");
        agregar("y",      "and");
        agregar("e",      "and");
        // Adversativas
        agregar("but",    "pero");
        agregar("however","sin embargo");
        agregar("yet",    "sin embargo/todavía");
        agregar("pero",   "but");
        agregar("sino",   "but rather");
        agregar("sin embargo","however");
        // Disyuntivas
        agregar("or",     "o");
        agregar("o",      "or");
        agregar("u",      "or");
        agregar("either", "o...o/cualquiera");
        agregar("neither","ni...ni/tampoco");
        // Condicionales
        agregar("if",     "si");
        agregar("unless", "a menos que");
        // Causales
        agregar("because","porque");
        agregar("since",  "ya que/desde");
        agregar("as",     "como/ya que");
        agregar("porque", "because");
        agregar("pues",   "since/well");
        // Consecutivas
        agregar("then",   "entonces");
        agregar("therefore","por lo tanto");
        agregar("so",     "entonces/así que");
        agregar("entonces","then/so");
        agregar("por lo tanto","therefore");
        // Concesivas
        agregar("although","aunque");
        agregar("though",  "aunque");
        agregar("even though","aunque");
        agregar("aunque",  "although/though");
        // Comparativas
        agregar("than",   "que");
        agregar("like",   "como");
        agregar("como",   "like/as");
        agregar("que",    "that/than/which");
        // Finales
        agregar("so that","para que");
        agregar("in order to","para");
        agregar("para que","so that");

        // ── INTERJECCIONES ───────────────────────────────────────
        agregar("oh",    "¡oh!");
        agregar("wow",   "¡guau!/¡vaya!");
        agregar("hey",   "¡oye!/¡hey!");
        agregar("ouch",  "¡ay!");
        agregar("hurray","¡hurra!");
        agregar("¡oh!",  "oh!");
        agregar("¡ay!",  "ouch!/oh!");
        agregar("¡hurra!","hurray!");
        agregar("¡hola!", "hello!");
        agregar("hello", "¡hola!");
        agregar("hi",    "¡hola!");

        // ── VOCABULARIO EXTRA — PALABRAS COMUNES ────────────────
        // Sustantivos EN → ES extra
        agregar("baby",     "bebé");
        agregar("adult",    "adulto/adulta");
        agregar("neighbor", "vecino/vecina");
        agregar("husband",  "esposo/marido");
        agregar("wife",     "esposa");
        agregar("son",      "hijo");
        agregar("daughter", "hija");
        agregar("room",     "habitación/cuarto");
        agregar("kitchen",  "cocina");
        agregar("bathroom", "baño");
        agregar("bedroom",  "dormitorio/cuarto");
        agregar("garden",   "jardín");
        agregar("floor",    "piso/suelo");
        agregar("wall",     "pared/muro");
        agregar("roof",     "techo");
        agregar("bed",      "cama");
        agregar("sofa",     "sofá");
        agregar("lamp",     "lámpara");
        agregar("mirror",   "espejo");
        agregar("clock",    "reloj");
        agregar("key",      "llave");
        agregar("bag",      "bolso/bolsa");
        agregar("wallet",   "billetera/cartera");
        agregar("box",      "caja");
        agregar("cup",      "taza");
        agregar("plate",    "plato");
        agregar("glass",    "vaso");
        agregar("fork",     "tenedor");
        agregar("spoon",    "cuchara");
        agregar("knife",    "cuchillo");
        agregar("bottle",   "botella");
        agregar("bread",    "pan");
        agregar("rice",     "arroz");
        agregar("meat",     "carne");
        agregar("chicken",  "pollo");
        agregar("egg",      "huevo");
        agregar("milk",     "leche");
        agregar("juice",    "jugo");
        agregar("coffee",   "café");
        agregar("sugar",    "azúcar");
        agregar("salt",     "sal");
        agregar("butter",   "mantequilla");
        agregar("cheese",   "queso");
        agregar("fruit",    "fruta");
        agregar("apple",    "manzana");
        agregar("banana",   "plátano/banana");
        agregar("orange",   "naranja");
        agregar("lemon",    "limón");
        agregar("grapes",   "uvas");
        agregar("vegetable","verdura");
        agregar("potato",   "papa/patata");
        agregar("tomato",   "tomate");
        agregar("onion",    "cebolla");
        agregar("carrot",   "zanahoria");
        agregar("soup",     "sopa");
        agregar("salad",    "ensalada");
        agregar("cake",     "pastel/torta");
        agregar("animal",   "animal");
        agregar("horse",    "caballo");
        agregar("cow",      "vaca");
        agregar("pig",      "cerdo/puerco");
        agregar("rabbit",   "conejo");
        agregar("lion",     "león");
        agregar("tiger",    "tigre");
        agregar("elephant", "elefante");
        agregar("bear",     "oso");
        agregar("snake",    "serpiente/culebra");
        agregar("bird",     "pájaro/ave");
        agregar("mountain", "montaña");
        agregar("river",    "río");
        agregar("lake",     "lago");
        agregar("sea",      "mar");
        agregar("ocean",    "océano");
        agregar("beach",    "playa");
        agregar("forest",   "bosque");
        agregar("desert",   "desierto");
        agregar("island",   "isla");
        agregar("cloud",    "nube");
        agregar("storm",    "tormenta");
        agregar("snow",     "nieve");
        agregar("ice",      "hielo");
        agregar("fire",     "fuego");
        agregar("rock",     "roca/piedra");
        agregar("grass",    "hierba/pasto");
        agregar("air",      "aire");
        agregar("street",   "calle");
        agregar("park",     "parque");
        agregar("store",    "tienda");
        agregar("market",   "mercado");
        agregar("church",   "iglesia");
        agregar("airport",  "aeropuerto");
        agregar("hotel",    "hotel");
        agregar("restaurant","restaurante");
        agregar("bank",     "banco");
        agregar("library",  "biblioteca");
        agregar("museum",   "museo");
        agregar("theater",  "teatro");
        agregar("cinema",   "cine");
        agregar("stadium",  "estadio");
        agregar("gym",      "gimnasio");
        agregar("bus",      "autobús/bus");
        agregar("train",    "tren");
        agregar("plane",    "avión");
        agregar("boat",     "barco/bote");
        agregar("taxi",     "taxi");
        agregar("bike",     "bicicleta");
        agregar("bridge",   "puente");
        agregar("minute",   "minuto");
        agregar("hour",     "hora");
        agregar("second",   "segundo");
        agregar("century",  "siglo");
        agregar("history",  "historia");
        agregar("future",   "futuro");
        agregar("past",     "pasado");
        agregar("present",  "presente");
        agregar("moment",   "momento");
        agregar("spring",   "primavera");
        agregar("summer",   "verano");
        agregar("autumn",   "otoño");
        agregar("winter",   "invierno");
        agregar("monday",   "lunes");
        agregar("tuesday",  "martes");
        agregar("wednesday","miércoles");
        agregar("thursday", "jueves");
        agregar("friday",   "viernes");
        agregar("saturday", "sábado");
        agregar("sunday",   "domingo");
        agregar("january",  "enero");
        agregar("february", "febrero");
        agregar("march",    "marzo");
        agregar("april",    "abril");
        agregar("june",     "junio");
        agregar("july",     "julio");
        agregar("august",   "agosto");
        agregar("september","septiembre");
        agregar("october",  "octubre");
        agregar("november", "noviembre");
        agregar("december", "diciembre");
        agregar("internet", "internet");
        agregar("app",      "aplicación/app");
        agregar("screen",   "pantalla");
        agregar("keyboard", "teclado");
        agregar("camera",   "cámara");
        agregar("television","televisión");
        agregar("newspaper","periódico");
        agregar("magazine", "revista");
        agregar("doctor",   "médico/doctor");
        agregar("nurse",    "enfermera/enfermero");
        agregar("medicine", "medicina");
        agregar("arm",      "brazo");
        agregar("leg",      "pierna");
        agregar("foot",     "pie");
        agregar("feet",     "pies");
        agregar("ear",      "oído/oreja");
        agregar("nose",     "nariz");
        agregar("mouth",    "boca");
        agregar("hair",     "cabello/pelo");
        agregar("back",     "espalda");
        agregar("stomach",  "estómago");
        agregar("shoulder", "hombro");
        agregar("knee",     "rodilla");
        agregar("finger",   "dedo");
        agregar("face",     "cara");
        agregar("skin",     "piel");
        agregar("blood",    "sangre");
        agregar("bone",     "hueso");
        agregar("brain",    "cerebro");
        agregar("tooth",    "diente");
        agregar("teeth",    "dientes");
        // Sustantivos ES → EN extra
        agregar("bebé",      "baby");
        agregar("vecino",    "neighbor");
        agregar("vecina",    "neighbor");
        agregar("esposo",    "husband");
        agregar("esposa",    "wife");
        agregar("hijo",      "son");
        agregar("hija",      "daughter");
        agregar("habitación","room");
        agregar("cuarto",    "room");
        agregar("cocina",    "kitchen");
        agregar("baño",      "bathroom");
        agregar("dormitorio","bedroom");
        agregar("jardín",    "garden");
        agregar("piso",      "floor");
        agregar("pared",     "wall");
        agregar("techo",     "roof");
        agregar("cama",      "bed");
        agregar("sofá",      "sofa");
        agregar("lámpara",   "lamp");
        agregar("espejo",    "mirror");
        agregar("reloj",     "clock/watch");
        agregar("llave",     "key");
        agregar("bolso",     "bag");
        agregar("billetera", "wallet");
        agregar("caja",      "box");
        agregar("taza",      "cup");
        agregar("plato",     "plate");
        agregar("vaso",      "glass");
        agregar("tenedor",   "fork");
        agregar("cuchara",   "spoon");
        agregar("cuchillo",  "knife");
        agregar("botella",   "bottle");
        agregar("pan",       "bread");
        agregar("arroz",     "rice");
        agregar("carne",     "meat");
        agregar("pollo",     "chicken");
        agregar("leche",     "milk");
        agregar("jugo",      "juice");
        agregar("azúcar",    "sugar");
        agregar("sal",       "salt");
        agregar("mantequilla","butter");
        agregar("queso",     "cheese");
        agregar("fruta",     "fruit");
        agregar("manzana",   "apple");
        agregar("plátano",   "banana");
        agregar("naranja",   "orange");
        agregar("limón",     "lemon");
        agregar("uvas",      "grapes");
        agregar("verdura",   "vegetable");
        agregar("papa",      "potato");
        agregar("cebolla",   "onion");
        agregar("zanahoria", "carrot");
        agregar("sopa",      "soup");
        agregar("ensalada",  "salad");
        agregar("pastel",    "cake");
        agregar("caballo",   "horse");
        agregar("vaca",      "cow");
        agregar("cerdo",     "pig");
        agregar("conejo",    "rabbit");
        agregar("tigre",     "tiger");
        agregar("elefante",  "elephant");
        agregar("oso",       "bear");
        agregar("serpiente", "snake");
        agregar("montaña",   "mountain");
        agregar("lago",      "lake");
        agregar("océano",    "ocean");
        agregar("playa",     "beach");
        agregar("bosque",    "forest");
        agregar("desierto",  "desert");
        agregar("isla",      "island");
        agregar("nube",      "cloud");
        agregar("tormenta",  "storm");
        agregar("nieve",     "snow");
        agregar("hielo",     "ice");
        agregar("fuego",     "fire");
        agregar("roca",      "rock");
        agregar("hierba",    "grass");
        agregar("calle",     "street");
        agregar("parque",    "park");
        agregar("tienda",    "store/shop");
        agregar("mercado",   "market");
        agregar("iglesia",   "church");
        agregar("aeropuerto","airport");
        agregar("restaurante","restaurant");
        agregar("banco",     "bank");
        agregar("biblioteca","library");
        agregar("museo",     "museum");
        agregar("teatro",    "theater");
        agregar("cine",      "cinema");
        agregar("estadio",   "stadium");
        agregar("gimnasio",  "gym");
        agregar("autobús",   "bus");
        agregar("avión",     "plane");
        agregar("barco",     "boat/ship");
        agregar("bicicleta", "bicycle/bike");
        agregar("puente",    "bridge");
        agregar("minuto",    "minute");
        agregar("hora",      "hour");
        agregar("siglo",     "century");
        agregar("historia",  "history");
        agregar("futuro",    "future");
        agregar("pasado",    "past");
        agregar("presente",  "present");
        agregar("momento",   "moment");
        agregar("primavera", "spring");
        agregar("verano",    "summer");
        agregar("otoño",     "autumn/fall");
        agregar("invierno",  "winter");
        agregar("lunes",     "monday");
        agregar("martes",    "tuesday");
        agregar("miércoles", "wednesday");
        agregar("jueves",    "thursday");
        agregar("viernes",   "friday");
        agregar("sábado",    "saturday");
        agregar("domingo",   "sunday");
        agregar("enero",     "january");
        agregar("febrero",   "february");
        agregar("marzo",     "march");
        agregar("abril",     "april");
        agregar("junio",     "june");
        agregar("julio",     "july");
        agregar("agosto",    "august");
        agregar("septiembre","september");
        agregar("octubre",   "october");
        agregar("noviembre", "november");
        agregar("diciembre", "december");
        agregar("pantalla",  "screen");
        agregar("teclado",   "keyboard");
        agregar("cámara",    "camera");
        agregar("televisión","television");
        agregar("periódico", "newspaper");
        agregar("revista",   "magazine");
        agregar("médico",    "doctor");
        agregar("enfermera", "nurse");
        agregar("medicina",  "medicine");
        agregar("brazo",     "arm");
        agregar("pierna",    "leg");
        agregar("nariz",     "nose");
        agregar("boca",      "mouth");
        agregar("espalda",   "back");
        agregar("estómago",  "stomach");
        agregar("hombro",    "shoulder");
        agregar("rodilla",   "knee");
        agregar("cara",      "face");
        agregar("piel",      "skin");
        agregar("sangre",    "blood");
        agregar("hueso",     "bone");
        agregar("cerebro",   "brain");
        agregar("diente",    "tooth");
        agregar("aplicación","app/application");
        // ── CONTRACCIONES ────────────────────────────────────────
        agregar("don't",  "no");
        agregar("can't",  "no puede");
        agregar("won't",  "no querrá");
        agregar("isn't",  "no es");
        agregar("aren't", "no son");
        agregar("wasn't", "no era");
        agregar("weren't","no eran");
        agregar("haven't","no ha");
        agregar("hasn't", "no ha");
        agregar("didn't", "no hizo");
        agregar("al",     "to the");
        agregar("del",    "of the");

        // ── NUMERALES ────────────────────────────────────────────
        agregar("one",   "uno");
        agregar("two",   "dos");
        agregar("three", "tres");
        agregar("four",  "cuatro");
        agregar("five",  "cinco");
        agregar("six",   "seis");
        agregar("seven", "siete");
        agregar("eight", "ocho");
        agregar("nine",  "nueve");
        agregar("ten",   "diez");
        agregar("first", "primero");
        agregar("second","segundo");
        agregar("third", "tercero");
        agregar("uno",   "one");
        agregar("dos",   "two");
        agregar("tres",  "three");
        agregar("cuatro","four");
        agregar("cinco", "five");
        agregar("seis",  "six");
        agregar("siete", "seven");
        agregar("ocho",  "eight");
        agregar("nueve", "nine");
        agregar("diez",  "ten");
        agregar("primero","first");
        agregar("segundo","second");
        agregar("tercero","third");
    }

    // -------------------------------------------------------
    // MÉTODO AUXILIAR — agrega en ambas direcciones
    // Primero EN→ES, luego solo si la clave ES no existe ya
    // -------------------------------------------------------
    private static void agregar(String origen, String destino) {
        // El primer mapa (EN→ES) guarda todo
        EN_A_ES.putIfAbsent(origen.toLowerCase(), destino);
        // El mapa inverso (ES→EN) guarda el destino solo si no choca
        ES_A_EN.putIfAbsent(destino.toLowerCase().split("/")[0].trim(), origen);
    }

    // -------------------------------------------------------
    // MÉTODO PRINCIPAL — traduce lista de tokens
    // -------------------------------------------------------
    /**
     * Traduce la lista de tokens al idioma destino.
     *
     * @param tokens  lista generada por el Lexer
     * @param idioma  "EN" para inglés→español, "ES" para español→inglés
     * @return        objeto ResultadoTraduccion con el texto y el detalle
     */
    public ResultadoTraduccion traducir(List<Token> tokens, String idioma) {

        Map<String, String> diccionario =
                idioma.equalsIgnoreCase("EN") ? EN_A_ES : ES_A_EN;

        StringBuilder traduccion  = new StringBuilder();
        List<DetalleTraduccion> detalles = new ArrayList<>();
        List<String> noTraducidas = new ArrayList<>();

        for (int i = 0; i < tokens.size(); i++) {
            Token t = tokens.get(i);

            // Los signos de puntuación pasan tal cual
            if (t.getTipo() == TokenType.PUNTUACION) {
                String signo = adaptarPuntuacion(t.getValor(), idioma);
                agregarConEspacio(traduccion, signo, true);
                detalles.add(new DetalleTraduccion(
                        t.getValor(), signo, t.getTipo().name(), true));
                continue;
            }

            String palabra   = t.getValor();
            String clave     = palabra.toLowerCase();
            String traducida = diccionario.get(clave);

            if (traducida == null) {
                // Intento alternativo: sin acentos
                traducida = diccionario.get(quitarAcentos(clave));
            }

            if (traducida == null) {
                // Intento en el mapa contrario (palabras que están en EN_A_ES pero origen ES)
                Map<String, String> mapAlt = idioma.equalsIgnoreCase("EN") ? ES_A_EN : EN_A_ES;
                traducida = mapAlt.get(clave);
                if (traducida == null) traducida = mapAlt.get(quitarAcentos(clave));
            }

            if (traducida == null) {
                // Si es nombre propio, lo dejamos tal cual (sin corchetes)
                // igual que Google Translate con nombres propios
                if (t.isEsNombrePropio()) {
                    String resultado2 = (traduccion.length() == 0) ? capitalizar(palabra) : palabra;
                    agregarConEspacio(traduccion, resultado2, false);
                    detalles.add(new DetalleTraduccion(
                            palabra, resultado2, t.getTipo().name(), true));
                } else if (t.getSugerencia() != null) {
                    // Usar la sugerencia para traducir
                    String sugerTrad = diccionario.get(t.getSugerencia());
                    if (sugerTrad == null) sugerTrad = palabra;
                    String resultado2 = (traduccion.length() == 0) ? capitalizar(sugerTrad) : sugerTrad;
                    agregarConEspacio(traduccion, resultado2, false);
                    detalles.add(new DetalleTraduccion(
                            palabra, resultado2 + "(*)", t.getTipo().name(), true));
                } else {
                    // Palabra desconocida: la dejamos igual (sin corchetes) y registramos
                    noTraducidas.add(palabra);
                    String resultado2 = (traduccion.length() == 0) ? capitalizar(palabra) : palabra;
                    agregarConEspacio(traduccion, resultado2, false);
                    detalles.add(new DetalleTraduccion(
                            palabra, resultado2, t.getTipo().name(), false));
                }
            } else {
                // Aplicamos capitalización si es la primera palabra
                String resultado = (traduccion.length() == 0)
                        ? capitalizar(traducida)
                        : traducida;
                agregarConEspacio(traduccion, resultado, false);
                detalles.add(new DetalleTraduccion(
                        palabra, resultado, t.getTipo().name(), true));
            }
        }

        return new ResultadoTraduccion(
                traduccion.toString().trim(),
                detalles,
                noTraducidas
        );
    }

    // -------------------------------------------------------
    // HELPERS
    // -------------------------------------------------------

    /** Agrega texto al StringBuilder con espacio, excepto antes de puntuación */
    private void agregarConEspacio(StringBuilder sb, String texto, boolean esPuntuacion) {
        if (sb.length() == 0) {
            sb.append(texto);
        } else if (esPuntuacion) {
            // Los signos van pegados a la palabra anterior
            sb.append(texto);
        } else {
            sb.append(" ").append(texto);
        }
    }

    /** Primera letra en mayúscula */
    private String capitalizar(String texto) {
        if (texto == null || texto.isEmpty()) return texto;
        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }

    /** Convierte signos de apertura (¡¿) según el idioma destino */
    private String adaptarPuntuacion(String signo, String idiomaOrigen) {
        // Si vamos de ES a EN, quitamos ¡ y ¿
        if (idiomaOrigen.equalsIgnoreCase("ES")) {
            if (signo.equals("¡") || signo.equals("¿")) return "";
        }
        return signo;
    }

    /** Elimina acentos para búsqueda alternativa */
    private String quitarAcentos(String s) {
        return s.replace("á","a").replace("é","e")
                .replace("í","i").replace("ó","o")
                .replace("ú","u").replace("ü","u")
                .replace("ñ","n");
    }

    // -------------------------------------------------------
    // CLASES INTERNAS DE RESULTADO
    // -------------------------------------------------------

    /** Resultado completo de la traducción */
    public static class ResultadoTraduccion {
        private final String textoTraducido;
        private final List<DetalleTraduccion> detalles;
        private final List<String> palabrasNoTraducidas;

        public ResultadoTraduccion(String textoTraducido,
                                   List<DetalleTraduccion> detalles,
                                   List<String> palabrasNoTraducidas) {
            this.textoTraducido       = textoTraducido;
            this.detalles             = detalles;
            this.palabrasNoTraducidas = palabrasNoTraducidas;
        }

        public String getTextoTraducido()              { return textoTraducido; }
        public List<DetalleTraduccion> getDetalles()   { return detalles; }
        public List<String> getPalabrasNoTraducidas()  { return palabrasNoTraducidas; }
        public boolean isTradicionCompleta()           { return palabrasNoTraducidas.isEmpty(); }
    }

    /** Detalle de la traducción de una sola palabra */
    public static class DetalleTraduccion {
        private final String original;
        private final String traduccion;
        private final String tipoToken;
        private final boolean encontrada;

        public DetalleTraduccion(String original, String traduccion,
                                 String tipoToken, boolean encontrada) {
            this.original   = original;
            this.traduccion = traduccion;
            this.tipoToken  = tipoToken;
            this.encontrada = encontrada;
        }

        public String  getOriginal()   { return original; }
        public String  getTraduccion() { return traduccion; }
        public String  getTipoToken()  { return tipoToken; }
        public boolean isEncontrada()  { return encontrada; }

        @Override
        public String toString() {
            String estado = encontrada ? "✓" : "✗ (no encontrada)";
            return String.format("%-20s → %-25s [%s] %s",
                    original, traduccion, tipoToken, estado);
        }
    }

    // -------------------------------------------------------
    // UTILIDAD — expone el diccionario para que el Lexer lo use
    // -------------------------------------------------------

    /**
     * Retorna el mapa completo de palabras → TokenType que necesita el Lexer.
     * Llama a este método en Main para no duplicar código.
     */
    public static Map<String, com.compilador.lexer.TokenType> getDiccionarioTokens() {
        Map<String, com.compilador.lexer.TokenType> mapa = new LinkedHashMap<>();

        // Artículos
        for (String p : new String[]{"the","a","an","el","la","los","las","un","una","unos","unas"})
            mapa.put(p, com.compilador.lexer.TokenType.ARTICULO);

        // Posesivos
        for (String p : new String[]{"my","your","his","her","its","our","their","mi","tu","su","nuestro","nuestra","sus"})
            mapa.put(p, com.compilador.lexer.TokenType.POSESIVO);

        // Demostrativos
        for (String p : new String[]{"this","that","these","those","este","esta","estos","estas","ese","esa","esos","esas","aquel","aquella","aquellos","esto","eso","aquello"})
            mapa.put(p, com.compilador.lexer.TokenType.DEMOSTRATIVO);

        // Indefinidos
        for (String p : new String[]{"some","any","every","each","algún","alguna","ningún","todo","todos","cada"})
            mapa.put(p, com.compilador.lexer.TokenType.INDEFINIDO);

        // Numerales
        for (String p : new String[]{"one","two","three","four","five","six","seven","eight","nine","ten","first","second","third","uno","dos","tres","cuatro","cinco","seis","siete","ocho","nueve","diez","primero","segundo","tercero"})
            mapa.put(p, com.compilador.lexer.TokenType.NUMERAL);

        // Pronombres personales
        for (String p : new String[]{"i","you","he","she","it","we","they","yo","tú","él","ella","nosotros","nosotras","ellos","ellas","usted","ustedes"})
            mapa.put(p, com.compilador.lexer.TokenType.PRONOMBRE_PERSONAL);

        // Pronombres demostrativos
        for (String p : new String[]{"esto","eso","aquello"})
            mapa.put(p, com.compilador.lexer.TokenType.PRONOMBRE_DEMOSTRATIVO);

        // Pronombres interrogativos
        for (String p : new String[]{"who","what","where","when","why","how","which","quién","qué","dónde","cuándo","cómo","cuál"})
            mapa.put(p, com.compilador.lexer.TokenType.PRONOMBRE_INTERROGATIVO);

        // Sustantivos — vocabulario ampliado (600+ palabras)
        for (String p : new String[]{
            // EN — Personas y familia
            "cat","cats","dog","dogs","house","houses","book","books","car","cars",
            "school","university","teacher","student","students","friend","friends",
            "family","mother","father","brother","sister","child","children",
            "man","men","woman","women","boy","girl","baby","babies","adult","adults",
            "person","people","couple","twin","twins","grandma","grandpa","grandmother",
            "grandfather","uncle","aunt","nephew","niece","cousin","neighbor","neighbors",
            "boss","employee","colleague","partner","husband","wife","son","daughter",
            // EN — Cuerpo
            "body","city","cities","country","world","time","day","night","morning",
            "afternoon","year","month","week","water","food","money","work","life",
            "hand","hands","eye","eyes","head","heart","door","window","table",
            "chair","computer","phone","road","flower","tree","sun","moon","sky",
            "rain","wind","arm","arms","leg","legs","foot","feet","ear","ears",
            "nose","mouth","hair","back","stomach","shoulder","knee","finger","fingers",
            "face","skin","blood","bone","brain","tooth","teeth",
            // EN — Casa y objetos
            "room","rooms","kitchen","bathroom","bedroom","living","garden","yard",
            "floor","wall","roof","ceiling","stairs","bed","beds","sofa","couch",
            "lamp","mirror","clock","key","keys","bag","bags","wallet","purse",
            "box","cup","plate","glass","fork","spoon","knife","bottle","bowl",
            "towel","pillow","blanket","curtain","carpet","shelf","drawer","closet",
            // EN — Comida y bebida
            "bread","rice","meat","chicken","fish","egg","eggs","milk","juice",
            "coffee","tea","sugar","salt","butter","cheese","fruit","apple","apples",
            "banana","bananas","orange","oranges","lemon","grapes","strawberry",
            "vegetable","potato","tomato","onion","carrot","lettuce","soup","salad",
            "pizza","burger","sandwich","cake","chocolate","ice cream","cookie",
            // EN — Naturaleza y clima
            "animal","animals","bird","birds","horse","cow","pig","rabbit","lion",
            "tiger","elephant","bear","fish","snake","mountain","river","lake",
            "sea","ocean","beach","forest","jungle","desert","island","volcano",
            "cloud","storm","snow","ice","fire","earth","ground","rock","stone",
            "grass","plant","plants","leaf","leaves","wood","sand","air","light",
            // EN — Ciudad y lugares
            "street","avenue","park","store","shop","market","hospital","church",
            "airport","station","hotel","restaurant","cafe","bank","office","library",
            "museum","theater","cinema","stadium","gym","mall","pharmacy","gas","station",
            "bus","train","plane","boat","ship","taxi","bike","bicycle","road","bridge",
            // EN — Tecnología y trabajo
            "internet","website","app","software","data","screen","keyboard","mouse",
            "camera","television","radio","newspaper","magazine","letter","email",
            "message","call","meeting","project","report","company","business",
            "factory","farm","hospital","clinic","medicine","doctor","nurse",
            // EN — Tiempo y números
            "second","minute","hour","century","decade","century","history","future",
            "past","present","moment","date","age","century","monday","tuesday",
            "wednesday","thursday","friday","saturday","sunday","january","february",
            "march","april","may","june","july","august","september","october",
            "november","december","spring","summer","fall","autumn","winter",
            // ES — Todo equivalente
            "gato","gatos","perro","perros","casa","casas","libro","libros",
            "carro","carros","auto","autos","escuela","universidad","maestro","maestra",
            "profesor","profesora","estudiante","estudiantes","amigo","amiga","amigos","amigas",
            "familia","familias","madre","mamá","padre","papá","hermano","hermana","hermanos",
            "bebé","bebés","adulto","adulta","persona","personas","pareja","gemelo","abuela",
            "abuelo","tío","tía","sobrino","sobrina","primo","prima","vecino","vecina",
            "jefe","empleado","colega","esposo","esposa","hijo","hija","nieto","nieta",
            // ES — Cuerpo
            "cuerpo","brazo","brazos","pierna","piernas","pie","pies","oído","oídos",
            "nariz","boca","cabello","pelo","espalda","estómago","hombro","rodilla",
            "dedo","dedos","cara","piel","sangre","hueso","cerebro","diente","dientes",
            "ojo","ojos","mano","manos","cabeza","corazón","niño","niña","hombre","mujer",
            // ES — Casa y objetos
            "habitación","cuarto","cocina","baño","dormitorio","jardín","piso","pared",
            "techo","escalera","cama","sofá","lámpara","espejo","reloj","llave","llaves",
            "bolso","billetera","caja","taza","plato","vaso","tenedor","cuchara","cuchillo",
            "botella","toalla","almohada","cobija","frazada","cortina","alfombra","cajón","armario",
            // ES — Comida
            "pan","arroz","carne","pollo","pescado","huevo","huevos","leche","jugo",
            "café","azúcar","sal","mantequilla","queso","fruta","manzana","plátano",
            "naranja","limón","uvas","fresa","verdura","papa","tomate","cebolla",
            "zanahoria","lechuga","sopa","ensalada","pastel","galleta","helado",
            // ES — Naturaleza
            "animal","animales","pájaro","pájoros","caballo","vaca","cerdo","conejo",
            "tigre","elefante","oso","serpiente","montaña","río","lago","mar",
            "océano","playa","bosque","selva","desierto","isla","volcán","nube",
            "tormenta","nieve","hielo","fuego","tierra","roca","piedra","hierba",
            "planta","plantas","hoja","hojas","madera","arena","luz","aire",
            // ES — Ciudad
            "calle","avenida","parque","tienda","mercado","hospital","iglesia",
            "aeropuerto","estación","hotel","restaurante","cafetería","banco","oficina",
            "biblioteca","museo","teatro","cine","estadio","gimnasio","farmacia",
            "autobús","bus","tren","avión","barco","taxi","bicicleta","puente",
            // ES — Tecnología y trabajo
            "pantalla","teclado","cámara","televisión","radio","periódico","revista",
            "mensaje","reunión","proyecto","informe","empresa","negocio","fábrica",
            "granja","clínica","medicina","médico","enfermera",
            // ES — Tiempo
            "segundo","minuto","hora","siglo","historia","futuro","pasado","presente",
            "momento","fecha","edad","lunes","martes","miércoles","jueves","viernes",
            "sábado","domingo","enero","febrero","marzo","abril","junio","julio",
            "agosto","septiembre","octubre","noviembre","diciembre","primavera","verano",
            "otoño","invierno","trabajo","ciudad","país","mundo","dinero","comida","vida"
        }) mapa.put(p, com.compilador.lexer.TokenType.SUSTANTIVO);

        // Verbos
        for (String p : new String[]{
            "run","runs","ran","jump","jumps","eat","eats","ate","sleep","sleeps",
            "walk","walks","talk","talks","play","plays","work","works","read","reads",
            "write","writes","think","thinks","know","knows","go","goes","went",
            "come","comes","came","see","sees","saw","look","looks","want","wants",
            "need","needs","have","has","had","be","is","are","was","were",
            "make","makes","made","take","takes","give","gives","find","finds",
            "love","loves","live","lives","study","studies","learn","learns",
            "teach","teaches","help","helps","ask","asks","say","says","said",
            "feel","feels","hear","hears","bring","brings","buy","buys","sell","sells",
            "open","opens","close","closes","start","starts","finish","finishes",
            "wait","waits","leave","leaves","arrive","arrives",
            "correr","corre","corrió","saltar","salta","comer","come","comió",
            "dormir","duerme","caminar","camina","hablar","habla","jugar","juega",
            "trabajar","trabaja","leer","lee","escribir","escribe","pensar","piensa",
            "saber","sabe","ir","va","fue","venir","viene","vino","ver","ve","vio",
            "mirar","mira","querer","quiere","necesitar","necesita","tener","tiene",
            "ser","estar","es","son","hacer","hace","hizo","tomar","toma","dar","da",
            "encontrar","encuentra","amar","ama","vivir","vive","estudiar","estudia",
            "aprender","aprende","enseñar","enseña","ayudar","ayuda","preguntar","pregunta",
            "decir","dice","dijo","sentir","siente","escuchar","escucha","traer","trae",
            "comprar","compra","vender","vende","abrir","abre","cerrar","cierra",
            "empezar","comenzar","empieza","terminar","termina","esperar","espera",
            "salir","sale","llegar","llega",
            // Formas yo
            "necesito","quiero","tengo","soy","estoy","voy","hablo","leo",
            "escribo","pienso","veo","doy","hago","puedo","debo","vivo","amo",
            "ayudo","aprendo","compro","vendo","abro","cierro","espero",
            "llego","salgo","traigo","siento","escucho","miro","encuentro",
            "tomo","digo","pregunto","empiezo","termino","corro","salto","duermo",
            "camino","juego","trabajo","estudio","entiendo","recuerdo","prefiero",
            "intento","uso","creo","conozco","recibo","llamo","visito"
        }) mapa.put(p, com.compilador.lexer.TokenType.VERBO);

        // Adjetivos
        for (String p : new String[]{
            "big","small","fast","slow","good","bad","beautiful","ugly","old","young",
            "new","hot","cold","happy","sad","angry","tired","strong","weak",
            "tall","short","long","easy","hard","important","interesting","funny",
            "clean","dirty","rich","poor","smart","kind","open","closed",
            "grande","pequeño","pequeña","rápido","rápida","lento","lenta",
            "bueno","buena","malo","mala","hermoso","hermosa","bello","bella",
            "feo","fea","viejo","vieja","joven","nuevo","nueva","caliente",
            "frío","fría","feliz","contento","triste","enojado","cansado",
            "fuerte","débil","alto","alta","bajo","largo","larga","fácil",
            "difícil","importante","interesante","gracioso","divertido",
            "limpio","limpia","sucio","sucia","rico","rica","pobre","inteligente","amable"
        }) mapa.put(p, com.compilador.lexer.TokenType.ADJETIVO);

        // Calificativos (comparativos y superlativos)
        for (String p : new String[]{"better","worse","best","worst","more","most","less","least","mejor","peor","más","menos"})
            mapa.put(p, com.compilador.lexer.TokenType.CALIFICATIVO);

        // Adverbios tiempo
        for (String p : new String[]{"today","yesterday","tomorrow","now","soon","already","still","always","never","often","sometimes","usually","lately","before","after","hoy","ayer","ahora","pronto","ya","todavía","siempre","nunca","antes","después","luego"})
            mapa.put(p, com.compilador.lexer.TokenType.ADVERBIO_TIEMPO);

        // Adverbios lugar
        for (String p : new String[]{"here","there","everywhere","nowhere","inside","outside","above","below","near","far","aquí","allí","allá","adentro","afuera","arriba","abajo","cerca","lejos"})
            mapa.put(p, com.compilador.lexer.TokenType.ADVERBIO_LUGAR);

        // Adverbios cantidad
        for (String p : new String[]{"much","many","little","few","very","too","enough","mucho","muchos","poco","pocos","muy","demasiado","suficiente"})
            mapa.put(p, com.compilador.lexer.TokenType.ADVERBIO_CANTIDAD);

        // Adverbios modo
        for (String p : new String[]{"quickly","slowly","well","badly","carefully","easily","together","rápidamente","lentamente","bien","mal","cuidadosamente","fácilmente","juntos"})
            mapa.put(p, com.compilador.lexer.TokenType.ADVERBIO_MODO);

        // Adverbios afirmación
        for (String p : new String[]{"yes","sure","okay","sí","claro"})
            mapa.put(p, com.compilador.lexer.TokenType.ADVERBIO_AFIRMACION);

        // Adverbios negación
        for (String p : new String[]{"no","not","neither","tampoco"})
            mapa.put(p, com.compilador.lexer.TokenType.ADVERBIO_NEGACION);

        // Adverbios duda
        for (String p : new String[]{"maybe","perhaps","probably","possibly","quizás","probablemente"})
            mapa.put(p, com.compilador.lexer.TokenType.ADVERBIO_DUDA);

        // Preposiciones
        for (String p : new String[]{
            "in","on","at","to","from","with","without","of","for","by","about",
            "after","before","between","through","during","under","over","against",
            "within","around","behind","beside","beyond",
            "en","de","con","sin","para","por","sobre","entre","durante","bajo",
            "contra","hasta","desde","hacia","según","ante"
        }) mapa.put(p, com.compilador.lexer.TokenType.PREPOSICION);

        // Conjunciones copulativas
        for (String p : new String[]{"and","y","e"})
            mapa.put(p, com.compilador.lexer.TokenType.CONJUNCION_COPULATIVA);

        // Conjunciones adversativas
        for (String p : new String[]{"but","however","yet","pero","sino","sin embargo"})
            mapa.put(p, com.compilador.lexer.TokenType.CONJUNCION_ADVERSATIVA);

        // Conjunciones disyuntivas
        for (String p : new String[]{"or","either","o","u"})
            mapa.put(p, com.compilador.lexer.TokenType.CONJUNCION_DISYUNTIVA);

        // Conjunciones distributivas
        for (String p : new String[]{"both","ya"})
            mapa.put(p, com.compilador.lexer.TokenType.CONJUNCION_DISTRIBUTIVA);

        // Conjunciones explicativas
        for (String p : new String[]{"that is","es decir","o sea"})
            mapa.put(p, com.compilador.lexer.TokenType.CONJUNCION_EXPLICATIVA);

        // Conjunciones condicionales
        for (String p : new String[]{"if","unless","si","a menos que"})
            mapa.put(p, com.compilador.lexer.TokenType.CONJUNCION_CONDICIONAL);

        // Conjunciones causales
        for (String p : new String[]{"because","since","as","porque","pues","dado que"})
            mapa.put(p, com.compilador.lexer.TokenType.CONJUNCION_CAUSAL);

        // Conjunciones consecutivas
        for (String p : new String[]{"then","therefore","so","entonces","por lo tanto","así que"})
            mapa.put(p, com.compilador.lexer.TokenType.CONJUNCION_CONSECUTIVA);

        // Conjunciones concesivas
        for (String p : new String[]{"although","though","aunque","aun cuando"})
            mapa.put(p, com.compilador.lexer.TokenType.CONJUNCION_CONCESIVA);

        // Conjunciones comparativas
        for (String p : new String[]{"than","like","como","que","tal como"})
            mapa.put(p, com.compilador.lexer.TokenType.CONJUNCION_COMPARATIVA);

        // Conjunciones finales
        for (String p : new String[]{"so that","in order to","para que","a fin de"})
            mapa.put(p, com.compilador.lexer.TokenType.CONJUNCION_FINAL);

        // Interjecciones
        for (String p : new String[]{"oh","wow","hey","ouch","hurray","hello","hi","¡oh!","¡ay!","¡hurra!","¡hola!"})
            mapa.put(p, com.compilador.lexer.TokenType.INTERJECCION);

        // Contracciones
        for (String p : new String[]{"don't","can't","won't","isn't","aren't","wasn't","weren't","haven't","hasn't","didn't","al","del"})
            mapa.put(p, com.compilador.lexer.TokenType.CONTRACCION);

        return mapa;
    }
}
