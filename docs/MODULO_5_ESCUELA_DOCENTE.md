# Módulo docente y escuela

El inicio ofrece «Acceso docente». El panel usa la sesión adulta y muestra instituciones y aulas, matrícula, perfiles de habilidades, asignación de lecturas publicadas, avance por asignación y revisión de respuestas abiertas con rúbrica.

Crear aulas requiere que el backend devuelva una institución vinculada al docente y su consentimiento institucional vigente. Una cuenta de plataforma con MFA prepara la institución y el vínculo; después el propio docente otorga su consentimiento desde su sesión. La app no inventa esas relaciones.

La APK integrada más reciente compila con `:app:assembleDebug` y pasó `:app:lintDebug` (11 advertencias, ningún error): `../../ENTREGA_EXPO_20261103/LectoAventura-expo.apk` (SHA-256 `ca72b095bd025812174b00cf70597b22ab0ddd0bea8f7085b2c90899427d611c`). Usa `127.0.0.1:3000` con el reenvío ADB del iniciador. Los APK de `ENTREGA_MODULO5_20261102_V2` y `ENTREGA_DIAGNOSTICO_20261102` son checkpoints anteriores. ADB inicia, pero `adb devices -l` devuelve una lista vacía y Windows muestra «Dispositivo desconocido»; por eso falta la aceptación manual en celular.

La integración del backend completó 13 validaciones HTTP el 03/11/2026, en una base aislada sobre MariaDB del puerto 3314. Incluye administración institucional con MFA, aula, asignación, lectura y revisión docente. Las cuentas usadas son sintéticas de demostración; falta recorrer la app y aceptar la secuencia institucional/docente en el celular.
