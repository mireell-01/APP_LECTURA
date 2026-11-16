# Guía para explicar LectoAventura

La presentación tiene 21 diapositivas (https://claude.ai/artifact/NLZMHiakiqdiSQ9TG5RWLp), y cada una trae en sus notas de orador lo que conviene decir. Esta guía añade el orden y los tiempos, la demostración paso a paso, las preguntas probables del profesor con respuestas y un plan B por si algo falla.

## 1. Antes de empezar (15 minutos antes)

1. Conecta el celular por cable, desbloquéalo y acepta la depuración USB.
2. En PowerShell, dentro de la carpeta `LECTURA`, ejecuta `INICIAR_LECTURA.ps1 -Instalar`. Instala la última versión, enciende el servidor y abre la app.
3. Abre la app y comprueba que entras con la cuenta de estudiante de exposición (`expo_lector`). Las contraseñas están en `.diagnostico/credenciales-demo-20261103.local.md`. No las muestres en pantalla.
4. Sube el volumen multimedia: los sonidos de acierto y la lectura en voz alta lo usan.
5. Deja abierta la presentación en la portada.

## 2. Orden y tiempos sugeridos (unos 15 minutos)

| Parte | Diapositivas | Tiempo |
| --- | --- | --- |
| Problema y propuesta | 1 a 3 | 2 min |
| Usuarios y cómo entra cada niño | 4 y 5 | 1 min |
| Se adapta al niño: prueba inicial, Inicio, mundos y lectura | 6 a 9 | 3 min |
| Valores, ilustraciones y progreso con la liga | 10 a 12 | 2 min |
| Panel docente y asistente | 13 y 14 | 2 min |
| Arquitectura, módulos, seguridad y calidad | 15 a 18 | 2 min |
| Después del mundo 5 y próximos pasos | 19 y 20 | 1 min |
| Demostración y preguntas | 21 | 3 min o más |

## 3. La idea en una frase (apréndetela)

> «LectoAventura es una app Android que convierte la lectura en una aventura: el niño lee cuentos con preguntas antes, durante y después, recibe pistas cuando se equivoca, avanza por cinco mundos según sus habilidades, y su docente ve en qué necesita ayuda.»

## 4. Demostración paso a paso (unos 5 minutos)

1. **Entrar:** la pantalla de inicio cabe completa sin bajar: el selector «🧒 Estudiante | 🍎 Docente», el usuario, la contraseña, el botón «¡Entrar a leer!» y, lado a lado, «🏫 Código de mi aula» y «✨ Soy nuevo». Los botones son de estilo juego: se hunden al tocarlos.
2. **Inicio:** arriba la racha, los cuentos y los puntos; luego el «🎯 Reto del día» (tarjeta naranja con barra de avance), el «💛 Valor del día» (cambia cada día: amistad, honestidad, respeto…) y el camino de los mundos. Si el niño ya hizo el reto inicial, también aparece «✨ Elegido para tu nivel».
3. **Mundos:** abre el Mundo 1 · Explorador. Muestra el estado, la barra de avance y los cuentos con su ilustración.
4. **Lectura:** abre «La libreta del huerto».
   - Escribe la predicción o dícta la con «🎤 Dictar».
   - Toca «🔊 Escuchar el cuento».
   - En la pregunta, **responde mal a propósito**: aparece «¡Casi!», la pista numerada y los puntos de intento.
   - Responde bien: campanita, confeti y búho que salta.
   - En la portada se ve «💛 Hoy aprendemos: 🌱 Responsabilidad». Al terminar aparece «🌟 El mensaje del cuento»: la moraleja y una pregunta «💭 Para pensar» que une la historia con la vida del niño.
5. **Asistente:** toca «🦉 Ayúdame a pensar» y escribe «dime la respuesta». Muestra que orienta, pero no responde. El asistente solo se muestra si la plataforma lo habilita **y** un adulto responsable lo activa para ese niño; para `expo_lector` ya está activo. En el colegio, la docente lo activa para toda su aula. Si no está activo, la lectura muestra «🦉 Tu asistente de lectura aparece cuando tu docente lo activa».
6. **Progreso:** nivel lector con escudo, rachas, insignias, reto del día y las cinco habilidades a color.
7. **Mi perfil:** cambia el avatar.
8. **Biblioteca:** en Mundos toca «📚 Ver todos los cuentos». Cada tarjeta muestra la portada, el tipo de texto (📖 Cuento, 📰 Noticia, 🎵 Poema…), el valor que enseña (💛 Amistad) y el reto en estrellas. Los filtros «🎂 Para mi edad» y «⭐ Nivel de reto» dicen cuántos cuentos hay, y los vacíos no se pueden elegir.
9. **Si hay tiempo:** entra como docente (aula, liga, respuesta abierta y «✨ Sugerir un comentario»).

### Si el profesor pide crear una cuenta nueva en vivo

- **Estudiante nuevo:** en la pantalla de inicio, «✨ Soy nuevo · Crear mi cuenta» → usuario, contraseña (el ojo 👁 permite verla) y edad.
- **Reto del día:** está en Inicio, justo debajo del saludo. Muestra qué habilidad se practica y los +15 puntos, la portada del cuento con las primeras oraciones («Seguir leyendo» muestra el resto y «Escuchar esta parte» lo lee en voz alta), la pregunta con opciones grandes y, al acertar, el búho, confeti y «Volver al inicio».
- **Docente:** «Crear una cuenta» también funciona. La app entra sola y explica que, para proteger a los niños, el administrador debe vincular a la docente con su colegio. Pasos completos:
  1. **Administrador (en la laptop):** abre `http://127.0.0.1:3000/api/v1/administracion/escuela` en el navegador. Entra con la cuenta de administración de `.diagnostico/credenciales-admin-expo-20261103.local.json`. El código MFA de 6 dígitos se obtiene en PowerShell con `.\CODIGO_ADMIN.ps1` desde la carpeta `LECTURA` (o `npm run demo:admin-code` dentro de `BACKEND_LECTURA`). Cambia cada 30 segundos. En «Vincular docente» elige a la docente nueva y la institución.
  2. **Docente (en el celular):** toca «Comprobar de nuevo», marca la casilla, toca «Registrar autorización» y crea su aula (nombre y grado). Luego matricula a sus niños: con «➕» uno por uno (alias, año, mes y avatar; el PIN se crea solo) o con «📄 CSV» escribiendo varios ahí mismo, un niño por línea («Luna, 2018, 4, búho»). Al terminar toca «📤 Terminar y exportar PIN» y obtiene un PDF con las tarjetas.
  3. **Niño:** en la pantalla de inicio toca «🏫 Entrar con el código de mi aula», escribe el código de 6 caracteres de su tarjeta, elige su avatar y escribe su PIN.
  Para la demo es más rápido entrar con la cuenta `docente-expo`, que ya está vinculada.

## 5. Preguntas probables del profesor y cómo responder

**¿Por qué Android nativo y no una página web?**
El alcance vigente lo decidió así: Kotlin y Jetpack Compose dan una app fluida en tablets y celulares, con almacenamiento seguro de la sesión (Android Keystore). El backend expone una API REST, así que una versión web podría usar el mismo servidor.

**¿Qué arquitectura usaste?**
En Android, arquitectura limpia en cuatro capas: dominio (modelos y reglas), aplicación (casos de uso), datos (repositorios HTTP) y presentación (pantallas y ViewModels). En el servidor, un monolito modular en NestJS con un módulo por contexto: identidad, escuela, contenido, aventura, diagnóstico, lectura, progreso, gamificación, asistente y administración.

**¿Cómo evitas que el niño vea la respuesta correcta?**
La corrección se hace en el servidor: el celular envía la respuesta y recibe solo si es correcta y la pista. La clave nunca viaja a la app.

**¿Qué pasa si el niño se equivoca?**
No puede saltarse la pregunta. Recibe la pista 1, luego la 2 y la 3; en el cuarto intento ve la explicación y sigue. Así el error se convierte en aprendizaje (RF-045). Las pistas usadas reducen un poco el puntaje del ítem.

**¿El asistente usa inteligencia artificial?**
Es un asistente por reglas, sin servicios externos. Se eligió así para no enviar datos de niños a terceros y para garantizar que nunca dé la respuesta. Un filtro revisa cada mensaje antes de mostrarlo, y se probó con más de 300 intentos de engañarlo sin ninguna fuga. La arquitectura permite conectar un modelo externo más adelante.

**¿Cómo protegen los datos de los niños?**
Con consentimiento del adulto responsable, contraseñas con hash, sesión cifrada que vence por inactividad, roles validados en el servidor, MFA para la administración, auditoría y un asistente que borra nombres, teléfonos y correos.

**¿Qué es el nivel CNEB?**
Es la escala del Currículo Nacional de Educación Básica del Perú. Con cinco actividades valoradas en una habilidad, la app estima el nivel del niño en ella.

**¿Cuáles son las cinco habilidades?**
Literal (encontrar información), inferencial (deducir lo que no se dice), vocabulario, crítica (opinar) y argumentación (justificar).

**¿Cómo probaste la aplicación?**
Con pruebas automatizadas: 69 unitarias en el servidor, 66 en Android, 26 de extremo a extremo de identidad y 42 verificaciones de integración sobre una base de datos aislada. Medí rendimiento: corregir una respuesta tarda menos de 300 ms en el 95 % de los casos.

**¿Qué es una «base aislada»?**
Una copia de la base de datos solo para pruebas y demostración. Los scripts verifican su nombre, puerto y carpeta antes de escribir, para nunca tocar los datos reales.

**¿Cómo se agregan cuentos nuevos?**
Con el módulo editorial: un editor crea el cuento con sus preguntas, pistas e imágenes, y un revisor distinto lo publica. Un cuento publicado no se modifica: se crea una versión nueva, y las respuestas anteriores se conservan.

**¿Por qué no añadiste más cuentos? ¿Solo hay 19?**
«La app no depende de una cantidad fija de cuentos: los cuentos son datos, no código. Para la demostración cargué 19 cuentos completos (15 en los cinco mundos, tres por mundo, y 4 de la biblioteca), cada uno con cuatro párrafos, ilustración propia y seis actividades antes, durante y después de leer. Preferí pocos cuentos bien hechos, con preguntas por habilidad y pistas, antes que muchos sin revisar. Agregar uno no requiere programar: el editor lo carga en el módulo editorial (borrador), un revisor distinto lo aprueba y se publica sin reinstalar la app. Como son menores de edad, el contenido real debe pasar por revisión pedagógica de docentes; por eso los cuentos actuales están marcados como contenido de demostración.»

**¿Qué pasa cuando un niño termina de leer todos los cuentos?**
«No se queda sin nada que hacer. Al completar los cinco mundos, la app lo felicita con “¡Completaste los 5 mundos!” y le ofrece tres caminos: releer sus cuentos favoritos (cada lectura nueva suma estrellas y mejora su nivel en las habilidades), jugar el reto del día, que cada día le da una pregunta nueva de la habilidad en la que va más bajo, y esperar los cuentos nuevos que publique el equipo editorial o que le asigne su docente. Su docente ve en el aula qué habilidades necesita reforzar.»

**¿Y si la docente crea un aula por error?**
Puede archivarla desde la app («🗄️ Archivar esta aula»). El aula queda de solo lectura, desaparece de su lista, ya no admite matrículas ni entradas con su código, y queda registrado en la auditoría.

**¿Qué falta?**
Publicar el servidor en la nube con HTTPS, conectar el correo real, la revisión pedagógica del contenido, las historias ramificadas y el modo sin conexión (versiones posteriores) y una prueba de uso con niños.

**¿Por qué una docente no puede crear aulas apenas se registra?**
Porque un aula da acceso a datos de niños. Cualquiera puede registrarse como docente, pero solo un administrador verificado (con MFA) la vincula con su institución, y la docente debe registrar la autorización institucional. Así nadie se hace pasar por docente para ver a los estudiantes.

**¿Por qué solo hay estudiante y docente?**
Para que la app sea más simple: el niño lee y la docente acompaña a su aula. El niño entra con su propia cuenta (usuario y contraseña) o, en el colegio, con el código de su aula y su PIN. La docente es el adulto responsable en el colegio: registra la autorización institucional, ve el avance de cada niño y activa el asistente. El servidor todavía conserva el módulo de familia, desactivado en la app, por si se necesita más adelante.

**¿Cómo se ordenan los cuentos por edad y dificultad?**
Cada mundo sube un nivel: Mundos 1 y 2 para 6–7 años (dificultad 1 y 2), Mundo 3 para 8–9 años (dificultad 3) y Mundos 4 y 5 para 10–12 años (dificultad 4 y 5). En los cuentos de 6–7 años, la justificación de «defiende tu respuesta» se elige entre opciones en lugar de escribirse.

**¿Cómo agrega la docente a sus estudiantes?**
Hay tres formas. 1) **Uno por uno:** escribe el alias, el año y el mes de nacimiento y elige el avatar; el PIN se crea solo y seguro. 2) **Varios con CSV:** escribe o pega la lista ahí mismo, un niño por línea, o abre un archivo; la app muestra cuántos están listos y, si una fila tiene un error, dice cuál y por qué. 3) **Niños con cuenta propia:** piden unirse con el código del aula y la docente los acepta. Al final exporta un PDF con las tarjetas: código del aula y PIN de cada niño. Si un niño pierde su tarjeta, en 👧 Estudiantes toca «🪪 Tarjetas con PIN», elige a uno o a todos y crea tarjetas nuevas; las anteriores dejan de servir.

