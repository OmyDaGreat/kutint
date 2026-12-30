package xyz.malefic.kutint

import com.varabyte.kobweb.compose.ui.graphics.Color
import org.jetbrains.compose.web.css.CSSColorValue

/**
 * On JS every [Kutint] is a Compose HTML [CSSColorValue], so it can be used directly in styles.
 */
actual typealias KutintColorValue = CSSColorValue

/**
 * A Kobweb [Color] representation of the current color. Created on first access and cached per instance.
 */
val Kutint<*>.color: Color
    get() =
        cachedPlatformColor {
            when (this) {
                is RGB -> Color.rgba(r / 255f, g / 255f, b / 255f, alpha)
                is HSL -> Color.hsla(h, s / 100, l / 100, alpha)
            }
        }

/**
 * Extension field to convert a [Color.Rgb] color to an [RGB] color.
 */
val Color.Rgb.kutint get() = RGB(this.red.toFloat(), this.green.toFloat(), this.blue.toFloat(), this.alpha / 255f)

/**
 * Extension field to convert a [Color.Hsl] color to an [HSL] color.
 */
val Color.Hsl.kutint get() = HSL(this.hue, this.saturation * 100f, this.lightness * 100f, this.alpha)
