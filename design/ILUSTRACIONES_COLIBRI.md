# Ilustraciones del colibrí dorado

Generadas con la herramienta integrada ImageGen, usando `NUEVO_DISEÑO.png` como referencia de estilo. Las escenas segunda y tercera también utilizaron las imágenes anteriores para mantener la apariencia de Alma y del colibrí.

## Prompts de las escenas

Dirección compartida: `illustration-story`, una ilustración horizontal 3:2 por escena, acabado infantil pulido con volumen suave, colores vivos, ojos expresivos, jardín frondoso, montañas azules y luz cálida. Sin texto, interfaz ni marcas de agua. Alma: cabello oscuro en dos trenzas, ojos marrones, camiseta violeta y overol turquesa. Colibrí: plumaje dorado, alas y cola con acentos naranjas, ojos grandes y pico fino curvado, siguiendo la referencia.

1. Al amanecer, Alma se arrodilla junto al viejo roble y descubre una pluma dorada brillante sobre el césped. Se muestra curiosa y contenta. El colibrí todavía no aparece.
2. Alma y su abuelo de cabello gris y camisa crema separan cuidadosamente dos ramas bajas para liberar al pequeño colibrí dorado, que empieza a extender las alas. Sin heridas, cuerdas ni jaulas.
3. El colibrí libre vuela junto a las flores rojas del jardín; Alma sostiene la pluma y lo observa agradecida. Un rastro brillante curvo sugiere las vueltas del ave; aparece un solo colibrí.

## Integración

Recursos originales PNG guardados en `presentation/src/main/res/drawable-nodpi/cuento_colibri_escena_1.png`, `cuento_colibri_escena_2.png` y `cuento_colibri_escena_3.png`.

`LeccionPruebaScreen.kt` presenta la escena correspondiente antes del texto de cada parte, sin recortar la ilustración, con descripción accesible. Cada cambio de parte vuelve al inicio del desplazamiento para mostrar la siguiente escena.

Alcance: ilustración del cuento de muestra existente. No implementa el módulo de contenido ni modifica IAM. Su aceptación y el correo real continúan pendientes.
