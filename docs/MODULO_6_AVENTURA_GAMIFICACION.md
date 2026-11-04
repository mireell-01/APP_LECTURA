# Módulo 6: Aventura y gamificación (Android)

Actualizado el 03/11/2026.

La app consulta el mapa personalizado, combina el estado de los mundos y las misiones con el catálogo de lecturas, presenta el pasaporte del estudiante y deja responder el reto diario. Los repositorios autenticados comparten la sesión de IAM sin exponer el token a Compose.

## Verificación y APK

- `:app:assembleDebug` y `:app:lintDebug`: `BUILD SUCCESSFUL` con el JDK 17 y el SDK instalados; lint reportó 11 advertencias y ningún error. `:data:testDebugUnitTest`: 46 pruebas aprobadas.
- APK integrado vigente para la exposición: `../../ENTREGA_EXPO_20261103/LectoAventura-expo.apk`.
- SHA-256: `ca72b095bd025812174b00cf70597b22ab0ddd0bea8f7085b2c90899427d611c`.
- `ENTREGA_MODULO6_20261102/LectoAventura-aventura-gamificacion.apk` es un checkpoint anterior y no debe sustituir el APK integrado vigente.
- El backend integrado pasó 16 validaciones HTTP de lectura, Familia y Aventura el 03/11/2026; el fixture dejó la misión de ejemplo con tres cuentos. Las 13 validaciones de Escuela también pasaron en una base aislada.
- La aceptación en teléfono sigue pendiente: `adb devices -l` volvió a mostrar la lista vacía después de activar la depuración USB. Windows reportó “Dispositivo desconocido”, pero la consulta actual de dispositivos USB no obtuvo su ID; falta el dato de hardware para identificar el controlador.
- La copia de exposición mantiene una misión técnica en M1, ninguna en M2–M5 y ninguna insignia activa. Se prepararon `npm run demo:seed-expo-adventure` y `npm run demo:verify-expo-adventure`: cargan y comprueban 14 cuentos/misiones distintos y cinco insignias etiquetados como DEMO, solo si la API confirma la base, puerto y datadir aislados. `npm run demo:validate-expo-adventure` pasó la validación estructural local de 14 historias únicas, habilidades compatibles y pistas que no repiten la respuesta. Las propuestas pedagógicas siguen sin aprobación y el contenido demo no se debe usar con estudiantes reales.
- Aún no se ejecutaron esos comandos: las herramientas de esta sesión reciben `EACCES` al conectar con la instancia local de MariaDB, aunque se confirmó que el proceso 28716 usa el `my.ini` y el puerto 3314 de la copia aislada. `INICIAR_LECTURA.ps1` se ajustó para detectar un listener existente y validar su destino antes de intentar arrancar otra instancia con el mismo datadir.
