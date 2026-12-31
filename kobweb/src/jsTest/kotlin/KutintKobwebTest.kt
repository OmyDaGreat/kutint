package xyz.malefic.kutint.kobweb

import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.silk.init.CssStyleRegistrar
import com.varabyte.kobweb.silk.init.InitSilk
import com.varabyte.kobweb.silk.init.InitSilkContext
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.StyleScope
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import com.varabyte.kobweb.silk.theme.colors.palette.MutablePalettes
import com.varabyte.kobweb.silk.theme.colors.palette.background
import com.varabyte.kobweb.silk.theme.colors.palette.button
import com.varabyte.kobweb.silk.theme.colors.palette.link
import com.varabyte.kobweb.silk.theme.colors.palette.tooltip
import xyz.malefic.kutint.SeedPalette
import xyz.malefic.kutint.color
import xyz.malefic.kutint.parseHex
import xyz.malefic.kutint.variable
import xyz.malefic.kutint.with
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import com.varabyte.kobweb.silk.theme.colors.palette.color as silkColor

class AppPalette : SeedPalette(parseHex("#0B6E4F")) {
    var accent by color(parseHex("#F2A541"), parseHex("#FFCB77"))
}

val appPalette = AppPalette()

/** Compile-time check: the intended `@InitSilk` usage. */
val kutint =
    KutintKobweb(appPalette) {
        applySeedDefaults()
        silk.link.visited = palette.accent.silk
    }

@InitSilk
fun initKutintForTest(ctx: InitSilkContext) = ctx.installKutint(kutint)

/** Compile-time check: with global variables registered, `variable` works in user styles without a wrapper. */
val AccentStyle = CssStyle.base { Modifier.backgroundColor(appPalette.accent.variable) }

/** Compile-time check: page-wide runtime provider, and a subtree that also re-skins Silk widgets. */
@androidx.compose.runtime.Composable
fun RuntimeUsage() {
    AppTheme.ProvideGlobally(kutint) {
        AppTheme.ProvideWithSilk(AppPalette(), silk = { applySeedDefaults() }) {}
    }
}

object AppTheme : xyz.malefic.kutint.PaletteDefinition<AppPalette>(appPalette)

class KutintKobwebTest {
    @Test
    fun syncWritesBothSilkPalettes() {
        val palettes = MutablePalettes()
        palettes.syncKutint(appPalette) { applySeedDefaults() }

        assertEquals(appPalette.background.light.color, palettes.light.background)
        assertEquals(appPalette.background.dark.color, palettes.dark.background)
        assertEquals(appPalette.onBackground.dark.color, palettes.dark.silkColor)
        assertEquals(appPalette.primary.light.color, palettes.light.link.default)
        assertEquals(appPalette.primary.dark.color, palettes.dark.button.focus)
        assertEquals(appPalette.onSurface.light.color, palettes.light.tooltip.background)
    }

    @Test
    fun customMappingRunsPerColorMode() {
        val palettes = MutablePalettes()
        palettes.syncKutint(appPalette) {
            applySeedDefaults()
            silk.link.visited = palette.accent.silk
        }

        assertEquals(parseHex("#F2A541").color, palettes.light.link.visited)
        assertEquals(parseHex("#FFCB77").color, palettes.dark.link.visited)
    }

    @Test
    fun variablesGoOnRootThenColorModeClasses() {
        val selectors = mutableListOf<String>()
        val registrar =
            object : CssStyleRegistrar {
                override fun registerStyle(
                    cssSelector: String,
                    init: StyleScope.() -> Unit,
                ) {
                    selectors += cssSelector
                    object : StyleScope() {}.init()
                }
            }

        registrar.registerKutintVariables(appPalette)

        assertEquals(listOf(":root", ".silk-light", ".silk-dark"), selectors)
    }

    @Test
    fun silkVariablesCoverOnlyEntriesTheMappingSet() {
        val values =
            silkVariables(appPalette, ColorMode.DARK) {
                silk.button.default = palette.accent.silk
            }.map { (variable, value) -> variable.name to value.toString() }

        assertEquals(listOf("silk-button-background-default-color" to parseHex("#FFCB77").color.toString()), values)
    }

    @Test
    fun seedDefaultsReachEveryVariableBackedSilkEntry() {
        val names = silkVariables(appPalette, ColorMode.LIGHT) { applySeedDefaults() }.map { it.first.name }
        assertEquals(silkPaletteVariables.values.map { it.name }, names)
    }

    @Test
    fun globalCssOutranksSnapshotAndFollowsChanges() {
        val palette = AppPalette()
        val before = globalCss(palette, null)
        assertTrue(before.lines()[0].startsWith(":root:root {"))
        assertTrue(".silk-dark.silk-dark { " in before)
        assertTrue("--kutint-accent: ${parseHex("#F2A541")};" in before)

        palette.accent = parseHex("#123456") with parseHex("#654321")
        val after = globalCss(palette, null)
        assertTrue("--kutint-accent: ${parseHex("#123456")};" in after)
        assertTrue("--kutint-accent: ${parseHex("#654321")};" in after)
    }

    @Test
    fun pageRuleTargetsHtml() {
        val selectors = mutableListOf<String>()
        val registrar =
            object : CssStyleRegistrar {
                override fun registerStyle(
                    cssSelector: String,
                    init: StyleScope.() -> Unit,
                ) {
                    selectors += cssSelector
                    object : StyleScope() {}.init()
                }
            }

        registrar.registerKutintPage(KutintPage())

        assertEquals(listOf("html"), selectors)
    }

    @Test
    fun themeColorFollowsTheBackgroundRole() {
        assertEquals("background", KutintPage().themeColor)
        assertEquals("canvas", KutintPage(background = "canvas").themeColor)
        assertEquals(null, KutintPage(themeColor = null).themeColor)
    }
}
