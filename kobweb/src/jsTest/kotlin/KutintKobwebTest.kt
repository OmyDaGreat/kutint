package xyz.malefic.kutint.kobweb

import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.silk.init.CssStyleRegistrar
import com.varabyte.kobweb.silk.init.InitSilk
import com.varabyte.kobweb.silk.init.InitSilkContext
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.StyleScope
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.theme.colors.palette.MutablePalettes
import com.varabyte.kobweb.silk.theme.colors.palette.background
import com.varabyte.kobweb.silk.theme.colors.palette.button
import com.varabyte.kobweb.silk.theme.colors.palette.link
import com.varabyte.kobweb.silk.theme.colors.palette.tooltip
import xyz.malefic.kutint.SeedPalette
import xyz.malefic.kutint.color
import xyz.malefic.kutint.parseHex
import xyz.malefic.kutint.variable
import kotlin.test.Test
import kotlin.test.assertEquals
import com.varabyte.kobweb.silk.theme.colors.palette.color as silkColor

class AppPalette : SeedPalette(parseHex("#0B6E4F")) {
    var accent by color(parseHex("#F2A541"), parseHex("#FFCB77"))
}

val appPalette = AppPalette()

/** Compile-time check: the intended `@InitSilk` usage. */
@InitSilk
fun initKutintForTest(ctx: InitSilkContext) {
    ctx.installKutint(appPalette) {
        applySeedDefaults()
        silk.link.visited = palette.accent.silk
    }
}

/** Compile-time check: with global variables registered, `variable` works in user styles without a wrapper. */
val AccentStyle = CssStyle.base { Modifier.backgroundColor(appPalette.accent.variable) }

class KutintKobwebTest {
    @Test
    fun syncWritesBothSilkPalettes() {
        val palettes = MutablePalettes()
        palettes.syncKutint(appPalette)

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
}
