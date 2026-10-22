# Revisión de la aplicación móvil y requisitos

Revisión del 7 de octubre de 2026 de `REQUERIMIENTOS .docx`, la aplicación Android y los módulos del backend. La aplicación contaba con arranque y una pantalla inicial; las capas de negocio y datos no tenían implementación. En la revisión inicial el módulo IAM estaba vacío. En la continuación se encontró implementado en el backend y se utilizaron sus contratos efectivos de autenticación.

## Decisiones para Android

El canal confirmado por el usuario es Android nativo con Kotlin y Compose. Esto reemplaza para este proyecto la propuesta PWA Next.js del Word (ADR-002). El documento original no se modifica. Sus requisitos funcionales sirven como referencia; los mecanismos web, como cookies httpOnly y rutas web, requieren adaptación al cliente Android.

La base existente utiliza MySQL, mientras el Word define PostgreSQL. Esta revisión no migra la base de datos. Antes de integrar el cliente deben acordarse y documentarse los contratos efectivos del backend.

## Cambios realizados

- Pantalla inicial con selección de estudiante, docente o familiar.
- Formularios de correo y contraseña para adultos, con validación de campos y contraseña oculta, conectados a `POST /auth/login`.
- Entrada de código de aula como paso previo del estudiante. No se muestran perfiles ni se pide PIN sin validar el contexto en servidor.
- Regreso mediante botón y botón Atrás de Android, pantallas desplazables y espacio para teclado.
- Las credenciales se envían únicamente al servicio de autenticación; permanecen en memoria y no se guardan con `rememberSaveable` ni se registran. El token permanece privado en el adaptador de datos.
- El servidor decide los roles de la sesión. Solo se presentan las experiencias docente y familiar autorizadas; los paneles de negocio aún están en preparación.
- Código MFA de seis dígitos cuando el servidor lo requiere, mensajes controlados para correo no verificado, credenciales inválidas, errores de red y límite de intentos.
- Cierre mediante `POST /auth/logout`, con borrado local del token incluso si falla la revocación remota. La interfaz distingue ese caso del cierre confirmado.
- ViewModel de acceso conservado al rotar. El token no se persiste al terminar el proceso; al vencer el acceso se pide iniciar sesión de nuevo. La renovación por cookie no está implementada en Android.
- Comprobación real de `/health` mediante contrato de dominio, caso de uso y adaptador HTTP. Se ejecuta fuera del hilo principal, verifica el identificador del servicio y ofrece reintento. Debug configura el host del emulador; release queda sin host hasta definir el servidor de producción.
- Icono adaptativo de lectura y reglas de extracción de datos para mantener la exclusión de copias y transferencias en Android 12 o superior.

Esto implementa el cliente de login adulto y cierre de sesión, prepara el inicio de RF-007 y dirige la sesión adulta por roles recibidos (RF-009). No se declara cumplimiento completo de los RF: faltan renovación, pruebas contra un backend real y aceptación, además de los flujos infantiles y paneles de negocio.

## Actualización: IAM integrado

Se implementaron los recorridos de cuenta, consentimiento, perfiles, MFA, dispositivo familiar, renovación y solicitudes de datos. El estado vigente, sus verificaciones y las dependencias para el cierre están en [IAM_COMPLETO.md](IAM_COMPLETO.md). Pasaron 27 pruebas Android y 28 backend; falta entrega de correo con el proveedor real y aceptación en el celular. Los apartados siguientes conservan la revisión histórica de la primera entrega y no sustituyen ese estado actualizado.

## Actualización anterior: acceso del estudiante

El acceso por aula ya está implementado: código, listado de alias/avatar, PIN y sesión confirmada por el servidor. Se conserva la separación dominio, aplicación, datos y presentación. Consulta [ACCESO_ESTUDIANTE.md](ACCESO_ESTUDIANTE.md) para el alcance actual y las instrucciones de instalación; esta actualización sustituye las referencias anteriores al flujo infantil pendiente.

