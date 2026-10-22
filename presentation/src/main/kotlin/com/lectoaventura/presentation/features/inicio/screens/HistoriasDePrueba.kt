package com.lectoaventura.presentation.features.inicio.screens

internal data class PreguntaPrueba(
    val pregunta: String,
    val opciones: List<String>,
    val respuesta: Int,
    val explicacion: String,
)

internal data class HistoriaPrueba(
    val id: String,
    val titulo: String,
    val mundo: String,
    val partes: List<String>,
    val preguntas: List<PreguntaPrueba>,
)

internal val historiasDePrueba = listOf(
    HistoriaPrueba(
        id = "colibri",
        titulo = "El misterio del colibrí dorado",
        mundo = "Bosque de las Palabras",
        partes = listOf(
            "Al amanecer, Alma encontró una pluma brillante junto al viejo roble. Parecía dorada y todavía estaba tibia. Desde una rama llegó un suave zumbido.",
            "Un pequeño colibrí se había enredado entre dos ramas. Alma pidió ayuda a su abuelo. Juntos separaron las ramas con cuidado y el ave quedó libre.",
            "El colibrí voló hasta las flores rojas del jardín. Antes de irse, dio tres vueltas alrededor de Alma. La pluma dorada no era un tesoro perdido: era una señal para pedir ayuda.",
        ),
        preguntas = listOf(
            PreguntaPrueba(
                "¿Dónde encontró Alma la pluma?",
                listOf("Junto al viejo roble", "En el río", "Dentro de una caja"),
                0,
                "El primer párrafo cuenta que la pluma estaba junto al viejo roble.",
            ),
            PreguntaPrueba(
                "¿Qué problema tenía el colibrí?",
                listOf("No podía cantar", "Se había enredado entre ramas", "Había perdido su nido"),
                1,
                "Alma oyó un zumbido y encontró al colibrí atrapado entre dos ramas.",
            ),
            PreguntaPrueba(
                "¿Qué podía significar la pluma dorada?",
                listOf("Una señal para pedir ayuda", "Un mapa del jardín", "Un premio para Alma"),
                0,
                "Al final, Alma comprende que la pluma era una señal para pedir ayuda.",
            ),
        ),
    ),
    HistoriaPrueba(
        id = "buho",
        titulo = "El búho que guardaba palabras",
        mundo = "Bosque de las Palabras",
        partes = listOf(
            "Nico visitó el bosque con una libreta vacía. En una rama vio un búho violeta con un libro abierto. Cada vez que el búho decía una palabra, una hoja nueva aparecía en el libro.",
            "El búho le preguntó a Nico qué palabra describía la lluvia suave. Nico pensó un momento y respondió: «serena». El búho sonrió y escribió la palabra con tinta verde.",
            "Nico guardó «serena» en su libreta. De regreso a casa, escuchó la lluvia y recordó que una palabra precisa puede ayudar a imaginar mejor una escena.",
        ),
        preguntas = listOf(
            PreguntaPrueba(
                "¿Qué aparecía en el libro del búho?",
                listOf("Una hoja cada vez que decía una palabra", "Un dibujo del río", "Una pluma dorada"),
                0,
                "Las palabras del búho hacían aparecer hojas nuevas en el libro.",
            ),
            PreguntaPrueba(
                "¿Qué palabra eligió Nico para la lluvia suave?",
                listOf("Ruidosa", "Serena", "Lejana"),
                1,
                "Nico eligió «serena» para describir la lluvia suave.",
            ),
            PreguntaPrueba(
                "¿Qué aprendió Nico?",
                listOf("Que las libretas solo sirven para dibujar", "Que la lluvia siempre es fuerte", "Que una palabra precisa ayuda a imaginar"),
                2,
                "Al escuchar la lluvia, Nico recordó cómo una palabra precisa mejora la imagen de una escena.",
            ),
        ),
    ),
    HistoriaPrueba(
        id = "luna",
        titulo = "La pista de la luna",
        mundo = "Valle de los Detectives",
        partes = listOf(
            "Sara vio pequeñas huellas plateadas cerca del estanque. A su lado había gotas brillantes y unas hojas movidas. La luna iluminaba el sendero.",
            "Sara siguió las huellas hasta un arbusto. Allí, un conejo bebía agua. Sus patas mojadas reflejaban la luz de la luna y parecían plateadas.",
            "El misterio se resolvió sin asustar al conejo. Sara volvió a casa y anotó sus pistas: huellas, gotas y un estanque cercano.",
        ),
        preguntas = listOf(
            PreguntaPrueba(
                "¿Qué encontró Sara cerca del estanque?",
                listOf("Huellas plateadas", "Una llave dorada", "Un libro abierto"),
                0,
                "El primer detalle del cuento son las huellas plateadas junto al estanque.",
            ),
            PreguntaPrueba(
                "¿Por qué parecían plateadas las patas del conejo?",
                listOf("Tenían pintura", "Reflejaban la luz de la luna", "Estaban cubiertas de polvo"),
                1,
                "Las patas mojadas reflejaban la luz de la luna.",
            ),
            PreguntaPrueba(
                "¿Qué hizo Sara para resolver el misterio?",
                listOf("Siguió las pistas hasta el arbusto", "Se llevó al conejo a casa", "Esperó a que saliera el sol"),
                0,
                "Sara siguió las huellas y las gotas hasta encontrar al conejo en el arbusto.",
            ),
        ),
    ),
)
