package xyz.malefic.kutint.material3

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import xyz.malefic.kutint.KutintTheme
import xyz.malefic.kutint.Palette
import xyz.malefic.kutint.PaletteDefinition
import xyz.malefic.kutint.SeedPalette
import xyz.malefic.kutint.isKutintDark

/**
 * How a Kutint palette themes a Material 3 app. Build it once (outside composition, or `remember`ed) and pass it to
 * [ProvideMaterial].
 *
 * ```
 * val kutint = KutintMaterial(appPalette) { applySeedDefaults() }
 *
 * AppTheme.ProvideMaterial(kutint) { App() }
 * ```
 *
 * @property palette The palette to theme the app with.
 * @property animation If set, Material's colors animate with this spec (e.g. `tween(300)`) when the color mode or
 *   palette changes; `null` switches instantly. Kutint's own colors (`AppTheme.colors`) always switch instantly.
 * @property systemBars On Android, whether to keep the status and navigation bar icons light or dark so they stay
 *   readable on the scheme's `background`. No effect on other platforms.
 * @property mapping How the palette maps onto Material's [ColorScheme]: `{ applySeedDefaults() }` for a [SeedPalette],
 *   `{ applyMatchingRoles() }` for any palette, plus your own `scheme = scheme.copy(...)` overrides.
 */
class KutintMaterial<P : Palette>(
    val palette: P,
    val animation: AnimationSpec<Color>? = null,
    val systemBars: Boolean = true,
    val mapping: KutintMaterialScope<P>.() -> Unit,
)

/**
 * Provides [kutint]'s palette as both the Kutint theme and the Material 3 theme, so `AppTheme.colors` and every
 * Material component (`Button`, `Card`, `TextField`, `Switch`, ...) use it. Palette changes and color mode switches
 * reach both, animated if [KutintMaterial.animation] is set.
 *
 * Use this instead of [PaletteDefinition.Provide] and `MaterialTheme`.
 *
 * @param kutint The theme setup.
 * @param isDark Whether to use dark variants. Defaults to the system setting, or an enclosing Kutint theme's mode.
 * @param typography Passed to `MaterialTheme`.
 * @param shapes Passed to `MaterialTheme`.
 * @param content The content to theme.
 */
@Composable
fun <P : Palette> PaletteDefinition<P>.ProvideMaterial(
    kutint: KutintMaterial<P>,
    isDark: Boolean = isKutintDark,
    typography: Typography = MaterialTheme.typography,
    shapes: Shapes = MaterialTheme.shapes,
    content: @Composable () -> Unit,
) {
    // derivedStateOf re-runs the mapping only when a palette color it read changes.
    val target by remember(kutint, isDark) { derivedStateOf { kutint.palette.toColorScheme(isDark, kutint.mapping) } }
    val scheme = kutint.animation?.let { animateColorScheme(target, it) } ?: target

    if (kutint.systemBars) SystemBarsEffect(lightBackground = target.background.luminance() > 0.5f)

    KutintTheme(kutint.palette, local = local, isDark = isDark) {
        MaterialTheme(colorScheme = scheme, typography = typography, shapes = shapes, content = content)
    }
}

/** The light and dark [ColorScheme]s [mapping] builds from this palette, e.g. for a `MaterialTheme` you manage. */
fun <P : Palette> P.toColorSchemes(mapping: KutintMaterialScope<P>.() -> Unit): Pair<ColorScheme, ColorScheme> =
    toColorScheme(isDark = false, mapping) to toColorScheme(isDark = true, mapping)
