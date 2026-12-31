package xyz.malefic.kutint.kobweb

import com.varabyte.kobweb.silk.theme.colors.palette.MutablePalettes
import xyz.malefic.kutint.SeedPalette
import xyz.malefic.kutint.parseHex
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ContrastWarningsTest {
    private fun report(seed: String): List<String> {
        val kutint = KutintKobweb(SeedPalette(parseHex(seed))) { applySeedDefaults() }
        val palettes = MutablePalettes().apply { syncKutint(kutint.palette, kutint.silk!!) }
        return contrastReport(kutint, palettes, KutintContrastCheck()).map { it.toString() }
    }

    @Test
    fun defaultSeedMappingIsReadable() {
        assertEquals(emptyList(), report("#6750A4"))
    }

    @Test
    fun paleSeedFlagsUnreadableSilkText() {
        val issues = report("#FFF59D")
        assertTrue(issues.any { it.startsWith("silk.link.default on silk.background (light)") }, issues.toString())
        assertTrue(issues.none { it.contains("(dark)") }, issues.toString())
    }

    @Test
    fun silkPairsAreSkippedWithoutAMapping() {
        val kutint = KutintKobweb(SeedPalette(parseHex("#FFF59D")))
        assertEquals(emptyList(), contrastReport(kutint, MutablePalettes(), KutintContrastCheck()))
    }

    @Test
    fun checkCanBeEnabledEverywhere() {
        assertTrue(KutintContrastCheck(onlyOnLocalhost = false).shouldRun())
    }
}
