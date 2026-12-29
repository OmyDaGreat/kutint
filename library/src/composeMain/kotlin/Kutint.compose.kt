package xyz.malefic.kutint

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces

/**
 * Marker interface; Compose has no native color interface for [Kutint] to implement. Use [composeColor] instead.
 */
actual interface KutintColorValue

/**
 * A Compose [Color] representation of the current color, in sRGB. Created on first access and cached per instance.
 */
val Kutint<*>.composeColor: Color
    get() = cachedPlatformColor { withRGB { r, g, b -> Color(r / 255f, g / 255f, b / 255f, alpha) } }

/**
 * Extension field to convert a Compose [Color] to an [RGB] color. Non-sRGB colors are converted to sRGB first.
 */
val Color.kutint: RGB
    get() =
        convert(ColorSpaces.Srgb).let {
            RGB(it.red * 255f, it.green * 255f, it.blue * 255f, it.alpha)
        }