**¿Qué significan AD, A, B y C en la tarjeta de cada niño?**
Son los niveles del CNEB: AD Destacado, A Logrado, B En proceso y C En inicio. Hay un cuadrito por cada habilidad lectora: 🔎 Literal, 🕵️ Inferir, 📖 Vocabulario, 💭 Crítica y 🗣️ Opinar. En 👧 Estudiantes, «ℹ️ ¿Qué significan AD, A, B y C?» lo explica.

**¿La app se adapta al nivel de cada niño?**
Sí, en tres pasos. 1) **Reto inicial:** la primera vez, el niño responde preguntas cortas de las cinco habilidades y ve su punto de partida (🌱 En inicio, 🌿 En proceso, 🌳 Logrado o 🏆 Destacado). 2) **El cuento elegido para su nivel:** en Inicio aparece «✨ Elegido para tu nivel», un cuento de la dificultad adecuada que practica su habilidad más baja. 3) **Preguntas según su nivel:** en los cuentos largos (hasta 20 preguntas), cada niño recibe 8, con las tres etapas de la lectura (antes, durante y después), una respuesta escrita para la docente y 3 preguntas de la habilidad que más le cuesta. Así dos niños que leen el mismo cuento practican cosas distintas. El nivel se actualiza con cada respuesta.

