# Módulo 3: lectura interactiva en Android

Referencia vigente: [ALCANCE_VIGENTE_LECTOAVENTURA](https://github.com/mireell-01/BACKEND_LECTURA/blob/main/docs/estado-proyecto/ALCANCE_VIGENTE_LECTOAVENTURA.md). Cierre técnico del 26/10/2026: nuevos cuentos segmentados en oraciones, apoyo contextual desde P2, renovación coordinada con lectura y reintento idempotente tras 401. La aceptación manual del Mi Note 10 Pro queda pendiente del usuario; una compilación o instalación no la sustituye.

La pantalla de lectura usa Jetpack Compose y la sesión segura del módulo 1. Al abrir un cuento desde Inicio o Mundos muestra primero una predicción. Después presenta los párrafos y las ilustraciones internas del cuento del módulo 2, y permite avanzar a las actividades guardadas en NestJS.

Las actividades incluyen selección simple o múltiple, evidencia en el texto, ordenar sucesos, escritura breve y defensa de una respuesta. La interfaz muestra pistas, retroalimentación, una explicación después de cuatro intentos incorrectos y un cierre para comparar predicción y reflexión. El servidor guarda cada respuesta confirmada y permite recuperar el progreso. Los textos abiertos quedan pendientes de revisión humana.

## Compilar e instalar

Se requiere JDK 17. En PowerShell desde `APP_LECTURA`:

```powershell
$env:JAVA_HOME = "$PWD\.tools\jdk17\jdk-17.0.20.1+1"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat '-PlecturaApiBaseUrl=http://127.0.0.1:3018/api/v1' :app:assembleDebug
```

Con un teléfono Android conectado por USB y depuración autorizada:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" devices
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:3018 tcp:3018
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" install -r .\app\build\outputs\apk\debug\app-debug.apk
```

El reenvío hace que `127.0.0.1:3018` en el celular llegue al backend de pruebas del computador. MariaDB y ese backend deben permanecer abiertos mientras se lee.

## Prueba manual sugerida

1. Abre la aplicación e inicia sesión con un estudiante que exista en la base de prueba.
2. Entra a Inicio o Mundos, abre un cuento y comprueba que aparece su portada.
3. Guarda una predicción breve. Comprueba que luego aparece el texto hasta el anclaje de la siguiente pregunta, conservando párrafos e ilustraciones; el resto se habilita conforme avanzas.
4. Lee hasta la pregunta que aparece durante el cuento. Responde una vez y comprueba la retroalimentación.
5. Avanza por selección, evidencia, ordenamiento y escritura. En una respuesta de selección, prueba una respuesta incorrecta para ver las pistas progresivas; la explicación aparece al cuarto intento.
6. Cierra y vuelve a abrir el mismo cuento; el servidor debe conservar la última actividad confirmada.
7. Termina la lectura con una reflexión y comprueba el resumen. La opinión escrita indica que quedó guardada para revisión.
8. Revisa Inicio, Mundos, Progreso y Mi perfil para comprobar que las funciones anteriores siguen accesibles.

Una respuesta escrita local que aún no se haya enviado no se sincroniza sin conexión. Para interrumpir la lectura, guarda la respuesta antes de salir.
