# Nuevo diseño de LectoAventura

Referencia del usuario: `../../NUEVO_DISEÑO.png` (863 × 1822).
Icono del usuario: `../../LOGO_MAGICO.png` (1254 × 1254).

## Recursos integrados

- `presentation/src/main/res/drawable-nodpi/magic_reference.png`: copia intacta de la referencia. `MagicArtwork.kt` dibuja únicamente sus regiones ilustradas (avatar, estrella, bosque, castillo e iconos). Los textos, botones y navegación son componentes Compose, no una captura de pantalla interactiva.
- `presentation/src/main/res/drawable-nodpi/magic_hummingbird.png`: ilustración generada con la herramienta integrada ImageGen, usando la nueva referencia. Se guarda dentro del proyecto y no depende de archivos de la caché.
- `app/src/main/res/drawable-nodpi/logo_magico.png`: copia intacta del logo del usuario. El icono adaptativo de Android usa esta imagen como fondo; la máscara del dispositivo determina su forma exterior.
- `presentation/src/main/res/font/nunito.ttf`: Nunito variable, del repositorio oficial https://github.com/googlefonts/nunito; licencia SIL OFL en `Nunito-OFL.txt`.

## Prompt de la ilustración

Herramienta: ImageGen integrada (sin CLI/API externa).

Use case: precise-object-edit. Asset type: Android reading app mission-card background illustration. Input image is a UI reference. Extract and recreate ONLY the landscape and golden hummingbird illustration from the large middle mission card (the card reading El misterio del colibrí dorado). Output one landscape 3:2 illustration, no UI, no lettering, no text, no badges, no button, no borders. Preserve the reference's adorable glossy 3D children's illustration style, the large smiling golden hummingbird with orange wings and purple wing accents on the RIGHT third, turquoise sky and puffy white clouds, distant lavender mountains, lush jungle foliage and pink flowers at bottom corners, golden path at bottom. Keep the LEFT two thirds predominantly very pale sky/white clouds with clean negative space for dark app text that will be rendered separately in code. Bird should occupy rightmost 35%, from 15% to 78% of height. Soft vibrant cheerful sunlight, polished rounded forms. Fill canvas edge to edge, no surrounding screenshot, no interface elements.

## Datos y navegación

El diseño reemplaza la portada verde anterior. Inicio, Mundos, Progreso y Mi perfil son secciones navegables. Comenzar y los accesos del perfil conservan los formularios existentes. El nombre Mateo, las 320 estrellas, el nivel 4 y el progreso de ejemplo de la referencia no se atribuyen a un usuario real; las métricas se presentan sin datos hasta conectar el perfil de estudiante. No se implementa autenticación local ni se simulan lecturas completadas.

## Validación

- Java 17: `:app:assembleDebug :app:lintDebug :presentation:lintDebug` finalizó correctamente.
- Presentación: sin incidencias de lint. Aplicación: cero errores; once advertencias (versiones de dependencias/SDK, carpeta vacía antigua y dos recursos antiguos sin uso).
- La copia de LOGO_MAGICO coincide por SHA-256 con el original del usuario.
- APK entregable: `../../LectoAventura_Nuevo_Diseno.apk`.
- Instalado correctamente en el Mi Note 10 Pro mediante `adb install -r`. Inicio de MainActivity confirmado y portada revisada visualmente en el teléfono. Captura: `../../VISTA_NUEVO_DISENO.png`. El intento previo de emulación sin aceleración fue cerrado.
