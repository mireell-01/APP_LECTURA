# Perfil lector — módulo 4

Implementado el 01/11/2026 y accesible desde «Mi perfil»: cinco habilidades, barras de avance, nivel tras cinco actividades valoradas, necesidades de refuerzo, cuentos completados, ideas pendientes y lecturas recomendadas.

Consulta autenticada: `GET /api/v1/yo/perfil-lector`. Se comparte la renovación de sesión con IAM, se rechazan redirecciones autenticadas y se valida el contrato de cinco habilidades. Al cambiar de cuenta se descarta el estado anterior y sus respuestas tardías. Al volver de una lectura se solicita el avance actualizado.

Validación: 55 pruebas Android aprobadas, incluyendo cuatro nuevas del repositorio de progreso; compilación de APK y lint aprobados. El servidor aprobó 43 pruebas unitarias y 13 grupos integrados de lectura/progreso en una base aislada. APK instalada sin borrar datos. El 01/11/2026 el usuario confirmó que las cinco habilidades y los cuentos terminados aparecen correctamente en su celular.

Las reglas de cálculo y evidencias completas están en `BACKEND_LECTURA/docs/MODULO_4_PERFIL_LECTOR.md`, dentro del workspace del proyecto. Gamificación, diagnóstico y revisión docente continúan como módulos separados.
