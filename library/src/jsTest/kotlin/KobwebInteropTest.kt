package xyz.malefic.kutint

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Color
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import org.jetbrains.compose.web.css.CSSColorValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Compile-time check: palette roles resolve to `--kutint-<name>` CSS variables inside a [CssStyle] block.
 */
val SeedButtonStyle =
    CssStyle.base {
        Modifier
            .backgroundColor(SeedTheme.static.primary.variable)
            .color(SeedTheme.static.onPrimary.variable)
    }

/**
 * Compile-time check: [PaletteDefinition.Provide] works on the web, with and without an explicit dark mode, and
 * current colors can be passed straight to Kobweb modifiers as CSS colors.
 */
@Composable
fun SeedThemeUsage() {
    SeedTheme.Provide(SeedTheme.default) {
        val primary: CSSColorValue = SeedTheme.colors.primary.current
        Box(Modifier.backgroundColor(primary).color(SeedTheme.colors.onPrimary.current))
    }
    SeedTheme.Provide(SeedTheme.default, isDark = true) {
        Box(Modifier.backgroundColor(SeedTheme.colors.surface.current.color))
    }
}

class KobwebInteropTest {
    @Test
    fun kutintIsACssColorValue() {
        val value: CSSColorValue = rgba(255, 0, 0)
        assertTrue(value.toString().startsWith("rgba("))
    }

    @Test
    fun kobwebColorRoundTrip() {
        val kobweb: Color = parseHex("#6750A4").color
        assertEquals("#6750A4", kobweb.toRgb().kutint.toHex())
    }
}
