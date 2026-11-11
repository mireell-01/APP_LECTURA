# Recorridos de IAM en Android

El nombre de este documento describe los recorridos implementados, no una aceptación al 100 %. Consultar la [matriz vigente de pruebas y pendientes](../../BACKEND_LECTURA/docs/ACEPTACION_MODULO_1.md) para el estado de identidad y acceso. Las ilustraciones del cuento de muestra están integradas; falta revisarlas en el celular tras la actualización. Los módulos 2–6 se documentan por separado y ya cuentan con implementaciones; cada uno conserva sus propias pruebas y aceptación manual pendiente.

El primer módulo incorpora registro, verificación/reenvío, recuperación y nueva contraseña desde el acceso adulto. Tras entrar, el panel muestra perfiles y consentimientos propios, creación de perfiles, restablecimiento de PIN, configuración MFA, vinculación del celular para casa y solicitudes de datos.

Los campos secretos no se guardan al restaurar una pantalla. El token de acceso permanece en memoria; la cookie de renovación de las sesiones adulta y estudiante se cifra con una clave no exportable de Android Keystore y puede restaurar la sesión al abrir la app. El servidor controla su vigencia y revocación. La vinculación familiar se cifra por separado con Android Keystore y permanece hasta quitarla explícitamente o vencer en el servidor. Se conserva la exclusión de copias de seguridad.

Para leer desde casa: entrar como familiar, registrar una autorización y perfil, pulsar **Vincular este celular para leer en casa**, cerrar la sesión adulta y elegir **Soy estudiante → Leer en casa**. La API valida el contexto antes de mostrar alias y avatares. El PIN se verifica siempre en el servidor.

Para MFA: abrir **Configurar autenticador**, confirmar contraseña, añadir la clave TOTP a una aplicación autenticadora, confirmar seis dígitos y guardar los ocho códigos de recuperación. La sesión anterior queda revocada. El siguiente acceso permite autenticador o código de recuperación.

Para los datos: seleccionar el perfil y solicitar exportación o eliminación con confirmación. **Solicitudes y descargas** muestra el estado real. Una exportación completada ofrece JSON y PDF; los enlaces caducan a las 72 horas. Eliminar suspende el acceso de inmediato y el procesador completa el borrado. Las solicitudes no se muestran como completadas antes de que el servidor las procese.

La configuración y las dependencias para el cierre están en [CIERRE_IAM.md](../../BACKEND_LECTURA/docs/CIERRE_IAM.md). El APK entregable es `LectoAventura_IAM.apk`, compilado para la conexión local por USB. El script de la raíz `INICIAR_LECTURA.ps1 -Instalar` prepara esa conexión e instala la versión cuando el teléfono está autorizado.

La nota histórica sobre Escuela y los paneles pendientes describía la primera etapa del proyecto. El estado actual de esos recorridos está en las fichas de Biblioteca, Diagnóstico, Familia/Progreso, Perfil lector, Escuela y Aventura. La aceptación completa de la app todavía requiere probarlos en el celular.
