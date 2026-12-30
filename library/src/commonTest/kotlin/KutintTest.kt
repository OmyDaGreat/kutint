package xyz.malefic.kutint

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class KutintTest {
    private fun assertNear(
        expected: Float,
        actual: Float,
        tolerance: Float = 0.5f,
    ) = assertTrue(abs(expected - actual) <= tolerance, "expected $expected, got $actual")

    @Test
    fun hexRoundTrip() {
        assertEquals("#6750A4", parseHex("#6750A4").toHex())
        assertEquals("#FF000080", parseHex("#FF000080").toHex())
        assertEquals("#AABBCC", parseHex("#ABC").toHex())
    }

    @Test
    fun rgbToHslAndBack() {
        val rgb = parseHex("#6750A4")
        val back = rgb.hsl.rgb
        assertNear(rgb.r, back.r)
        assertNear(rgb.g, back.g)
        assertNear(rgb.b, back.b)
    }

    @Test
    fun contrastPicksReadableColor() {
        assertEquals("#FFFFFF", parseHex("#13140D").contrast().toHex())
        assertEquals("#000000", parseHex("#FBFAED").contrast().toHex())
        assertNear(21f, rgba(0, 0, 0).contrastRatio(rgba(255, 255, 255)).toFloat(), 0.01f)
    }

    @Test
    fun adaptiveColorResolves() {
        val light = parseHex("#FFFFFF")
        val dark = parseHex("#000000")
        val adaptive = light with dark
        assertSame(light, adaptive.resolve(isDark = false))
        assertSame(dark, adaptive.resolve(isDark = true))
    }

    @Test
    fun seedPaletteRegistersRolesInCommonCode() {
        val palette = SeedPalette(parseHex("#6750A4"))
        assertTrue("primary" in palette.colors)
        assertTrue("onPrimary" in palette.colors)
        assertEquals(
            palette.primary.light.toHex(),
            palette.colors
                .getValue("primary")
                .light
                .toHex(),
        )
    }

    @Suppress("DEPRECATION")
    @Test
    fun deprecatedAliasesStillWork() {
        val palette: SeedPalette = MaterialPalette(parseHex("#0B6E4F"))
        val subclass = object : MaterialPalette(parseHex("#0B6E4F")) {}
        assertSame(SeedTheme, MaterialTheme)
        assertEquals(palette.primary.light.toHex(), subclass.primary.light.toHex())
    }
}