Pasaron 15 pruebas Android y 22 del backend, incluida la integración con MariaDB en una base temporal. El APK compiló y los análisis lint de app y presentación finalizaron correctamente. El servidor local está disponible; sigue pendiente la instalación y revisión visual de esta versión porque no hay celular conectado. La base principal está vacía: faltan los flujos para crear cuentas, aulas, consentimientos y perfiles reales, además del acceso familiar vinculado.

## Orden de implementación necesario

| Etapa | Requisitos del Word | Trabajo pendiente |
| --- | --- | --- |
| 1 Identidad adulta | RF-001 a RF-004, RF-009 a RF-011 | Login adulto y cierre conectados; pendientes registro, verificación, recuperación, renovación, persistencia segura y aceptación con servidor real |
| 2 Acceso infantil | RF-005 a RF-008, RF-071 | Acceso por aula, alias/avatar y PIN conectado; pendientes administración de consentimientos/perfiles, dispositivo familiar y aceptación en celular |
| 3 Biblioteca | RF-021 a RF-028 | Contenido revisado, versiones, oraciones con ID estable y filtros; API de biblioteca |
| 4 Diagnóstico y aventura | RF-030 a RF-036 | Diagnóstico por edad, pausa/reanudación, mapa de cinco mundos y misiones |
| 5 Lectura | RF-038 a RF-047 | Predicción, actividades, evidencia, justificación, pistas y guardado; corrección en servidor |
| 6 Progreso | RF-052 a RF-061 | Maestría por habilidad, recomendaciones, puntos, pasaporte y reto diario |
| 7 Escuela y familia | RF-014 a RF-018, RF-051, RF-063, RF-064, RF-068, RF-069 | Aulas, asignaciones, revisión docente y panel familiar |

No introducir claves de respuesta en el APK ni sustituir autenticación o consentimiento con simulaciones. La selección en la bienvenida expresa el acceso deseado; el rol autorizado debe provenir del servidor.

## Verificación

Se prepararon JDK 17 portátil, SDK Platform 36, Build Tools 35 y Platform Tools sin cambiar el Java global del equipo. Se corrigió el BOM de Compose a 2026.02.01 para compatibilidad con SDK 36 y AGP 8.13.2.

Pasaron siete pruebas automatizadas: tres del caso de uso y cuatro del adaptador HTTP. Cubren entradas inválidas, conservación de secretos, roles del servidor, formato del login, cierre Bearer, MFA, respuesta incompleta, roles administrativos y eliminación local del token ante un fallo remoto. Las pruebas HTTP utilizan MockWebServer, no un backend real.

`:app:assembleDebug` terminó correctamente y generó `app/build/outputs/apk/debug/app-debug.apk`. La firma debug se verificó con `apksigner`. No hay dispositivo ni emulador disponible para pruebas visuales; el backend local tampoco está encendido. La compilación y las pruebas de contrato no equivalen a aceptación de un flujo con cuentas reales.

`:app:lintDebug` terminó correctamente, sin errores. Quedan ocho avisos: siete sobre versiones más recientes de dependencias y uno sobre el directorio vacío `mipmap-anydpi-v26`. El icono real está en `mipmap-anydpi` y se comprobó su inclusión en el APK. Se mantiene la combinación de dependencias que pasó compilación y pruebas. Se corrigieron la ruta Windows en `local.properties`, el icono ausente y las reglas de extracción de datos.

Ejecutar `rtk proxy .\gradlew.bat :app:assembleDebug` con JDK 17 y SDK Platform 36. Revisar en emulador: selección de los tres accesos, campos vacíos, correo inválido, teclado en pantalla pequeña, contraseña oculta y regreso con botón Atrás. Verificar también rotación, tamaño de fuente aumentado y tema oscuro. La compilación y las pruebas visuales deben registrarse con su resultado real; la revisión estática no las sustituye.
