# Arquitectura de la aplicación Android

Proyecto Android nativo con Kotlin, Jetpack Compose y Clean Architecture. Android nativo es el canal confirmado para este proyecto. Contiene cinco módulos Gradle para mantener las dependencias hacia las capas internas.

## Módulos y dependencias

| Módulo | Tipo | Responsabilidad | Dependencias del proyecto |
| --- | --- | --- | --- |
| domain | Kotlin JVM | Entidades, valores, reglas y contratos de repositorios | Ninguna |
| application | Kotlin JVM | Casos de uso y puertos externos | domain |
| data | Android Library | Repositorios concretos, API, persistencia y mapeadores | domain, application |
| presentation | Android Library | Compose, pantallas, estado y futuros ViewModels | domain, application |
| app | Android Application | Application, Activity, manifest y composición de dependencias | Todas |

`presentation → application → domain` y `data → application/domain`.

`app` actúa como raíz de composición. La UI no depende de `data`. Los módulos JVM no pueden utilizar clases de Android sin incorporar una dependencia explícita prohibida por esta arquitectura. No agregar SDK de Android, Retrofit, Room ni Compose a `domain` o `application`.

## Organización por funcionalidad

Las funcionalidades se agrupan bajo `features/<nombre>` dentro de cada capa. Están preparados `iam`, `escuela`, `biblioteca`, `aventura`, `diagnostico`, `lectura`, `progreso`, `gamificacion`, `familia` y `asistente`.

```text
APP_LECTURA/
  app/
    src/main/kotlin/com/lectoaventura/app/
      MainActivity.kt
      LectoAventuraApplication.kt
      di/
  domain/
    src/main/kotlin/com/lectoaventura/domain/
      features/<funcionalidad>/
        entities/
        valueobjects/
        repositories/
        errors/
      shared/
  application/
    src/main/kotlin/com/lectoaventura/application/
      features/<funcionalidad>/
        usecases/
        ports/
        dto/
      shared/
  data/
    src/main/kotlin/com/lectoaventura/data/
      features/<funcionalidad>/
        repositories/
        remote/dto/
        remote/services/
        local/entities/
        local/dao/
        mappers/
      network/
      storage/
      shared/
  presentation/
    src/main/kotlin/com/lectoaventura/presentation/
      LectoAventuraApp.kt
      features/<funcionalidad>/
        screens/
        viewmodels/
        state/
        components/
      features/inicio/screens/InicioScreen.kt
      theme/
      navigation/
      components/
      shared/
  gradle/
    libs.versions.toml
    wrapper/
  docs/
```

Cada módulo prepara `src/test`; `app` también prepara `src/androidTest`. Los directorios sin implementación utilizan `.gitkeep` para conservarse en Git. La bienvenida permite seleccionar un tipo de acceso y abrir sus formularios. La comprobación de disponibilidad utiliza `ServicioRepository` y `EstadoServicio` en dominio, `ComprobarServicio` en application y `HttpServicioRepository` en data. `MainActivity` compone esas dependencias y ejecuta la petición en un executor fuera del hilo principal.

El acceso adulto declara `AccesoAdultoRepository` y los resultados de sesión en dominio. `EntrarAdulto` valida la entrada antes de invocar el adaptador y `SalirAdulto` coordina el cierre. `HttpAccesoAdultoRepository` implementa el contrato del backend y mantiene el token privado en memoria. `AccesoViewModel`, en presentation, recibe el contrato por una factoría compuesta en app, conserva el estado al rotar y publica los resultados en el hilo principal. La UI no recibe contraseñas desde el servidor ni tokens. La autenticación infantil y los ViewModels de los paneles siguen pendientes.

## Convenciones de implementación

- Repositorios del dominio declaran contratos; `data` implementa esos contratos.
- Los casos de uso coordinan contratos y reglas, sin contexto Android ni referencias a UI.
- La capa `data` transforma DTO HTTP o entidades locales en modelos del dominio mediante mapeadores.
- Los futuros ViewModels reciben casos de uso y exponen estado a Compose; las pantallas no consultan API ni SQL.
- La inyección se compone en `app`, incluida la factoría de `AccesoViewModel`. No se instaló un framework de inyección.
- El cliente no recibe claves de respuesta ni replica la corrección que corresponde al backend.
- Compartir únicamente conceptos realmente comunes en `shared`; mantener las reglas específicas junto a su funcionalidad.

