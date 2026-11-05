# Módulo 6: Aventura y gamificación (Android)

Actualizado el 04/11/2026.

La app consulta el mapa personalizado, combina el estado de los mundos y las misiones con el catálogo de lecturas, presenta el pasaporte del estudiante y deja responder el reto diario. Los repositorios autenticados comparten la sesión de IAM sin exponer el token a Compose.

## Verificación y APK

- `:app:assembleDebug` y `:app:lintDebug`: `BUILD SUCCESSFUL` con el JDK 17 y el SDK instalados; lint reportó 11 advertencias y ningún error. `:data:testDebugUnitTest`: 46 pruebas aprobadas.
- APK integrado vigente para la exposición: `../../ENTREGA_EXPO_20261103/LectoAventura-expo.apk`.
- SHA-256: `a5545a907fc0ccbaa72b18c2e33d524fc344fc69f6bbd9dc437942c35651cff9`.
- `ENTREGA_MODULO6_20261102/LectoAventura-aventura-gamificacion.apk` es un checkpoint anterior y no debe sustituir el APK integrado vigente.
- El backend integrado pasó 16 validaciones HTTP de lectura, Familia y Aventura el 03/11/2026; el fixture dejó la misión base con tres cuentos. Las 13 validaciones de Escuela también pasaron en una base aislada. El 04/11 se repitieron `demo:verify-expo-accounts` (incluye el HTTP 409 esperado mientras el diagnóstico siga pendiente), `demo:verify-expo-adventure` y `demo:verify-expo-admin`.
- La aceptación en teléfono sigue pendiente: `adb devices -l` devuelve una lista vacía y Windows no enumera el celular por USB, aunque la depuración está activada. Si el teléfono usa Android 11 o posterior, se puede intentar la depuración inalámbrica en la misma red Wi‑Fi.
- La base aislada de exposición ahora contiene 14 misiones/cuentos técnicos distintos, distribuidos 2/3/3/3/3 entre los cinco mundos, más cinco reglas de insignia etiquetadas como DEMO. `demo:validate-expo-adventure`, `demo:seed-expo-adventure` y `demo:verify-expo-adventure` pasaron; la verificación confirma preguntas compatibles con las habilidades de cada mundo. `test:adventure:badges` también pasó y revierte sus fixtures.
- El 04/11 `test:adventure:badges` se repitió y pasó: no otorga por ubicación, otorga al cumplir criterios y mantiene la idempotencia; la prueba revierte sus fixtures. `npm run check` también pasó tras ajustar el verificador al campo `detail` del error HTTP.
- El reto diario muestra ahora el acierto, los puntos y la retroalimentación incluso cuando la respuesta completa el reto; las respuestas incorrectas muestran «Todavía no» y la explicación disponible. El APK con este cambio se compiló y pasó lint.
- El contenido está marcado explícitamente como sintético y sin validación pedagógica; solo se debe usar en la exposición, no con estudiantes reales. Las propuestas editoriales siguen pendientes de revisión docente.
- MariaDB y la API de exposición están disponibles en el puerto aislado 3314 y `127.0.0.1:3000`; el lanzador confirmó `bd_lectura_mod3_test_20261024` y el datadir de `.diagnostico`. No se consultó ni modificó `bd_lectura`.
