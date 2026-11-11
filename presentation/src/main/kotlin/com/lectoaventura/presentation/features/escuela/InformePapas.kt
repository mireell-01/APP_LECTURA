package com.lectoaventura.presentation.features.escuela

import android.content.Context
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.pdf.PrintedPdfDocument
import android.text.TextPaint
import android.text.TextUtils
import com.lectoaventura.domain.features.escuela.DetalleEstudianteDocente
import com.lectoaventura.domain.features.escuela.EstudianteAula
import com.lectoaventura.presentation.components.tituloVisible
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Ideas sencillas para acompañar en casa cada habilidad lectora. */
private val IDEAS_EN_CASA = mapOf(
    "LIT" to "Después de leer juntos, pregúntenle «¿quién?, ¿qué pasó?, ¿dónde?» y pídanle que busque la respuesta en el texto.",
    "INF" to "Pregunten «¿por qué crees que pasó eso?» o «¿cómo se sentía el personaje?»: lo que no está escrito también se descubre.",
    "VOC" to "Cuando aparezca una palabra nueva, adivinen su significado por la oración y luego úsenla en una frase propia.",
    "CRI" to "Pregúntenle qué le pareció el cuento y si haría lo mismo que el personaje. Toda opinión vale si la explica.",
    "ARG" to "Pídanle que diga «yo pienso que… porque…» y que muestre en el texto la parte que lo demuestra.",
)

private val NOMBRES = mapOf("LIT" to "Encontrar información", "INF" to "Deducir lo que no se dice", "VOC" to "Entender palabras",
    "CRI" to "Dar su opinión", "ARG" to "Explicar sus razones")

private fun nivelEnPalabras(nivel: String?) = when (nivel) {
    "C" -> "En inicio"; "B" -> "En proceso"; "A" -> "Logrado"; "AD" -> "Destacado"; else -> "Aún sin datos"
}

/**
 * Informe de una página para los papás: alias del estudiante (sin datos personales), cuentos terminados,
 * lecturas recientes, sus cinco habilidades y dos ideas para acompañar en casa.
 */
