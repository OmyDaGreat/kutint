package xyz.malefic.kutint.kobweb

import com.varabyte.kobweb.compose.css.StyleVariable
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.setVariable
import com.varabyte.kobweb.silk.init.CssStyleRegistrar
import com.varabyte.kobweb.silk.init.InitSilkContext
import com.varabyte.kobweb.silk.init.registerStyleBase
import com.varabyte.kobweb.silk.style.CssStyleScopeBase
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import com.varabyte.kobweb.silk.theme.colors.cssClass
import org.jetbrains.compose.web.css.CSSColorValue
import xyz.malefic.kutint.AdaptiveColor
import xyz.malefic.kutint.KutintTheme
import xyz.malefic.kutint.Palette
import xyz.malefic.kutint.PaletteDefinition

/**
 * The `--kutint-<name>` CSS variable for a palette color, the same one [KutintTheme] sets on its wrapper.
 */
internal fun kutintVariable(name: String) = StyleVariable.PropertyValue<CSSColorValue>("kutint-$name")

/**
 * Writes every color of [palette] to a `--kutint-<name>` CSS variable in Silk's global stylesheet:
 *
 * - on `:root`, with the light variants, so the variables exist on every page before Silk applies a color mode;
 * - on `.silk-light` / `.silk-dark` (Silk's color-mode classes), with the matching variants, so they follow
 *   Silk's `ColorMode` (including nested `ColorModeBox`es and Silk's color-mode toggle).
 *
 * With this in place, `AdaptiveColor.variable` and the [KutintStyles][KutintSurfaceStyle] resolve anywhere on the
 * page, without a [KutintTheme] / [PaletteDefinition.Provide] wrapper (and its `display: contents` box). A
 * [KutintTheme] further down the tree still overrides the variables for its subtree.
 *
 * The variables are a snapshot taken at startup: colors changed later through a palette's `var` properties only reach
 * the page through a [KutintTheme] wrapper.
 *
 * Call it from your own `@InitSilk` function:
 *
 * ```
 * @InitSilk
 * fun initKutint(ctx: InitSilkContext) {
 *     ctx.registerKutintVariables(AppTheme.default)
 * }
 * ```
 *
 * @param palette The palette whose colors to write; typically your [PaletteDefinition.default].
 */
fun InitSilkContext.registerKutintVariables(palette: Palette) {
    stylesheet.registerKutintVariables(palette)
}

/**
 * Registers the `--kutint-<name>` variables of [palette] with this registrar. See
 * [InitSilkContext.registerKutintVariables]; this overload lets you put them in a CSS layer of your choosing via
 * `ctx.stylesheet.layer(...) { registerKutintVariables(palette) }`.
 */
fun CssStyleRegistrar.registerKutintVariables(palette: Palette) {
    // Read once: palette.colors is derived state, and the snapshot is what gets written.
    val colors = palette.colors
    registerStyleBase(":root") { colors.variablesModifier(isDark = false) }
    ColorMode.entries.forEach { mode ->
        registerStyleBase(".${mode.cssClass}") { colors.variablesModifier(mode.isDark) }
    }
}

private fun Map<String, AdaptiveColor>.variablesModifier(isDark: Boolean): Modifier =
    entries.fold(Modifier) { acc: Modifier, (name, color) ->
        acc.setVariable(kutintVariable(name), color.resolve(isDark))
    }

/**
 * `var(--kutint-<name>, <fallback>)`, where the fallback is [fallback] resolved for the style's color mode, so styles
 * still render sensibly when no variables have been registered.
 */
internal fun CssStyleScopeBase.kutintColor(
    name: String,
    fallback: AdaptiveColor,
): CSSColorValue = kutintVariable(name).value(fallback.resolve(colorMode.isDark))