**¿Quién hizo las ilustraciones?**
Son propias de LectoAventura, dibujadas con código en un mismo estilo de libro infantil. Cada portada muestra a los personajes del cuento en su momento clave (por ejemplo, Eva y Leo bajo el techo del quiosco mientras llueve), con niños de distintos tonos de piel. Se regeneran con `scripts/arte/render-portadas.ps1` y se publican con `npm run demo:aplicar-portadas`.

**¿Por qué la biblioteca no muestra la temática técnica ni la edad en cada cuento?**
Porque la tarjeta es para el niño. Palabras como «Conclusiones sustentadas» son para la docente, y la edad en cada cuento puede hacer sentir mal a un niño que lee textos de otra edad. Por eso la tarjeta muestra lo que motiva: el tipo de texto, el valor y el reto en estrellas. La edad queda solo como filtro.

**¿Qué PDF exporta la app?**
Las tarjetas de acceso: 8 por hoja A4, cada una con el avatar del niño en su color, «¡Hola, nombre!», el código del aula, el PIN en cuatro casillas grandes y los tres pasos para entrar, con una línea punteada para recortar. También el informe para los papás: el búho, tres cuadros de resumen, las lecturas recientes, las cinco habilidades con color por nivel e ideas para acompañar en casa.

**¿Cómo sabe la docente a quién acompañar?**
En 👧 Estudiantes aparecen «😴 Sin leer esta semana», con los niños que no leyeron en 7 días, y «🎯 Necesitan apoyo», con los que están en C en alguna habilidad y un botón «📚 Asignar» que los deja marcados en Tareas. Cada niño muestra cuándo leyó por última vez y tiene un botón 💌 para enviarle un mensaje de ánimo.

