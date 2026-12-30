package xyz.malefic.kutint.kobweb

import com.varabyte.kobweb.compose.css.StyleVariable
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.setVariable
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.silk.init.CssStyleRegistrar
import com.varabyte.kobweb.silk.init.InitSilkContext
import com.varabyte.kobweb.silk.init.layer
import com.varabyte.kobweb.silk.init.registerStyleBase
import com.varabyte.kobweb.silk.style.layer.SilkLayer
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import com.varabyte.kobweb.silk.theme.colors.cssClass
import org.jetbrains.compose.web.css.CSSColorValue
import xyz.malefic.kutint.AdaptiveColor
import xyz.malefic.kutint.KutintTheme
import xyz.malefic.kutint.Palette

/**
 * The `--kutint-<name>` CSS variable for a palette color, the same one [KutintTheme] sets on its wrapper.
 */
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
 * Writes a startup snapshot of [palette]'s `--kutint-<name>` CSS variables into Silk's global stylesheet: the light
 * variants on `:root`, and each mode's variants on Silk's `.silk-light` / `.silk-dark` classes.
 *
 * Because this is part of the stylesheet, the variables are there from the first paint, including in exported pages
 * before any JavaScript runs. They are not updated afterwards: put [ProvideGlobally] at the root of your app to keep
 * them in step with runtime palette changes (its values take precedence over this snapshot).
 *
 * Call it from your own `@InitSilk` function, or use [installKutint], which also syncs Silk's palettes.
 *
 * @param palette The palette whose colors to write; typically your `PaletteDefinition.default`.
 */
fun InitSilkContext.registerKutintVariables(palette: Palette) {
    stylesheet.registerKutintVariables(palette)
}

/**
 * Registers the startup snapshot of [palette]'s `--kutint-<name>` variables with this registrar. See
 * [InitSilkContext.registerKutintVariables]; this overload lets you put them in a CSS layer of your choosing via
 * `ctx.stylesheet.layer(...) { registerKutintVariables(palette) }`.
 */
fun CssStyleRegistrar.registerKutintVariables(palette: Palette) {
    val colors = palette.colors
    registerStyleBase(":root") { kutintVariables(colors, isDark = false).toModifier() }
    ColorMode.entries.forEach { mode ->
        registerStyleBase(".${mode.cssClass}") { kutintVariables(colors, mode.isDark).toModifier() }
    }
}

/**
 * Paints the page itself (the `<html>` element, and so the canvas behind `<body>`) with the palette's
 * `--kutint-<backgroundRole>` color, and sets its text color from `--kutint-<colorRole>`.
 *
 * Without this the page behind your content stays the browser default (white), which shows when content is shorter
 * than the window, or when scrolling past either end of the page ("overscroll"). It reads the variables that
 * [registerKutintVariables] and [ProvideGlobally] put on the document root, so it follows Silk's color mode and runtime
 * palette changes. Variables set only by a `Provide` / `KutintTheme` wrapper don't reach `<html>`.
 *
 * The rule goes in Silk's low-priority `base` layer, so an `html` style of your own overrides it. [installKutint] calls
 * this for you.
 *
 * @param backgroundRole The palette color for the page background; `background` for a `SeedPalette`.
 * @param colorRole The palette color for the default text color, or `null` to leave it alone.
 */
fun InitSilkContext.registerKutintPageBackground(
    backgroundRole: String = "background",
    colorRole: String? = "onBackground",
) {
    stylesheet.layer(SilkLayer.BASE) { registerKutintPageBackground(backgroundRole, colorRole) }
}

/**
 * Registers the page background rule of [InitSilkContext.registerKutintPageBackground] with this registrar, without
 * choosing a layer for it.
 */
fun CssStyleRegistrar.registerKutintPageBackground(
    backgroundRole: String = "background",
    colorRole: String? = "onBackground",
) {
    registerStyleBase("html") {
        Modifier
            .backgroundColor(kutintVariable(backgroundRole).value())
            .thenIf(colorRole != null) { Modifier.color(kutintVariable(colorRole!!).value()) }
    }
}
