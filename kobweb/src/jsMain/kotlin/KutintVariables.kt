package xyz.malefic.kutint.kobweb

import com.varabyte.kobweb.compose.css.StyleVariable
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.setVariable
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.silk.init.CssStyleRegistrar
import com.varabyte.kobweb.silk.init.registerStyleBase
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import com.varabyte.kobweb.silk.theme.colors.cssClass
import org.jetbrains.compose.web.css.CSSColorValue
import xyz.malefic.kutint.AdaptiveColor
import xyz.malefic.kutint.Palette

/** The `--kutint-<name>` CSS variable for a palette color, the same one `KutintTheme` sets on its wrapper. */
internal fun kutintVariable(name: String) = StyleVariable.PropertyValue<CSSColorValue>("kutint-$name")

/** A CSS variable and the value to give it. */
internal typealias VariableValue = Pair<StyleVariable.PropertyValue<CSSColorValue>, CSSColorValue>

/** The `--kutint-<name>` values of [colors] for one color mode. */
internal fun kutintVariables(
    colors: Map<String, AdaptiveColor>,
    isDark: Boolean,
): List<VariableValue> = colors.map { (name, color) -> kutintVariable(name) to color.resolve(isDark) }

internal fun List<VariableValue>.toModifier(): Modifier =
    fold(Modifier) { acc: Modifier, (variable, value) -> acc.setVariable(variable, value) }

/**
 * Registers a startup snapshot of [palette]'s `--kutint-<name>` variables: the light variants on `:root`, and each
 * mode's variants on Silk's `.silk-light` / `.silk-dark` classes. Being part of the stylesheet, they are there from the
 * first paint, including in exported pages; `ProvideGlobally`'s runtime rules outrank them.
 */
internal fun CssStyleRegistrar.registerKutintVariables(palette: Palette) {
    val colors = palette.colors
    registerStyleBase(":root") { kutintVariables(colors, isDark = false).toModifier() }
    ColorMode.entries.forEach { mode ->
        registerStyleBase(".${mode.cssClass}") { kutintVariables(colors, mode.isDark).toModifier() }
    }
}

/**
 * Registers the `html` rule for [page]: background, text color and `accent-color` from the `--kutint-*` variables
 * on the document root.
 */
internal fun CssStyleRegistrar.registerKutintPage(page: KutintPage) {
    registerStyleBase("html") {
        var modifier: Modifier = Modifier
        page.background?.let { modifier = modifier.backgroundColor(kutintVariable(it).value()) }
        page.text?.let { modifier = modifier.color(kutintVariable(it).value()) }
        page.accent?.let { role -> modifier = modifier.styleModifier { property("accent-color", kutintVariable(role).value()) } }
        modifier
    }
}
