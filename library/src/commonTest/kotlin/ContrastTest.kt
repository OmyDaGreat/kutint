package xyz.malefic.kutint

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ContrastTest {
    private class LowContrastPalette : BasePalette() {
        var brand by color(parseHex("#FFEE00"), parseHex("#202020"))
        var onBrand by color(parseHex("#FFFFFF"), parseHex("#FFFFFF"))
        var accent by color(parseHex("#000000"))
    }

    @Test
    fun seedPaletteDefaultsAreReadable() {
        assertEquals(emptyList(), SeedTheme.default.contrastIssues())
        assertEquals(emptyList(), SeedPalette(parseHex("#FFEE00")).contrastIssues())
    }

    @Test
    fun pairsFollowTheOnNamingConvention() {
        val pairs = SeedTheme.default.contrastPairs().toSet()
        assertTrue("onPrimary" to "primary" in pairs)
        assertTrue("onSurface" to "surface" in pairs)
        assertTrue(pairs.none { it.second == "outline" || it.second == "error" })
        assertEquals(listOf("onBrand" to "brand"), LowContrastPalette().contrastPairs())
    }

    @Test
    fun reportsOnlyTheFailingMode() {
        val issues = LowContrastPalette().contrastIssues()
        assertEquals(1, issues.size)
        val issue = issues.single()
        assertEquals("onBrand", issue.foreground)
        assertEquals(false, issue.isDark)
        assertTrue(issue.ratio < WCAG_AA_TEXT)
        assertTrue(issue.toString().startsWith("onBrand on brand (light): 1."))
    }

    @Test
    fun translucentForegroundIsComposited() {
        val black = parseHex("#000000")
        val white = parseHex("#FFFFFF")
        assertEquals(21.0, contrastRatioOver(black, white), 0.01)
        // Barely visible black on white is close to white on white.
        assertTrue(contrastRatioOver(black.withAlpha(0.1f), white) < 1.5)
    }

    @Test
    fun missingColorsAreSkipped() {
        val issues = contrastIssues(listOf("a" to "missing"), isDark = false) { if (it == "a") parseHex("#000") else null }
        assertEquals(emptyList(), issues)
    }
}
