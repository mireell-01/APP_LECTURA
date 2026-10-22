package com.lectoaventura.presentation.features.inicio.screens

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.lectoaventura.presentation.R
import kotlin.math.roundToInt

/** Artwork-only regions from the user's reference. Text and controls are native Compose UI. */
internal enum class MagicArt(val x: Int, val y: Int, val width: Int, val height: Int) {
    Avatar(26, 89, 199, 199),
    HappyStar(42, 321, 195, 176),
    Forest(37, 1209, 379, 213),
    Castle(458, 1207, 370, 215),
    Home(81, 1632, 82, 79),
    Book(278, 1630, 97, 82),
    Progress(484, 1628, 102, 85),
    Profile(699, 1631, 83, 82),
}

@Composable
internal fun ReferenceArt(art: MagicArt, modifier: Modifier = Modifier) {
    val bitmap = ImageBitmap.imageResource(R.drawable.magic_reference)
    Canvas(modifier) {
        drawImage(bitmap, srcOffset = IntOffset(art.x, art.y), srcSize = IntSize(art.width, art.height),
            dstSize = IntSize(size.width.roundToInt().coerceAtLeast(1), size.height.roundToInt().coerceAtLeast(1)),
            filterQuality = FilterQuality.High)
    }
}
