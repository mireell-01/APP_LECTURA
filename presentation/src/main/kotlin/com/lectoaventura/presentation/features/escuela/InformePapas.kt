package com.lectoaventura.presentation.features.escuela

import android.content.Context
import android.graphics.BitmapFactory
import com.lectoaventura.presentation.R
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

private val EMOJIS = mapOf("LIT" to "🔎", "INF" to "🕵️", "VOC" to "📖", "CRI" to "💭", "ARG" to "🗣️")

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
        val alto = page.info.pageHeight.toFloat()
        val margen = 32f
        val util = ancho - margen * 2
        val p = Paint(Paint.ANTI_ALIAS_FLAG)

        // Encabezado con degradado de la app y el búho lector.
        p.shader = android.graphics.LinearGradient(margen, 0f, ancho - margen, 0f, PaletaPdf.MORADO, android.graphics.Color.rgb(229, 72, 140),
            android.graphics.Shader.TileMode.CLAMP)
        canvas.drawRoundRect(RectF(margen, margen, ancho - margen, margen + 104f), 18f, 18f, p)
        p.shader = null
        p.color = android.graphics.Color.WHITE; p.alpha = 60
        canvas.drawCircle(ancho - margen - 60f, margen + 52f, 58f, p); p.alpha = 255
        runCatching { BitmapFactory.decodeResource(context.resources, R.drawable.ilu_hero_buho) }.getOrNull()?.let { buho ->
            val lado = 92f
            val altoBuho = lado * buho.height / buho.width.coerceAtLeast(1)
            canvas.drawBitmap(buho, null, RectF(ancho - margen - 14f - lado, margen + 52f - altoBuho / 2f, ancho - margen - 14f, margen + 52f + altoBuho / 2f),
                Paint(Paint.FILTER_BITMAP_FLAG))
        }
        canvas.drawText("Informe de lectura", margen + 20f, margen + 40f, pinturaTexto(android.graphics.Color.WHITE, 24f, negrita = true))
        canvas.drawText("Para la familia de ${alumno.alias}", margen + 20f, margen + 62f, pinturaTexto(android.graphics.Color.WHITE, 13f))
        val fecha = SimpleDateFormat("d 'de' MMMM 'de' yyyy", Locale("es", "PE")).format(Date())
        val pie = pinturaTexto(android.graphics.Color.WHITE, 10f).apply { alpha = 220 }
        textoAjustado(canvas, "LectoAventura · Aula ${aula.ifBlank { "—" }} · $fecha", margen + 20f, margen + 84f, util - 150f, pie)
        var y = margen + 130f

        // Niño con su avatar y una frase de ánimo.
        dibujarAvatar(canvas, alumno.avatarCodigo, margen + 30f, y + 26f, 28f)
        canvas.drawText(alumno.alias, margen + 72f, y + 22f, pinturaTexto(PaletaPdf.TINTA, 20f, negrita = true))
        canvas.drawText("¡Cada cuento es una nueva aventura! Gracias por leer con tu hijo o hija.", margen + 72f, y + 40f,
            pinturaTexto(PaletaPdf.SUAVE, 10.5f))
        y += 72f

        // Tres cuadros de resumen.
        val terminados = detalle.sesiones.count { it.estado == "FINALIZADA" }
        val tasas = detalle.sesiones.mapNotNull { it.tasaAciertoSinPista }
        val cuadros = listOf(
            Triple("📚", "$terminados", "cuentos terminados") to PaletaPdf.MENTA,
            Triple("🎯", if (tasas.isEmpty()) "—" else "${tasas.average().toInt()} %", "aciertos sin pistas") to PaletaPdf.CIELO,
            Triple("📖", "${detalle.sesiones.size}", "lecturas empezadas") to PaletaPdf.ORO_CLARO,
        )
        val anchoCuadro = (util - 20f) / 3f
        cuadros.forEachIndexed { k, (datos, fondo) ->
            val x = margen + k * (anchoCuadro + 10f)
            p.color = fondo
            canvas.drawRoundRect(RectF(x, y, x + anchoCuadro, y + 58f), 14f, 14f, p)
            EmojiPdf.dibujar(canvas, datos.first, x + 24f, y + 29f, 26f)
            canvas.drawText(datos.second, x + 46f, y + 30f, pinturaTexto(PaletaPdf.TINTA, 20f, negrita = true))
            textoAjustado(canvas, datos.third, x + 46f, y + 45f, anchoCuadro - 52f, pinturaTexto(PaletaPdf.SUAVE, 9.5f))
        }
        y += 84f

        // Lecturas recientes.
        titulo(canvas, "🗓️", "Lecturas recientes", y); y += 14f
        val recientes = detalle.sesiones.take(5)
        if (recientes.isEmpty()) { canvas.drawText("Todavía no tiene lecturas. ¡Pronto empezará su aventura!", margen, y + 12f, pinturaTexto(PaletaPdf.SUAVE, 11f)); y += 22f }
        recientes.forEach { s ->
            val terminado = s.estado == "FINALIZADA"
            p.color = if (terminado) PaletaPdf.MENTA else PaletaPdf.MORADO_CLARO
            canvas.drawRoundRect(RectF(margen, y, ancho - margen, y + 20f), 10f, 10f, p)
            EmojiPdf.dibujar(canvas, if (terminado) "✅" else "📖", margen + 12f, y + 10f, 12f)
            val estado = if (terminado) "terminado" else "en curso"
            val pEstado = pinturaTexto(if (terminado) PaletaPdf.VERDE else PaletaPdf.MORADO, 9.5f, negrita = true)
            canvas.drawText(estado, ancho - margen - 10f - pEstado.measureText(estado), y + 14f, pEstado)
            textoAjustado(canvas, tituloVisible(s.titulo), margen + 24f, y + 14f, util - 110f, pinturaTexto(PaletaPdf.TINTA, 10.5f))
            y += 24f
        }
        y += 14f

        // Habilidades con color por nivel.
        titulo(canvas, "🧠", "Sus cinco habilidades lectoras", y); y += 16f
        listOf("LIT", "INF", "VOC", "CRI", "ARG").forEach { codigo ->
            val h = alumno.habilidades.firstOrNull { it.codigo == codigo }
            val (fondo, fuerte) = coloresNivelPdf(h?.nivel)
            EmojiPdf.dibujar(canvas, EMOJIS[codigo] ?: "⭐", margen + 8f, y + 6f, 13f)
            canvas.drawText(NOMBRES[codigo] ?: codigo, margen + 20f, y + 10f, pinturaTexto(PaletaPdf.TINTA, 11f, negrita = true))
            val etiqueta = nivelEnPalabras(h?.nivel)
            val pEtiqueta = pinturaTexto(fuerte, 9.5f, negrita = true)
            val anchoEtiqueta = pEtiqueta.measureText(etiqueta) + 16f
            p.color = fondo
            canvas.drawRoundRect(RectF(ancho - margen - anchoEtiqueta, y - 1f, ancho - margen, y + 14f), 8f, 8f, p)
            canvas.drawText(etiqueta, ancho - margen - anchoEtiqueta + 8f, y + 10f, pEtiqueta)
            y += 18f
            p.color = android.graphics.Color.rgb(237, 233, 247)
            canvas.drawRoundRect(RectF(margen, y, ancho - margen, y + 8f), 4f, 4f, p)
            val valor = ((h?.valor ?: 0.0) / 100).coerceIn(0.0, 1.0).toFloat()
            p.color = fuerte
            if (valor > 0f) canvas.drawRoundRect(RectF(margen, y, margen + util * valor, y + 8f), 4f, 4f, p)
            y += 18f
        }
        y += 8f

        // Ideas para casa: las dos habilidades que más necesitan apoyo, en un recuadro amarillo.
        val reforzar = alumno.habilidades.sortedWith(compareByDescending<com.lectoaventura.domain.features.progreso.HabilidadLector> { it.aReforzar }
            .thenBy { it.valor }).map { it.codigo }.ifEmpty { listOf("LIT", "INF") }.take(2)
        val texto = pinturaTexto(PaletaPdf.TINTA, 10.5f)
        val layouts = reforzar.map { codigo ->
            val idea = "${NOMBRES[codigo]}: ${IDEAS_EN_CASA[codigo].orEmpty()}"
            android.text.StaticLayout.Builder.obtain(idea, 0, idea.length, texto, (util - 44f).toInt()).setLineSpacing(2f, 1f).build()
        }
        val altoCaja = 34f + layouts.sumOf { it.height + 8 }
        p.color = PaletaPdf.ORO_CLARO
        canvas.drawRoundRect(RectF(margen, y, ancho - margen, y + altoCaja), 16f, 16f, p)
        p.style = Paint.Style.STROKE; p.strokeWidth = 1.5f; p.color = PaletaPdf.ORO
        canvas.drawRoundRect(RectF(margen, y, ancho - margen, y + altoCaja), 16f, 16f, p); p.style = Paint.Style.FILL
        EmojiPdf.dibujar(canvas, "🏠", margen + 20f, y + 18f, 16f)
        canvas.drawText("Ideas para acompañar en casa", margen + 34f, y + 22f, pinturaTexto(PaletaPdf.TINTA, 12.5f, negrita = true))
        var yIdea = y + 32f
        layouts.forEach { layout ->
            EmojiPdf.dibujar(canvas, "💡", margen + 20f, yIdea + 7f, 11f)
            canvas.save(); canvas.translate(margen + 34f, yIdea); layout.draw(canvas); canvas.restore()
            yIdea += layout.height + 8f
        }

        // Pie: privacidad.
        textoCentrado(canvas, "Informe preparado por la docente en LectoAventura. Solo incluye el alias del estudiante, sin datos personales.",
            ancho / 2f, alto - margen + 6f, pinturaTexto(PaletaPdf.SUAVE, 8.5f))
    }

    /** Título de sección con su dibujito. */
    private fun titulo(canvas: android.graphics.Canvas, emoji: String, texto: String, y: Float) {
        EmojiPdf.dibujar(canvas, emoji, 32f + 8f, y - 4f, 14f)
        canvas.drawText(texto, 32f + 20f, y, pinturaTexto(PaletaPdf.TINTA, 13f, negrita = true))
    }
}
