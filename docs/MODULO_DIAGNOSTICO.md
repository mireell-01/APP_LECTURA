# Diagnóstico inicial

Al iniciar sesión de estudiante, la app recupera o inicia el reto inicial. El flujo permite elegir opciones, comprobar cada respuesta y ver una señal inmediata de correcto/incorrecto con la explicación modelada, pausar y reanudar, y consultar al final los cinco resultados por habilidad. La clave permanece en el servidor. Si falta el banco validado, la app explica que el reto no está disponible y conserva las respuestas de una sesión pausada.

La pantalla y el adaptador Android compilan con `:app:assembleDebug`. Para probar el recorrido completo falta cargar el banco aprobado: la API exige 10 ítems equilibrados en R1 o 15 en R2/R3.
