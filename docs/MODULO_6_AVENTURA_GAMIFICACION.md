# Módulo 6: Aventura y gamificación (Android)

Actualizado el 09/11/2026.

La app consulta el mapa personalizado, combina el estado de los mundos y las misiones con el catálogo de lecturas, presenta el pasaporte del estudiante y deja responder el reto diario. Los repositorios autenticados comparten la sesión de IAM sin exponer el token a Compose.

## Verificación y APK

- El 09/11, con JDK 17, `:app:assembleDebug` y `:app:lintDebug` terminaron con `BUILD SUCCESSFUL`; lint reportó 11 advertencias y ningún error. `:application:test` y `:data:testDebugUnitTest` se forzaron y pasaron 55 pruebas en total, sin fallos.
- APK integrado vigente para la exposición: `../../ENTREGA_EXPO_20261103/LectoAventura-expo.apk`.
- SHA-256: `2b753de690c532cf7710276b16810f1410924d06045908369147c163f2ee7064`.
- `ENTREGA_MODULO6_20261102/LectoAventura-aventura-gamificacion.apk` es un checkpoint anterior y no debe sustituir el APK integrado vigente.
- El backend integrado pasó 16 validaciones HTTP de lectura, Familia y Aventura el 03/11/2026; el fixture dejó la misión base con tres cuentos. Las 13 validaciones de Escuela también pasaron en una base aislada. El 04/11 se repitieron `demo:verify-expo-accounts` (incluye el HTTP 409 esperado mientras el diagnóstico siga pendiente), `demo:verify-expo-adventure` y `demo:verify-expo-admin`.
- El 09/11 ADB detectó el Mi Note 10 Pro y se instaló el APK integrado verificado. El perfil activo sigue en el diagnóstico R3 (7/15 respuestas); la respuesta correcta del diagnóstico no suma puntos. El reto diario sigue pendiente y tiene 15 puntos configurados. El reporte «Ítem de integración VOC-2» permitió detectar que una fixture técnica podía quedar asignada; la API corregida la reemplaza por una pregunta con contexto del cuento. La prueba integrada pasó y la app se reinició en el teléfono; falta confirmar visualmente el nuevo reto.
- La base aislada de exposición contiene 15 misiones/cuentos técnicos distintos, tres por mundo, más cinco reglas de insignia etiquetadas como DEMO. El 05/11 pasaron el validador de contenido, la siembra y el verificador actualizado; la comprobación exige tres misiones DEMO por cada mundo y que todas las preguntas sean compatibles con las habilidades de su mundo.
- El 04/11 `test:adventure:badges` se repitió y pasó: no otorga por ubicación, otorga al cumplir criterios y mantiene la idempotencia; la prueba revierte sus fixtures. `npm run check` también pasó tras ajustar el verificador al campo `detail` del error HTTP.
- El reto diario muestra ahora el acierto, los puntos y la retroalimentación incluso cuando la respuesta completa el reto; las respuestas incorrectas muestran «Todavía no» y la explicación disponible. El APK con este cambio se compiló y pasó lint.
- El contenido está marcado explícitamente como sintético y sin validación pedagógica; solo se debe usar en la exposición, no con estudiantes reales. Las propuestas editoriales siguen pendientes de revisión docente.
- MariaDB y la API de exposición están disponibles en el puerto aislado 3314 y `127.0.0.1:3000`; el lanzador confirmó `bd_lectura_mod3_test_20261024` y el datadir de `.diagnostico`. No se consultó ni modificó `bd_lectura`.
- El 09/11 la integración escolar pasó 16 validaciones, incluida la sustitución de un reto pendiente con fixture técnica. La verificación agregada de la base aislada confirmó cero retos pendientes que aún usen los prompts técnicos. El APK no cambió; la corrección está en el backend.
