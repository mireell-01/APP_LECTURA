# Modulo docente y escuela

El inicio de estudiante ofrece "Acceso docente". El panel usa la sesion adulta y muestra instituciones/aulas, matricula, perfiles de habilidades, asignacion de lecturas publicadas, avance por asignacion y revision de respuestas abiertas con rubrica.

Crear aulas requiere que el backend devuelva una institucion vinculada al docente y su consentimiento institucional vigente. Una cuenta de plataforma con MFA prepara la institucion y el vinculo; despues el propio docente otorga su consentimiento desde su sesion. La app no inventa esas relaciones.

La APK integrada más reciente compila con `:app:assembleDebug` y pasó `:app:lintDebug` (11 advertencias, ningún error): `../../ENTREGA_EXPO_20261103/LectoAventura-expo.apk` (SHA-256 `a5576830aa995338ea6eb0a61c03e45ee5ca66807fd9eb64108060b46dea0931`). Usa `127.0.0.1:3000` con el reenvío ADB del iniciador. Los APK de `ENTREGA_MODULO5_20261102_V2` y `ENTREGA_DIAGNOSTICO_20261102` son checkpoints anteriores. Falta aceptación manual en un celular: ADB y Windows no detectan actualmente un teléfono Android/MTP.

La integración del backend completó 13 validaciones HTTP el 03/11/2026, en una base aislada sobre MariaDB del puerto 3314. Incluye administración institucional con MFA, aula, asignación, lectura y revisión docente. Las cuentas usadas son fixtures de prueba; para aceptar la exposición todavía hace falta recorrer la app con cuentas reales de administrador y docente.