**¿El niño ve lo que le pide la docente?**
Sí. En su Inicio aparece «💌 Mensaje de tu profe» (lo cierra con «❤️ Gracias») y «📋 Tareas de mi profe» con la fecha límite y un botón «¡Leer!» que abre el cuento. La docente, al tocar una tarea activa, ve quién ya terminó (✅) y quién falta (⏳).

**¿Puede asignar una lectura solo a algunos niños?**
Sí. En 📚 Tareas elige «👥 Toda el aula» o «☑️ Elegir» y marca a los niños que quiera, por ejemplo a quienes necesitan reforzar inferencias.

**¿Y si el niño ya tiene su cuenta? ¿Cómo lo agrega la docente?**
La docente no lo busca por nombre, porque así vería a niños que no son suyos. El niño, desde su cuenta, va a **Mi perfil → «🏫 Unirme a mi aula»** y escribe el código que le dio su docente. A ella le aparece «🙋 Quieren unirse a tu aula» con ✅ Aceptar o ❌ Rechazar. Al aceptarlo, entra con **su misma cuenta y todo su avance**, sin cuentas repetidas. Un niño solo puede estar en un aula por año escolar.

**¿Cómo ven los papás el avance de su hijo?**
La docente toca **«📄 Informe papás»** en la tarjeta del niño y obtiene un PDF de una página: cuentos terminados, lecturas recientes, sus cinco habilidades con el nivel en palabras e ideas para acompañarlo en casa. Solo lleva el alias del niño.

