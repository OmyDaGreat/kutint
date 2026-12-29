package xyz.malefic.kutint

import androidx.compose.ui.graphics.Color

/**
 * Marker interface; JVM has no native color value for [Kutint] to implement.
 */
actual interface KutintColorValue

/**
 * A Compose [Color] representation of the current color, in sRGB.
 */
val Kutint<*>.composeColor: Color
    get() = withRGB { r, g, b -> Color(r / 255f, g / 255f, b / 255f, alpha) }

/**
 * Extension field to convert a Compose [Color] to an [RGB] color. Non-sRGB colors are converted to sRGB first.
 */
val Color.kutint: RGB
    get() =
        convert(androidx.compose.ui.graphics.colorspace.ColorSpaces.Srgb).let {
            RGB(it.red * 255f, it.green * 255f, it.blue * 255f, it.alpha)
        }
