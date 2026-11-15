# Entrega con asistente de lectura — LectoAventura

Esta entrega es la del [10/11/2026](../ENTREGA_EXPO_20261110/RESULTADOS.md) más el Módulo 8, Asistente de lectura (RF-072 a RF-074). Con ella la app cubre los 12 módulos del documento de requisitos. RF-075 (borrador para la docente) es de la V1.1.

## Verificación ejecutada

| Comprobación | Resultado |
| --- | --- |
| Backend: tipos, ESLint y formato | Aprobado |
| Backend: pruebas unitarias | 68/68; incluye un conjunto adversarial de más de 300 casos sin fugas de respuesta |
| Integración del asistente sobre la base aislada | 8 verificaciones aprobadas; p95 de 25 ms |
| Android: application / data / presentation | 63 pruebas, cero fallos y cero omitidas |
| Android: ensamblado y lint | BUILD SUCCESSFUL; cero errores y 11 advertencias |
| Accesos, administración MFA y aventura DEMO | PASS con el servidor nuevo |
| APK instalado en el Mi Note 10 Pro | La huella coincide con el archivo de entrega |

## APK

- Archivo: `LectoAventura-expo.apk`, 26 889 309 bytes.
- SHA-256: `931f22f12b2d2b06d717fca07c410a88577792ab4531f1fb2322d8387ee26a40`.
- `INICIAR_LECTURA.ps1 -Instalar` valida esta huella.

## Diseño inspirado en la referencia de la usuaria

Todas las ilustraciones son propias de LectoAventura. Se dibujaron con código a 4 veces su tamaño y se redujeron con suavizado para que se vean nítidas: búho lector, los cinco mundos (🧭 brújula, 🔍 lupa, 🔭 telescopio, 💡 idea, 👑 corona), libro mágico, medalla, trofeo, paisaje, miniaturas de cuentos e íconos de la barra. Están en `presentation/src/main/res/drawable-nodpi/ilu_*.webp`, unos 240 KB en total. El ícono de la app es nuevo: un búho lector sobre un fondo morado (`app/src/main/res/drawable-nodpi/ic_app_*.webp`), dentro de la zona segura del ícono adaptativo. Las imágenes anteriores siguen en el proyecto y en git, pero la app ya no las usa.

- **Inicio de sesión:** botones grandes 🧒 Estudiante, 👪 Familia y 🍎 Docente, botón «¡Entrar a leer! ➜», entrada desde el teclado y edad elegida con botones al registrarse.
- **Inicio:** cabecera morada con avatar, «Hola, nombre» e ilustración, y tarjetas con imagen y flecha: Mis mundos, Mi perfil, Mi progreso lector (cuentos terminados y actividades valoradas), Reto del día con botón amarillo «¡Jugar ahora!» y Todos los cuentos.
- **Mundos:** tarjetas con la ilustración de cada mundo, píldora de estado (Completado, Disponible o Bloqueado) y barra de avance. Al tocar uno se abre con paisaje, cartel con su nombre, meta, «Has leído X de Y cuentos» y sus cuentos con miniatura, ✓ si ya se leyeron y 🔒 si están cerrados. Cuentos por mundo en la base de exposición: Explorador 6 y los demás 3 cada uno.
- **Logros:** cabecera con medalla, nivel lector con escudo y barra de puntos, cuadros de racha actual, mejor racha, mundos completados e insignias, botón «Actualizar pasaporte», reto del día e ilustración de festejo.
- **Mi perfil y avatar:** el estudiante elige entre 12 avatares (🦉 🦊 🐰 🐻 🐱 🐦 🐲 🤖 🦄 🦁 🐼 🐢). Se guarda en el servidor con `PUT /yo/avatar`, que solo acepta esa lista, y se ve de inmediato en el inicio.
- **Navegación:** la pestaña activa se resalta en morado y la tercera se llama «Logros».
- **Sin interrupciones:** ya no aparece el aviso del diagnóstico terminado al entrar.
- **Títulos limpios:** la app muestra «La huella junto al porche» en vez de «[DEMO TÉCNICO MISIONES] …» y oculta las misiones de pruebas automáticas. La base conserva sus marcas DEMO, porque la semilla y los verificadores las usan.

