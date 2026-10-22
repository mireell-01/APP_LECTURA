# Recorridos de IAM en Android

El nombre de este documento describe los recorridos implementados, no una aceptación al 100 %. Consultar la [matriz vigente de pruebas y pendientes](../../BACKEND_LECTURA/docs/ACEPTACION_MODULO_1.md) antes de pasar al módulo 2. Las ilustraciones del cuento de muestra están integradas; falta revisarlas en el celular tras la actualización.

El primer módulo incorpora registro, verificación/reenvío, recuperación y nueva contraseña desde el acceso adulto. Tras entrar, el panel muestra perfiles y consentimientos propios, creación de perfiles, restablecimiento de PIN, configuración MFA, vinculación del celular para casa y solicitudes de datos.

Los campos secretos no se guardan al restaurar una pantalla. Las sesiones y sus cookies de renovación permanecen en memoria; la vinculación familiar es el único secreto persistido y se cifra mediante Android Keystore. Se conserva la exclusión de copias de seguridad. Al cerrar sesión adulta, la vinculación familiar permanece hasta quitarla explícitamente o vencer en el servidor.

Para leer desde casa: entrar como familiar, registrar una autorización y perfil, pulsar **Vincular este celular para leer en casa**, cerrar la sesión adulta y elegir **Soy estudiante → Leer en casa**. La API valida el contexto antes de mostrar alias y avatares. El PIN se verifica siempre en el servidor.

Para MFA: abrir **Configurar autenticador**, confirmar contraseña, añadir la clave TOTP a una aplicación autenticadora, confirmar seis dígitos y guardar los ocho códigos de recuperación. La sesión anterior queda revocada. El siguiente acceso permite autenticador o código de recuperación.

Para los datos: seleccionar el perfil y solicitar exportación o eliminación con confirmación. **Solicitudes y descargas** muestra el estado real. Una exportación completada ofrece JSON y PDF; los enlaces caducan a las 72 horas. Eliminar suspende el acceso de inmediato y el procesador completa el borrado. Las solicitudes no se muestran como completadas antes de que el servidor las procese.

La configuración y las dependencias para el cierre están en [CIERRE_IAM.md](../../BACKEND_LECTURA/docs/CIERRE_IAM.md). El APK entregable es `LectoAventura_IAM.apk`, compilado para la conexión local por USB. El script de la raíz `INICIAR_LECTURA.ps1 -Instalar` prepara esa conexión e instala la versión cuando el teléfono está autorizado.

No se inició Escuela. Los paneles de aulas, lecturas, diagnóstico y progreso corresponden a los módulos siguientes. El tema mágico, las ilustraciones y el icono existentes se conservan.
