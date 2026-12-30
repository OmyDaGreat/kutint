package xyz.malefic.kutint.kobweb

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import com.varabyte.kobweb.silk.theme.colors.cssClass
import kotlinx.browser.document
import org.jetbrains.compose.web.css.DisplayStyle
import org.w3c.dom.HTMLStyleElement
import xyz.malefic.kutint.KutintTheme
import xyz.malefic.kutint.Palette
import xyz.malefic.kutint.PaletteDefinition
import xyz.malefic.kutint.isKutintDark

/**
 * Provides [palette] to the whole page without a wrapper element: its `--kutint-<name>` variables are kept up to date
 * on the document root for both color modes, so `AdaptiveColor.variable` and the Kutint styles resolve anywhere, and
 * runtime palette changes (e.g. `palette.primary = ...`) reach the page as they happen.
 *
 * If [silk] is given, it is also applied to Silk's widget CSS variables (`--silk-*`), so Silk widgets follow runtime
 * palette changes too. Only the entries Silk reads through CSS variables can change this way; see [syncKutint] for the
 * rest, and use the same mapping for both.
 *
 * Put this once, near the root of your app (inside `SilkApp`), instead of [PaletteDefinition.Provide]. Colors follow
 * Silk's `ColorMode`. A [PaletteDefinition.Provide] / [KutintTheme] / [ProvideWithSilk] further down still overrides
 * the variables for its subtree.
 *
 * ```
 * @App
 * @Composable
 * fun AppEntry(content: @Composable () -> Unit) {
 *     SilkApp {
 *         AppTheme.ProvideGlobally(appPalette, silk = { applySeedDefaults() }) {
 *             Surface(SmoothColorStyle.toModifier().minHeight(100.vh)) { content() }
 *         }
 *     }
 * }
 * ```
 *
 * @param palette The palette to provide.
 * @param silk Optional mapping onto Silk's palette entries, e.g. `{ applySeedDefaults() }` for a `SeedPalette`. It
 *   starts from an empty Silk palette, so set entries rather than reading them.
 * @param content The app content.
 */
@Composable
fun <P : Palette> PaletteDefinition<P>.ProvideGlobally(
    palette: P = default,
    silk: (KutintSilkPaletteScope<P>.() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    KutintGlobalVariables(palette, silk)
    CompositionLocalProvider(local provides palette, content = content)
}

/**
 * Keeps [palette]'s `--kutint-<name>` variables (and, with [silk], Silk's `--silk-*` widget variables) up to date on
 * the document root, without providing the palette to composition. [ProvideGlobally] is this plus the composition
 * local; use this one directly for palettes that aren't tied to a [PaletteDefinition].
 */
@Composable
fun <P : Palette> KutintGlobalVariables(
    palette: P,
    silk: (KutintSilkPaletteScope<P>.() -> Unit)? = null,
) {
    // Reading the palette here subscribes this composable to its state, so changes recompose and rewrite the CSS.
    val css = globalCss(palette, silk)
    val element = remember { document.createElement("style") as HTMLStyleElement }
    DisposableEffect(element) {
        element.setAttribute("data-kutint", "")
        document.head?.appendChild(element)
        onDispose { element.remove() }
    }
    SideEffect {
        if (element.textContent != css) element.textContent = css
    }
}

/**
 * Like [PaletteDefinition.Provide], but also applies [silk] to Silk's widget CSS variables (`--silk-*`) for this
 * subtree, so Silk widgets inside it use [palette]: for example, a section of the page with its own brand colors.
 *
 * Only the entries Silk reads through CSS variables can change this way; see [syncKutint].
 *
 * @param palette The palette to provide.
 * @param isDark Whether to use dark variants. Defaults to the current mode.
 * @param silk The mapping onto Silk's palette entries, e.g. `{ applySeedDefaults() }` for a `SeedPalette`. It starts
 *   from an empty Silk palette, so set entries rather than reading them.
 * @param content The content to wrap.
 */
@Composable
fun <P : Palette> PaletteDefinition<P>.ProvideWithSilk(
    palette: P,
    isDark: Boolean = isKutintDark,
    silk: KutintSilkPaletteScope<P>.() -> Unit,
    content: @Composable () -> Unit,
) {
    val mode = if (isDark) ColorMode.DARK else ColorMode.LIGHT
    Box(Modifier.display(DisplayStyle.Contents).then(silkVariables(palette, mode, silk).toModifier())) {
        Provide(palette, isDark, content)
    }
}

/**
 * The stylesheet text for [KutintGlobalVariables]. Selectors are doubled (`.silk-dark.silk-dark`) so they outrank the
 * single-class rules of the startup snapshot and of Silk itself regardless of stylesheet order; `:root:root` comes
 * first so a color-mode class on the root wins over it.
 */
internal fun <P : Palette> globalCss(
    palette: P,
    silk: (KutintSilkPaletteScope<P>.() -> Unit)?,
): String {
    val colors = palette.colors

    fun block(
        selector: String,
        mode: ColorMode,
    ): String {
        val values = kutintVariables(colors, mode.isDark) + silk?.let { silkVariables(palette, mode, it) }.orEmpty()
        return values.joinToString(separator = " ", prefix = "$selector { ", postfix = " }") { (variable, value) ->
            "--${variable.name}: $value;"
        }
    }

    return buildString {
        appendLine(block(":root:root", ColorMode.LIGHT))
        ColorMode.entries.forEach { mode ->
            val cls = ".${mode.cssClass}"
            appendLine(block("$cls$cls", mode))
        }
    }
}
