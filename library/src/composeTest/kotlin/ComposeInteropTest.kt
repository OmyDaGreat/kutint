package xyz.malefic.kutint

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ComposeInteropTest {
    @Test
    fun composeColorMatchesChannels() {
        assertEquals(Color(0xFF6750A4), parseHex("#6750A4").composeColor)
        assertEquals(Color(0xFF6750A4), parseHex("#6750A4").hsl.composeColor)
    }

    @Test
    fun composeColorIsCachedPerInstance() {
        val color = parseHex("#0B6E4F")
        assertNull(color.platformColorCache)
        val first = color.composeColor
        assertEquals(first, color.platformColorCache)
        assertEquals(first, color.composeColor)
    }

    @Test
    fun cacheDoesNotAffectEquality() {
        val cached = parseHex("#0B6E4F").also { it.composeColor }
        assertEquals(parseHex("#0B6E4F"), cached)
    }

    @Test
    fun composeColorRoundTrip() {
        assertEquals("#0B6E4F", Color(0xFF0B6E4F).kutint.toHex())
    }
}
