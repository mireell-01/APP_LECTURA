# Acceso del estudiante y camino de lectura

La aplicación abre directamente los perfiles familiares vinculados a este celular y muestra un flujo de dos pasos: selección de alias/avatar y PIN de cuatro números. Ya no solicita código de aula a estudiantes. Los perfiles se consultan en el servidor; no se crean perfiles ni credenciales ficticios.

## Comportamiento

- Solo aparecen perfiles familiares activos y autorizados asociados al dispositivo.
- El acceso escolar por aula se conserva en el backend, pero la aplicación móvil ya no pide un código de aula.
- El PIN se oculta, se limpia al enviar y no se guarda en el estado restaurable. El servidor decide el acceso y el bloqueo de intentos.
- Al entrar se consulta `/auth/me` con el token para confirmar la identidad. El inicio muestra el alias y el avatar del estudiante.
- El token de acceso permanece solo en memoria y nunca se expone a Compose. El token de renovación se cifra con AES-GCM y una clave no exportable de Android Keystore; al iniciar la app, el cliente pide al backend una renovación rotativa antes de restaurar el acceso. No se almacena la contraseña. Cerrar sesión revoca la sesión y borra el token cifrado local incluso si falla la conexión.
- Si el teléfono estuvo apagado demasiado tiempo, el servidor rechazará el token vencido y la app pedirá iniciar sesión. Si no hay conexión al abrir, el token cifrado se conserva para volver a comprobarlo al regresar la conexión, pero no se reutiliza un token de acceso vencido.
- La sesión local respeta el tiempo de inactividad y el token del contexto familiar. Al volver del reposo se comprueba el tiempo transcurrido.
- La portada conserva la ilustración del búho y la tarjeta «Bosque de las Palabras» de la referencia del usuario; el camino de lectura aparece debajo. Las actividades y el progreso real pertenecen a módulos posteriores; el camino no registra lecturas ni concede logros ficticios.

Para habilitar el acceso infantil, un familiar inicia sesión en el mismo celular, vincula el dispositivo desde **Mi cuenta** y cierra su sesión. Después el botón de estudiante encuentra los perfiles autorizados automáticamente.

## Contrato HTTP

`POST /api/v1/auth/estudiante/aula` con `{"codigoAula":"ABC234"}` devuelve:

```json
{
  "nombre": "Nombre del aula",
  "perfiles": [{"id": "UUID", "alias": "Alias", "avatarCodigo": "BUHO"}]
}
```

El código de ejemplo no es un aula creada en la base principal. El endpoint no devuelve fechas de nacimiento, responsables, PIN, hashes ni tokens. Usa `Cache-Control: no-store` y un límite de veinte solicitudes por minuto por IP. Un código inexistente o aula archivada devuelve 404.

`POST /auth/estudiante/login` conserva el contrato existente con `codigoAula`, `estudianteId` y `pin`. El cliente reconoce 401, 423 y 429. El servidor vuelve a comprobar contexto, matrícula, consentimiento y PIN. El cliente confirma el perfil con `GET /auth/me` y cierra con `POST /auth/logout`.

## Uso local en el celular

El APK `../../LectoAventura_Acceso_Estudiante.apk` se compila con:

```powershell
rtk proxy .\gradlew.bat :app:assembleDebug -PlecturaApiBaseUrl=http://127.0.0.1:3000/api/v1
```

Requiere JDK 17. La URL predeterminada de compilación sigue siendo la del emulador; release no recibe un servidor HTTP de desarrollo.

Desde la carpeta LECTURA:

```powershell
rtk proxy powershell -NoProfile -ExecutionPolicy Bypass -File .\INICIAR_LECTURA.ps1 -Instalar
```

El script inicia la base MariaDB existente de XAMPP en el puerto 3307 cuando no está ejecutándose, inicia el backend en 127.0.0.1:3000 y conecta el celular autorizado con `adb reverse`. No modifica la configuración global de MySQL/Laragon ni crea cuentas, aulas o consentimientos. Si hay varios dispositivos se debe indicar `-Dispositivo NUMERO_DE_SERIE`. Sin `-Instalar`, enlaza el teléfono y abre la app ya instalada.

Se usa 3307 para evitar el conflicto observado entre MySQL de Laragon y MariaDB de XAMPP en 3306. El cambio de puerto se aplica únicamente a los procesos iniciados por el script. Si MariaDB ya corre en otro puerto, usar `-PuertoBD PUERTO`.

El servidor depende de esta computadora y del USB. Para funcionar fuera de este entorno hará falta publicar un backend HTTPS. La base principal está vacía; el siguiente módulo debe permitir crear cuentas docentes, aulas, consentimientos y perfiles reales.

## Verificación

- Android: 15 pruebas de casos de uso y contratos HTTP (8 nuevas del estudiante y 7 previas del adulto).
- APK debug generado correctamente; análisis lint de app y presentación completados.
- Backend: 22 pruebas aprobadas (18 HTTP con persistencia real en una base temporal, 4 unitarias).
- Se verificaron aula vacía/inexistente, normalización de código, perfil ajeno, matrícula retirada, aula archivada, consentimiento revocado, bloqueo de PIN, identidad devuelta por `/me`, límites de respuesta, redirecciones y cierre de sesión.
- Las pruebas HTTP usaron `TEST_DB_PORT=3307`. Sus datos no se insertan en `bd_lectura`.
- Pendiente la revisión visual e instalación de esta versión en el celular cuando esté conectado.