internal class InformePapasPrintAdapter(
    private val context: Context,
    private val alumno: EstudianteAula,
    private val detalle: DetalleEstudianteDocente,
    private val aula: String,
) : PrintDocumentAdapter() {
    private var attributes: PrintAttributes? = null

    override fun onLayout(oldAttributes: PrintAttributes?, newAttributes: PrintAttributes?, cancellationSignal: CancellationSignal,
                          callback: LayoutResultCallback, extras: Bundle?) {
        if (cancellationSignal.isCanceled) { callback.onLayoutCancelled(); return }
        if (newAttributes == null) { callback.onLayoutFailed("No se pudo preparar el tamaño de página."); return }
        attributes = newAttributes
        callback.onLayoutFinished(PrintDocumentInfo.Builder("informe-lectura-${alumno.alias.lowercase().replace(' ', '-')}.pdf")
            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).setPageCount(1).build(), oldAttributes != newAttributes)
    }

    override fun onWrite(pages: Array<out PageRange>, destination: ParcelFileDescriptor, cancellationSignal: CancellationSignal,
                         callback: WriteResultCallback) {
        val current = attributes ?: run { callback.onWriteFailed("Vuelve a preparar la impresión."); return }
        val document = PrintedPdfDocument(context, current)
        try {
            val page = document.startPage(1)
            try { dibujar(page) } finally { document.finishPage(page) }
            FileOutputStream(destination.fileDescriptor).use { document.writeTo(it) }
            callback.onWriteFinished(arrayOf(PageRange(0, 0)))
        } catch (error: Exception) {
            callback.onWriteFailed(error.message ?: "No se pudo generar el informe.")
        } finally {
            document.close()
        }
    }

    private fun dibujar(page: android.graphics.pdf.PdfDocument.Page) {
        val canvas = page.canvas
        val ancho = page.info.pageWidth.toFloat()
        val margen = 36f
        val util = ancho - margen * 2
        val morado = android.graphics.Color.rgb(100, 40, 245)
        val tinta = android.graphics.Color.rgb(33, 9, 81)
        val suave = android.graphics.Color.rgb(110, 95, 150)
        val texto = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = tinta; textSize = 11f; typeface = Typeface.create("sans-serif", Typeface.NORMAL) }
        val negrita = TextPaint(texto).apply { typeface = Typeface.create("sans-serif", Typeface.BOLD) }
        val relleno = Paint(Paint.ANTI_ALIAS_FLAG)

        // Encabezado morado.
        relleno.color = morado
        canvas.drawRoundRect(RectF(margen, margen, ancho - margen, margen + 78f), 14f, 14f, relleno)
        negrita.color = android.graphics.Color.WHITE; negrita.textSize = 20f
        canvas.drawText("Informe de lectura para la familia", margen + 18f, margen + 32f, negrita)
        texto.color = android.graphics.Color.WHITE; texto.textSize = 11f
        val fecha = SimpleDateFormat("dd/MM/yyyy", Locale("es", "PE")).format(Date())
        canvas.drawText("LectoAventura · Aula ${aula.ifBlank { "—" }} · $fecha", margen + 18f, margen + 54f, texto)
        var y = margen + 112f

        // Estudiante y resumen.
        negrita.color = tinta; negrita.textSize = 18f
        canvas.drawText(alumno.alias, margen, y, negrita); y += 22f
        val terminados = detalle.sesiones.count { it.estado == "FINALIZADA" }
        val tasas = detalle.sesiones.mapNotNull { it.tasaAciertoSinPista }
        texto.color = suave; texto.textSize = 11f
        canvas.drawText("Cuentos terminados: $terminados   ·   Aciertos sin pistas: ${if (tasas.isEmpty()) "—" else "${tasas.average().toInt()} %"}",
            margen, y, texto); y += 26f

        // Lecturas recientes.
        negrita.textSize = 13f
        canvas.drawText("Lecturas recientes", margen, y, negrita); y += 18f
        texto.color = tinta
        val recientes = detalle.sesiones.take(5)
        if (recientes.isEmpty()) { canvas.drawText("Todavía no tiene lecturas.", margen, y, texto); y += 16f }
        recientes.forEach { s ->
            val linea = "• ${tituloVisible(s.titulo)} (${if (s.estado == "FINALIZADA") "terminado" else "en curso"})"
            canvas.drawText(TextUtils.ellipsize(linea, texto, util, TextUtils.TruncateAt.END).toString(), margen, y, texto); y += 16f
        }
        y += 14f

        // Habilidades con barra de avance.
        canvas.drawText("Sus cinco habilidades lectoras", margen, y, negrita); y += 20f
        listOf("LIT", "INF", "VOC", "CRI", "ARG").forEach { codigo ->
            val h = alumno.habilidades.firstOrNull { it.codigo == codigo }
            texto.color = tinta
            canvas.drawText(NOMBRES[codigo] ?: codigo, margen, y, texto)
            texto.color = suave
            val etiqueta = nivelEnPalabras(h?.nivel)
            canvas.drawText(etiqueta, ancho - margen - texto.measureText(etiqueta), y, texto)
            y += 7f
            relleno.color = android.graphics.Color.rgb(231, 225, 245)
            canvas.drawRoundRect(RectF(margen, y, ancho - margen, y + 8f), 4f, 4f, relleno)
            val valor = ((h?.valor ?: 0.0) / 100).coerceIn(0.0, 1.0).toFloat()
            relleno.color = android.graphics.Color.rgb(43, 194, 122)
            if (valor > 0f) canvas.drawRoundRect(RectF(margen, y, margen + util * valor, y + 8f), 4f, 4f, relleno)
            y += 24f
        }
        y += 6f

        // Ideas para casa: las dos habilidades que más necesitan apoyo.
        canvas.drawText("Ideas para acompañar en casa", margen, y, negrita); y += 18f
        val reforzar = alumno.habilidades.sortedWith(compareByDescending<com.lectoaventura.domain.features.progreso.HabilidadLector> { it.aReforzar }
            .thenBy { it.valor }).map { it.codigo }.ifEmpty { listOf("LIT", "INF") }.take(2)
        texto.color = tinta
        reforzar.forEach { codigo ->
            val idea = "• ${NOMBRES[codigo]}: ${IDEAS_EN_CASA[codigo].orEmpty()}"
            val layout = android.text.StaticLayout.Builder.obtain(idea, 0, idea.length, texto, util.toInt()).setLineSpacing(2f, 1f).build()
            canvas.save(); canvas.translate(margen, y - 10f); layout.draw(canvas); canvas.restore()
            y += layout.height + 10f
        }

        // Pie: privacidad.
        texto.color = suave; texto.textSize = 9f
        canvas.drawText("Informe generado por la docente en LectoAventura. Solo incluye el alias del estudiante, sin datos personales.",
            margen, page.info.pageHeight - margen, texto)
    }
}
