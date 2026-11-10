# LectoAventura Android

Aplicación móvil con Kotlin, Jetpack Compose y Clean Architecture. Contiene cinco módulos Gradle: `app`, `domain`, `application`, `data` y `presentation`. Están integrados los recorridos de identidad/acceso, biblioteca, lectura interactiva, diagnóstico, familia, perfil/progreso, escuela/docente y aventura/gamificación.

Consultar [la revisión de requisitos](docs/REVISION_REQUISITOS.md) para conocer las diferencias con el Word y el orden de implementación.

## Estado integrado (corte 04/11/2026)

Verificación automatizada vigente: Android `:application:test` 9/9 y `:data:testDebugUnitTest` 46/46; backend `npm run check` y 55/55 pruebas unitarias aprobadas el 04/11. Las integraciones HTTP aisladas registradas el 03/11 cubren lectura/familia/aventura y escuela. La compilación integrada y lint pasaron; lint reportó 11 advertencias y ningún error.

APK de exposición: `../ENTREGA_EXPO_20261103/LectoAventura-expo.apk`; SHA-256 `2b753de690c532cf7710276b16810f1410924d06045908369147c163f2ee7064`. La aventura sintética de exposición está verificada en la base aislada; su contenido es una demo técnica sin validación pedagógica. El 09/11 ADB detectó el Mi Note 10 Pro y se inició la aceptación manual: la cuenta sintética llegó a una pregunta, pero falta confirmar el reintento tras restablecer el túnel USB y revisar mapa/pasaporte. No se consultó ni modificó `bd_lectura`. La verificación de correo con un proveedor real también requiere configurar SMTP.

Android nativo es el canal confirmado. La bienvenida comprueba la disponibilidad del backend mediante `/health`, con reintento y sin bloquear la interfaz. En debug usa el host del emulador `10.0.2.2`; el APK de exposición se compila con el reenvío local de USB y release queda pendiente de configurar. El servidor autoriza los roles y las operaciones de cada cuenta.

El token de acceso vive en memoria y no se almacena en disco. La cookie de renovación se cifra con Android Keystore y puede restaurar la sesión al volver a abrir la app; el servidor controla su vigencia y revocación. Las contraseñas nunca se guardan. Para probar en un teléfono conectado por USB, compilar para `127.0.0.1` y ejecutar `adb reverse tcp:3000 tcp:3000`.

### Preparación automática en Windows

Con `rtk`, `curl.exe` y el SDK de Android disponibles:

```powershell
rtk proxy powershell -NoProfile -File scripts/preparar-compilacion.ps1
```

El script prepara un JDK 17 portátil en `.tools`, verifica su checksum, instala Platform 36 si falta y ejecuta las pruebas de application/data, la compilación debug y Android Lint. Los cambios de `JAVA_HOME` y `PATH` son locales al proceso; no modifican las variables globales del equipo.

## Abrir el proyecto

1. Instalar Android Studio compatible con Android Gradle Plugin 8.13.2.
2. Abrir esta carpeta `APP_LECTURA` como proyecto.
3. Instalar Android SDK Platform 36 y los SDK Build Tools mediante SDK Manager.
4. Configurar un JDK 17 en Settings > Build, Execution, Deployment > Build Tools > Gradle. El mismo JDK debe estar disponible para los toolchains Kotlin.
5. Sincronizar Gradle y seleccionar el módulo `app` para ejecutar en un emulador o dispositivo Android 8.0 o superior.

Android Studio generará `local.properties` con la ubicación del SDK. No guardar este archivo local en Git.

Con SDK instalado y `JAVA_HOME` apuntando a JDK 17, desde esta carpeta:

```powershell
rtk proxy .\gradlew.bat :app:assembleDebug
```

El APK debug se genera en `app/build/outputs/apk/debug/app-debug.apk`.

## Estructura

```text
app/             Arranque Android e inyección de dependencias
domain/          Entidades y contratos, Kotlin independiente de Android
application/     Casos de uso y puertos, Kotlin independiente de Android
data/            Adaptadores de API y persistencia local
presentation/    Pantallas Compose, estado y ViewModels
gradle/          Catálogo de versiones y Gradle Wrapper
docs/            Documentación de arquitectura
```

Cada capa organiza sus paquetes por funcionalidad: identidad, escuela, biblioteca, aventura, diagnóstico, lectura, progreso, gamificación, familia y asistente.

Consultar [docs/ARQUITECTURA.md](docs/ARQUITECTURA.md) para conocer los paquetes, las dependencias permitidas y la integración prevista con el backend.

## Verificación de esta entrega

El JDK 17, SDK Platform 36, Build Tools 35 y Platform Tools están disponibles. La última `:app:assembleDebug` y `:app:lintDebug` terminaron correctamente; lint mantiene 11 avisos y ningún error. El artefacto corresponde al SHA-256 indicado arriba.

El 04/11 se ejecutaron de nuevo las pruebas Android: 9 de `application` y 46 de `data`, sin fallas. El backend pasó `npm run check` y 55 pruebas unitarias. Las pruebas integradas HTTP registradas el 03/11 usaron bases sintéticas aisladas; no equivalen a aceptación en dispositivo.

ADB logra iniciar su daemon con acceso local, pero `adb devices -l` devuelve una lista vacía. La prueba visual del recorrido completo en teléfono continúa pendiente; el detalle está en [la guía de exposición](../GUIA_EXPOSICION_LECTOAVENTURA.md). No modificar la base `bd_lectura` para preparar la demo.

Para repetir el lint:

```powershell
rtk proxy powershell -NoProfile -File scripts/preparar-compilacion.ps1 -Lint
```