Verificación del diseño: Android con 66 pruebas sin fallos y lint sin errores. La integración del asistente y del avatar pasa 9/9.

## Cuentos completos e ilustrados

Antes, los 15 cuentos DEMO de los mundos tenían 2 párrafos, una pregunta y ninguna imagen. `npm run demo:seed-cuentos-completos` publicó una **versión nueva** de cada uno:

- 4 párrafos (10 oraciones) con inicio, problema y desenlace.
- 6 actividades: una antes de leer (a partir del título), una durante la lectura (anclada al texto ya leído), tres después y una para ordenar la historia.
- Pistas P1 a P3, explicación tras el cuarto intento y solo habilidades del mundo al que pertenece el cuento.
- Una portada ilustrada propia (WebP de 10 a 30 KB) en `assets/cuentos-completos`.

La versión anterior quedó archivada; las 419 respuestas y 50 sesiones guardadas no cambiaron. `npm run demo:verify-cuentos-completos` comprueba los 15 cuentos, las 90 actividades y las ilustraciones; los verificadores de aventura y de cuentas siguen en PASS. El contenido sigue en `scripts/fixtures/expo-cuentos-completos.cjs`.

## Valores en cada cuento

Cada uno de los 19 cuentos tiene un valor con emoji, una moraleja y una pregunta para la vida del niño (tabla `contenido_valor_lectura`, migración 011; carga con `npm run demo:seed-valores`). La portada muestra «💛 Hoy aprendemos: valor» y, al terminar, la tarjeta «🌟 El mensaje del cuento» muestra la moraleja y «💭 Para pensar». La API solo envía la moraleja y la pregunta cuando la lectura está finalizada. En Inicio, el «🎯 Reto del día» es una tarjeta naranja con barra de avance y hay un «💛 Valor del día» que cambia cada día.

## Docente y niño conectados

- Tareas en 3 pasos (quién, qué y hasta cuándo); al tocar una tarea activa se ve quién terminó y quién falta.
- Matrícula uno por uno con PIN automático, CSV escrito en la app, tarjetas con PIN nuevo para los elegidos y exportación en PDF.
- «😴 Sin leer esta semana», «🎯 Necesitan apoyo» y mensajes de ánimo 💌 (tabla `escuela_mensaje_docente`, migración 012).
- En el Inicio del niño: «💌 Mensaje de tu profe» y «📋 Tareas de mi profe» con botón «¡Leer!».

## Experiencia de lectura

- **Acierto:** campanita, confeti, búho que salta, tres estrellas y vibración suave.
- **Error:** tono suave de ánimo, «¡Casi! Inténtalo otra vez», cuatro puntos de intento y el aviso de que tras el cuarto intento se explica la respuesta y se avanza. No se puede saltar la pregunta, como pide RF-045.
- **Fin del cuento:** trofeo, confeti y fanfarria.
- **Pantalla:** fondo con degradado, barra de avance con estrellas y portada con esquinas redondeadas. El reto del día también tiene sonido, búho animado y confeti.
- Los sonidos son propios (`presentation/src/main/res/raw/sonido_*.wav`) y respetan el volumen multimedia.

## Base de datos

La migración `009_asistente_lectura.sql` es aditiva y se aplicó solo a `bd_lectura_mod3_test_20261024` (puerto 3314). El flag `ASISTENTE_IA` quedó habilitado en esa base para la exposición. No se consultó ni modificó `bd_lectura`.

## Pendiente

- Recorrer el asistente en el celular: activación familiar → cuento → «Ayúdame a pensar».
- Las estrategias del asistente y los cuentos son de demostración: requieren revisión pedagógica antes de usarse con estudiantes reales.
