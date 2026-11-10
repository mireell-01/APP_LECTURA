# Módulo docente y escuela

El inicio ofrece «Acceso docente». El panel usa la sesión adulta y muestra instituciones y aulas, matrícula, perfiles de habilidades, asignación de lecturas publicadas, avance por asignación y revisión de respuestas abiertas con rúbrica.

Crear aulas requiere que el backend devuelva una institución vinculada al docente y su consentimiento institucional vigente. Una cuenta de plataforma con MFA prepara la institución y el vínculo; después el propio docente otorga su consentimiento desde su sesión. La app no inventa esas relaciones.

La APK integrada más reciente compila con `:app:assembleDebug` y pasó `:app:lintDebug`: `../../ENTREGA_EXPO_20261103/LectoAventura-expo.apk` (SHA-256 `2b753de690c532cf7710276b16810f1410924d06045908369147c163f2ee7064`). Usa `127.0.0.1:3000` con el reenvío ADB del iniciador. Los APK de `ENTREGA_MODULO5_20261102_V2` y `ENTREGA_DIAGNOSTICO_20261102` son checkpoints anteriores. ADB detectó el Mi Note 10 Pro el 09/11; aún falta aceptar manualmente los recorridos de escuela/docente en el celular.

La integración del backend completó 13 validaciones HTTP el 03/11/2026, en una base aislada sobre MariaDB del puerto 3314. Incluye administración institucional con MFA, aula, asignación, lectura y revisión docente. Las cuentas usadas son sintéticas de demostración; falta recorrer la app y aceptar la secuencia institucional/docente en el celular.
