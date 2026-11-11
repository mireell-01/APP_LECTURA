package com.lectoaventura.presentation.features.escuela

internal data class TarjetaBounds(val left: Float, val top: Float, val width: Float, val height: Float)

/** PdfDocument entrega puntos de 1/72 de pulgada, independientemente del DPI de la impresora. */
internal fun distribuirTarjetas(pageWidth: Int, pageHeight: Int, margin: Float = 24f): List<TarjetaBounds> {
    require(pageWidth > 0 && pageHeight > 0)
    require(margin >= 0)
    val columns = if (pageWidth > pageHeight) 4 else 2
    val rows = 8 / columns
    val gap = 12f
    val width = (pageWidth - margin * 2 - gap * (columns - 1)) / columns
    val height = (pageHeight - margin * 2 - gap * (rows - 1)) / rows
    require(width >= 140f && height >= 160f) { "Elige papel A4 o un tamaño mayor para imprimir las tarjetas." }
    return List(8) { index ->
        TarjetaBounds(margin + (index % columns) * (width + gap),
            margin + (index / columns) * (height + gap), width, height)
    }
}
