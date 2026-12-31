package xyz.malefic.kutint.material3

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.graphics.Color
import xyz.malefic.kutint.BasePalette
import xyz.malefic.kutint.SeedPalette
import xyz.malefic.kutint.color
import xyz.malefic.kutint.composeColor
import xyz.malefic.kutint.parseHex
import xyz.malefic.kutint.with
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class AppPalette : SeedPalette(parseHex("#0B6E4F"))

class TertiaryPalette : SeedPalette(parseHex("#0B6E4F")) {
    var tertiary by color(parseHex("#F2A541"), parseHex("#FFCB77"))
}

class KutintMaterialTest {
    @Test
    fun everyRoleIsListed() {
        assertEquals(48, ColorSchemeRoles.size)
        assertEquals(ColorSchemeRoles, lightColorScheme().roles.keys.toList())
    }

    @Test
    fun seedRolesMapOneToOne() {
        val palette = AppPalette()
        val light = palette.toColorScheme(isDark = false) { applySeedDefaults() }
        val dark = palette.toColorScheme(isDark = true) { applySeedDefaults() }

        assertEquals(palette.primary.light.composeColor, light.primary)
        assertEquals(palette.primary.dark.composeColor, dark.primary)
        assertEquals(palette.onSurface.dark.composeColor, dark.onSurface)
        assertEquals(palette.error.light.composeColor, light.error)
    }

    @Test
    fun missingRolesAreDerived() {
        val palette = AppPalette()
        val light = palette.toColorScheme(isDark = false) { applySeedDefaults() }

        assertEquals(palette.primary.dark.composeColor, light.inversePrimary)
        assertEquals(
            palette.error.light
                .contrast()
                .composeColor,
            light.onError,
        )
        assertEquals(palette.onSurface.light.composeColor, light.inverseSurface)
        // Derived roles replace Material's defaults rather than leaving its purple in place.
        assertNotEquals(lightColorScheme().tertiary, light.tertiary)
        assertNotEquals(lightColorScheme().surfaceContainerHigh, light.surfaceContainerHigh)
        assertEquals(lightColorScheme().scrim, light.scrim)
    }

    @Test
    fun ownRolesWinOverDerivation() {
        val dark = TertiaryPalette().toColorScheme(isDark = true) { applySeedDefaults() }
        assertEquals(parseHex("#FFCB77").composeColor, dark.tertiary)
    }

    @Test
    fun overridesApplyAfterDefaults() {
        val light =
            AppPalette().toColorScheme(isDark = false) {
                applySeedDefaults()
                scheme = scheme.copy(tertiary = Color.Red)
            }
        assertEquals(Color.Red, light.tertiary)
    }

    @Test
    fun matchingRolesWorkForAnyPalette() {
        val palette =
            object : BasePalette() {
                var surfaceContainer by color(parseHex("#101010"), parseHex("#202020"))
                var brand by color(parseHex("#FF0000"))
            }
        val dark = palette.toColorScheme(isDark = true) { applyMatchingRoles() }

        assertEquals(parseHex("#202020").composeColor, dark.surfaceContainer)
        assertEquals(darkColorScheme().primary, dark.primary)
    }

    @Test
    fun colorSchemePaletteRoundTrips() {
        val light = lightColorScheme()
        val dark = darkColorScheme()
        val palette = ColorSchemePalette(light, dark)

        assertEquals(light.roles, palette.toColorScheme(isDark = false) { applySeedDefaults() }.roles)
        assertEquals(dark.roles, palette.toColorScheme(isDark = true) { applySeedDefaults() }.roles)
    }

    @Test
    fun paletteChangesInvalidateTheDerivedScheme() {
        val palette = AppPalette()
        val scheme = derivedStateOf { palette.toColorScheme(isDark = false) { applySeedDefaults() } }
        assertEquals(palette.primary.light.composeColor, scheme.value.primary)

        palette.primary = parseHex("#123456") with parseHex("#654321")

        assertEquals(parseHex("#123456").composeColor, scheme.value.primary)
    }
}
