package xyz.malefic.kutint

import com.varabyte.kobweb.compose.ui.graphics.Color
import org.jetbrains.compose.web.css.CSSColorValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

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
