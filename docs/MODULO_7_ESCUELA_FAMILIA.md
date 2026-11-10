# Módulo 7: Escuela y familia

Estado al 05/11/2026: implementación Android y backend compilada y validada automáticamente. El celular no se usa en esta etapa por decisión del usuario; su aceptación manual queda pendiente.

## Recorridos implementados en el código

- El panel docente muestra el nivel CNEB por habilidad, permite abrir el historial individual de hasta 20 sesiones y presenta respuestas, pistas, evidencias seleccionadas y aciertos sin pistas.
- El docente puede asignar una lectura publicada o una misión a estudiantes seleccionados. Las misiones activas aparecen en el mapa infantil con la etiqueta «Misión del docente» y permiten abrir sus cuentos asignados aunque el mundo esté bloqueado por el avance normal; las lecturas asignadas se identifican en las recomendaciones del perfil lector.
- La matrícula manual e importación CSV crean credenciales de estudiante. El CSV admite hasta 60 filas, informa cada fila rechazada y requiere `alias,anioNacimiento,mesNacimiento,avatarCodigo`. El aula conserva el límite actual de 45 estudiantes activos.
- Las tarjetas se preparan para imprimir en A4, ocho por página. Los PIN generados por la importación permanecen en memoria de la app y se muestran en el documento de impresión; la app ofrece descartar las tarjetas. El historial de asignación no contiene los PIN.
- La cuenta familiar consulta únicamente perfiles activos vinculados que conservan consentimiento parental vigente. Muestra cuentos terminados, cinco habilidades, tiempo estimado de lectura de los últimos siete días y una idea práctica para cada habilidad marcada para refuerzo.
- La consulta de perfiles de aula y familia se cambió a consultas por lote para evitar repetir la carga del perfil completo por cada estudiante.

## Validación automática y aceptación pendiente

- Gradle `test :app:assembleDebug :app:lintDebug` terminó con `BUILD SUCCESSFUL`; generó [app-debug.apk](../app/build/outputs/apk/debug/app-debug.apk). Se habilitó `android.useAndroidX=true` en `gradle.properties`.
- La tarea `test` pasó. El módulo `data` tiene pruebas ejecutadas; `app`, `domain` y `presentation` informan `NO-SOURCE` para sus pruebas unitarias.
- La integración backend de aula pasó 16 validaciones y midió p95 de 29,3 ms con 40 estudiantes. La integración de lectura/familia pasó 16 validaciones y midió p95 de 77,82 ms con 60 respuestas.
- El tiempo familiar es una estimación basada en el intervalo entre abrir y terminar cada cuento, con un máximo de una hora por sesión. Puede incluir pausas; no representa tiempo activo exacto.
- Falta recorrer los flujos docente y familiar con cuentas de exposición y confirmar en una impresión que la hoja A4 coloca todas las tarjetas correctamente. La integración CSV ya comprobó 39 filas válidas y una inválida.
- Falta aceptación visual y funcional en el celular. Esa prueba se realizará después, cuando el usuario tenga un cable disponible.

## Recorrido de aceptación

1. Iniciar sesión con una cuenta docente vinculada a institución y consentimiento vigentes; crear un aula y matricular un estudiante.
2. Importar un CSV con filas válidas e inválidas; revisar el informe y abrir el documento A4 para comprobar los PIN y el corte de ocho tarjetas por página.
3. Asignar una lectura y una misión; iniciar sesión como estudiante y confirmar las etiquetas de asignación.
4. Responder actividades, valorar una respuesta abierta con la rúbrica y revisar el historial individual, las pistas y la evidencia.
5. Entrar con una cuenta familiar vinculada y comprobar el acceso solo a sus perfiles, el tiempo estimado y las ideas de acompañamiento.
6. Medir p95 con un aula de 40 estudiantes y revisar el resultado junto con la aceptación manual.
