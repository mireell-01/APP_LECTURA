package com.lectoaventura.presentation.features.escuela

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import com.lectoaventura.presentation.features.iam.screens.avatarEstudiante

/** Paleta de LectoAventura para los PDF (los mismos colores de la app). */
internal object PaletaPdf {
    val MORADO = android.graphics.Color.rgb(100, 40, 245)
    val MORADO_CLARO = android.graphics.Color.rgb(241, 234, 255)
    val TINTA = android.graphics.Color.rgb(33, 9, 81)
    val SUAVE = android.graphics.Color.rgb(110, 95, 150)
    val ORO = android.graphics.Color.rgb(255, 212, 71)
    val ORO_CLARO = android.graphics.Color.rgb(255, 246, 214)
    val ROSA = android.graphics.Color.rgb(255, 143, 184)
    val MENTA = android.graphics.Color.rgb(223, 248, 232)
    val CIELO = android.graphics.Color.rgb(220, 238, 255)
    val VERDE = android.graphics.Color.rgb(7, 132, 75)
}

/** Color claro y color fuerte de cada avatar: cada niño reconoce su tarjeta por el color. */
internal fun coloresAvatar(codigo: String): Pair<Int, Int> = when {
    codigo.contains("ZORRO") -> android.graphics.Color.rgb(255, 226, 204) to android.graphics.Color.rgb(244, 123, 32)
    codigo.contains("CONEJO") -> android.graphics.Color.rgb(255, 227, 241) to android.graphics.Color.rgb(229, 72, 107)
    codigo.contains("OSO") -> android.graphics.Color.rgb(255, 241, 201) to android.graphics.Color.rgb(196, 132, 0)
    codigo.contains("GATO") -> android.graphics.Color.rgb(223, 248, 232) to android.graphics.Color.rgb(18, 163, 107)
    codigo.contains("COLIBRI") -> android.graphics.Color.rgb(220, 238, 255) to android.graphics.Color.rgb(28, 100, 216)
    else -> android.graphics.Color.rgb(237, 228, 255) to PaletaPdf.MORADO
}

/** Fondo y texto de cada nivel CNEB, iguales a los del panel docente. */
internal fun coloresNivelPdf(nivel: String?): Pair<Int, Int> = when (nivel) {
    "C" -> android.graphics.Color.rgb(255, 225, 225) to android.graphics.Color.rgb(180, 35, 24)
    "B" -> android.graphics.Color.rgb(255, 241, 201) to android.graphics.Color.rgb(154, 103, 0)
    "A" -> android.graphics.Color.rgb(223, 248, 232) to android.graphics.Color.rgb(7, 132, 75)
    "AD" -> android.graphics.Color.rgb(237, 228, 255) to android.graphics.Color.rgb(91, 46, 234)
    else -> android.graphics.Color.rgb(241, 239, 246) to android.graphics.Color.rgb(138, 132, 163)
}

/**
 * Los emojis se dibujan primero en una imagen y luego se pegan en el PDF:
 * así salen a color en cualquier visor o impresora.
 */
internal object EmojiPdf {
    private val cache = HashMap<String, Bitmap>()
    private fun imagen(emoji: String): Bitmap = cache.getOrPut(emoji) {
        val lado = 128
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 104f; textAlign = Paint.Align.CENTER }
        Bitmap.createBitmap(lado, lado, Bitmap.Config.ARGB_8888).also { bmp ->
            val c = Canvas(bmp)
            val fm = paint.fontMetrics
            c.drawText(emoji, lado / 2f, lado / 2f - (fm.ascent + fm.descent) / 2f, paint)
        }
    }

    /** Dibuja el emoji centrado en (cx, cy) con el tamaño indicado. */
    fun dibujar(canvas: Canvas, emoji: String, cx: Float, cy: Float, tamano: Float) {
        val mitad = tamano / 2f
        canvas.drawBitmap(imagen(emoji), null, RectF(cx - mitad, cy - mitad, cx + mitad, cy + mitad), Paint(Paint.FILTER_BITMAP_FLAG))
    }
}

/** Avatar del niño: círculo de su color con borde y su animalito. */
internal fun dibujarAvatar(canvas: Canvas, codigo: String, cx: Float, cy: Float, radio: Float) {
    val (claro, fuerte) = coloresAvatar(codigo)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    p.color = claro; canvas.drawCircle(cx, cy, radio, p)
    p.style = Paint.Style.STROKE; p.strokeWidth = radio * 0.09f; p.color = fuerte
    canvas.drawCircle(cx, cy, radio, p)
    EmojiPdf.dibujar(canvas, avatarEstudiante(codigo), cx, cy, radio * 1.25f)
}

internal fun pinturaTexto(color: Int, tamano: Float, negrita: Boolean = false, mono: Boolean = false) =
    TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color; textSize = tamano
        typeface = when {
            mono -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            negrita -> Typeface.create("sans-serif", Typeface.BOLD)
            else -> Typeface.create("sans-serif", Typeface.NORMAL)
        }
    }

/** Escribe el texto recortándolo con «…» si no entra en el ancho. */
internal fun textoAjustado(canvas: Canvas, texto: String, x: Float, y: Float, ancho: Float, paint: TextPaint) {
    canvas.drawText(TextUtils.ellipsize(texto, paint, ancho.coerceAtLeast(0f), TextUtils.TruncateAt.END).toString(), x, y, paint)
}

/** Texto centrado horizontalmente en cx. */
internal fun textoCentrado(canvas: Canvas, texto: String, cx: Float, y: Float, paint: TextPaint) {
    canvas.drawText(texto, cx - paint.measureText(texto) / 2f, y, paint)
}
