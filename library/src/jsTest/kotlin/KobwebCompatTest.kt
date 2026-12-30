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
 * Compile-time check that the pre-multiplatform Kobweb API shapes still work after moving the core to common code,
 * including the deprecated `MaterialTheme` alias.
 */
@Suppress("DEPRECATION")
val CompatStyle =
    CssStyle.base {
        Modifier
            .backgroundColor(MaterialTheme.static.primary.variable)
            .color(MaterialTheme.static.onPrimary.variable)
    }

@Suppress("DEPRECATION")
@Composable
fun CompatUsage() {
    MaterialTheme.Provide(MaterialTheme.default) {
        val primary: CSSColorValue = MaterialTheme.colors.primary.current
        Box(Modifier.backgroundColor(primary).color(parseHex("#FFFFFF")))
    }
}

class KobwebCompatTest {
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