**¿La aplicación enseña valores?**
Sí. Cada uno de los 19 cuentos tiene un valor (amistad, honestidad, responsabilidad, solidaridad, perseverancia, respeto, cuidado de la naturaleza…). En la portada se anuncia el valor y, al terminar, el niño lee la moraleja y una pregunta para pensar en su propia vida, por ejemplo «¿Qué tarea cumples tú cada semana para ayudar en casa?». La moraleja se muestra solo al final para que el niño primero descubra el mensaje leyendo. Además, en Inicio hay un «Valor del día» distinto cada día, que la familia o la docente pueden conversar con el niño. Esto se relaciona con el enfoque de desarrollo personal y ciudadanía del CNEB.

**¿Los niños compiten entre ellos?**
Solo dentro de su aula, en la «🏆 Liga de mi aula» de Progreso: los compañeros aparecen en orden según los puntos de la semana, con alias y avatar, y la liga empieza de nuevo cada lunes, así todos tienen otra oportunidad. Por seguridad infantil, nunca se compara a un niño con desconocidos ni se muestran datos personales: solo el alias, el avatar y los puntos.

## 6. Palabras técnicas, explicadas fácil

- **API REST:** la «puerta» por la que la app pide y envía datos al servidor.
- **JWT:** un pase digital de corta duración que demuestra quién eres en cada petición.
- **MFA:** segundo factor de seguridad; además de la contraseña, un código temporal.
- **Idempotencia:** si una respuesta se envía dos veces por mala conexión, se guarda una sola vez.
- **p95:** el 95 % de las peticiones tarda menos que ese valor.
- **Migración:** un archivo que cambia la estructura de la base de datos de forma ordenada.

## 7. Plan B si algo falla

- **«No se pudo conectar»:** revisa el cable, vuelve a ejecutar `INICIAR_LECTURA.ps1` y toca «Reintentar».
- **No se escucha la voz:** el celular necesita la voz en español instalada. Sigue con la demo y explica la función.
- **El dictado no aparece:** el celular necesita el servicio de voz de Google. Escribe la respuesta.
- **La app falla del todo:** sigue con las diapositivas 6 a 14, que muestran todo el recorrido. Habla con calma: lo importante es explicar cómo funciona.

## 8. Recomendaciones finales

- Habla del problema antes que de la tecnología.
- Sé honesta con los límites: muestra que conoces el estado real del proyecto.
- No inventes cifras: en la diapositiva 2 hay un espacio para un dato de la ECE o PISA con su fuente.
- Completa tu nombre, curso y docente en la portada.