## Integración con el backend

La app consume la API REST del proyecto `BACKEND_LECTURA`. No se conecta directamente a MariaDB ni contiene credenciales de base de datos.

El backend actual proporciona `/api/v1/health`. Para futuras llamadas desde el emulador Android, el host de la computadora es `10.0.2.2`, por lo que la URL prevista es `http://10.0.2.2:3000/api/v1/`. El backend debe escuchar en una interfaz alcanzable desde el emulador; para desarrollo puede configurarse `HOST=0.0.0.0`. En un teléfono físico se utiliza la IP local del equipo o `adb reverse tcp:3000 tcp:3000` con USB.

Se preparó una política HTTP únicamente en debug para `10.0.2.2`, `localhost` y `127.0.0.1`. La variante debug configura `BuildConfig.API_BASE_URL` con `http://10.0.2.2:3000/api/v1`. Release deja la URL vacía hasta confirmar el servidor HTTPS de producción; no se hacen peticiones sin una URL configurada. La autenticación adulta utiliza `POST /auth/login`, reconoce los errores `application/problem+json` y ofrece MFA cuando se requiere. El cierre utiliza `POST /auth/logout` con Bearer y borra siempre el token local. La renovación por cookie del backend todavía no se consume en Android: la sesión requiere login al vencer el access token.

El adaptador de disponibilidad consulta `/health`, aplica tiempos máximos de conexión y lectura de cinco segundos, no sigue redirecciones y limita la respuesta a 4096 bytes. Solo considera disponible una respuesta HTTP 200 con `status=ok` y `service=backend-lectura`. Una comprobación satisfactoria no equivale a una sesión autenticada.

El acceso del estudiante utiliza `AccesoEstudianteRepository`, los casos de uso `BuscarAula` y `EntrarEstudiante`, el adaptador HTTP y un ViewModel independiente del adulto. Consulta el aula, autentica el PIN y confirma la identidad mediante `/auth/me`. El token queda en memoria del adaptador; el estado de presentación recibe únicamente el perfil y la duración. La vigencia se comprueba también al reanudar la actividad. El contrato y la ejecución por USB están en [ACCESO_ESTUDIANTE.md](ACCESO_ESTUDIANTE.md). La propiedad Gradle `lecturaApiBaseUrl` permite configurar el servidor debug.

## IAM integrado

La revisión actual está en [IAM_COMPLETO.md](IAM_COMPLETO.md). El adaptador adulto incorpora `GestionIamRepository`, validado por `GestionarIam`, para registro, recuperación, consentimientos, perfiles, MFA y solicitudes de datos. Las cookies rotativas permanecen privadas en memoria tanto para adultos como estudiantes. La única persistencia de acceso es el dispositivo familiar, cifrado con Android Keystore y excluido de copias. Los ViewModels separan vigencia del token e inactividad; comprueban también el reloj monotónico al reanudar. Esta revisión sustituye la limitación anterior de renovación no implementada.

## Herramientas

- Kotlin 2.3.0 y Compose Compiler de la misma versión.
- Android Gradle Plugin 8.13.2 y Gradle Wrapper 8.13.
- JDK 17 para Gradle y toolchains Kotlin.
- compileSdk y targetSdk 36; minSdk 26 (Android 8.0).
- Compose BOM 2026.02.01 (Compose 1.10.4) y Activity Compose 1.12.4. El BOM anterior 2026.08.00 exigía SDK 37 y AGP 9.1, incompatible con la configuración de SDK 36/AGP 8.13.2; se corrigió durante la compilación real.

Las versiones están fijadas en `gradle/libs.versions.toml`. El wrapper y la distribución tienen checksum de Gradle. Las dependencias se verificaron contra Google Maven y Maven Central.

Referencias oficiales: [compatibilidad de AGP 8.13](https://developer.android.com/build/releases/agp-8-13-0-release-notes), [Compose BOM](https://developer.android.com/develop/ui/compose/bom) y [arquitectura Android](https://developer.android.com/topic/architecture).
