# LectoAventura Android

Aplicación móvil con Kotlin, Jetpack Compose y Clean Architecture. Contiene cinco módulos Gradle: `app`, `domain`, `application`, `data` y `presentation`. Incluye selección de estudiante, docente o familiar y login adulto conectado al backend, con validación, MFA cuando corresponde y cierre de sesión. El acceso infantil, los paneles y la renovación de sesión están pendientes.

Consultar [la revisión de requisitos](docs/REVISION_REQUISITOS.md) para conocer las diferencias con el Word y el orden de implementación.

Android nativo es el canal confirmado. La bienvenida comprueba la disponibilidad del backend mediante `/health`, con reintento y sin bloquear la interfaz. En debug usa el host del emulador `10.0.2.2`; en release el host permanece pendiente de configuración. Login y logout utilizan `/auth/login` y `/auth/logout`. Las cuentas deben existir y tener correo verificado en el backend.

La sesión vive en memoria y sobrevive a la rotación, pero requiere volver a entrar tras reiniciar el proceso o vencer el token. No se almacenan contraseñas ni tokens en disco. Para probar en un teléfono conectado por USB, configurar el host de debug a `127.0.0.1` y ejecutar `adb reverse tcp:3000 tcp:3000`.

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
presentation/    Pantallas Compose, estado y futuros ViewModels
gradle/          Catálogo de versiones y Gradle Wrapper
docs/            Documentación de arquitectura
```

Cada capa organiza sus paquetes por funcionalidad: identidad, escuela, biblioteca, aventura, diagnóstico, lectura, progreso, gamificación, familia y asistente.

Consultar [docs/ARQUITECTURA.md](docs/ARQUITECTURA.md) para conocer los paquetes, las dependencias permitidas y la integración prevista con el backend.

## Verificación de esta entrega

Se prepararon JDK 17 portátil, SDK Platform 36, Build Tools 35 y Platform Tools. Se corrigió la incompatibilidad del BOM de Compose usando 2026.02.01, compatible con SDK 36 y AGP 8.13.2.

Pasaron siete pruebas: tres de los casos de uso de acceso y cuatro del adaptador HTTP con servidor local de prueba. `:app:assembleDebug` generó `app/build/outputs/apk/debug/app-debug.apk` y `apksigner verify` confirmó su firma debug. No hay emulador ni dispositivo conectado para comprobar visualmente la interfaz. El backend local no está encendido: el acceso con una cuenta real requiere una prueba posterior.

Android Lint terminó sin errores; quedan siete avisos de versiones más recientes de dependencias y uno sobre un directorio de recursos vacío. Para repetir esa revisión:

```powershell
rtk proxy powershell -NoProfile -File scripts/preparar-compilacion.ps1 -Lint
```
