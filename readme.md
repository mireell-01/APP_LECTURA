# LectoAventura Android

Aplicación móvil con Kotlin, Jetpack Compose y Clean Architecture. Contiene cinco módulos Gradle: `app`, `domain`, `application`, `data` y `presentation`. Están integrados los recorridos de identidad/acceso, biblioteca, lectura interactiva, diagnóstico, familia, perfil/progreso, escuela/docente y aventura/gamificación.

Consultar [la revisión de requisitos](docs/REVISION_REQUISITOS.md) para conocer las diferencias con el Word y el orden de implementación.

## Entrega integrada — 10/11/2026

Los siete módulos están implementados e integrados. [El informe de entrega](docs/ENTREGA_20261110.md) detalla pruebas y pendientes. Android aprobó 60 pruebas (9 application, 46 data y 5 presentation), ensamblado y lint: cero errores y 11 advertencias. Backend: 61 pruebas unitarias, 26 E2E IAM e integraciones de lectura, escuela y autoría aprobadas.

APK local: ../ENTREGA_EXPO_20261110/LectoAventura-expo.apk. SHA-256: 680b67cd1ddbbaf2438cfa0c5df48e3ea3a49d21674f783c13002411219f8544. Incluye selección desde toda la respuesta, diagnóstico con preguntas vinculadas al texto y corrección de tarjetas A4. La aceptación final de este APK en el celular y la impresión física quedan pendientes. El entorno es una demostración aislada; la entrega SMTP real y la aprobación pedagógica para estudiantes no están validadas.

Android nativo es el canal confirmado. La bienvenida comprueba la disponibilidad del backend mediante `/health`, con reintento y sin bloquear la interfaz. En debug usa el host del emulador `10.0.2.2`; el APK de exposición se compila con el reenvío local de USB y release queda pendiente de configurar. El servidor autoriza los roles y las operaciones de cada cuenta.

El token de acceso vive en memoria y no se almacena en disco. La cookie de renovación se cifra con Android Keystore y puede restaurar la sesión al volver a abrir la app; el servidor controla su vigencia y revocación. Las contraseñas nunca se guardan. Para probar en un teléfono conectado por USB, compilar para `127.0.0.1` y ejecutar `adb reverse tcp:3000 tcp:3000`.

### Preparación automática en Windows

Con `rtk`, `curl.exe` y el SDK de Android disponibles:

```powershell
rtk proxy powershell -NoProfile -File scripts/preparar-compilacion.ps1
```

El script prepara un JDK 17 portátil en `.tools`, verifica su checksum, instala Platform 36 si falta y ejecuta las pruebas de application/data/presentation, la compilación debug y Android Lint. Los cambios de `JAVA_HOME` y `PATH` son locales al proceso; no modifican las variables globales del equipo.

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

Consulta [resultados, APK y aceptación final](docs/ENTREGA_20261110.md). Para repetir las verificaciones de Android:

```powershell
rtk proxy powershell -NoProfile -File scripts/preparar-compilacion.ps1 -Lint
```

La exposición usa MariaDB aislada en el puerto 3314. No modificar bd_lectura para preparar la demo.
