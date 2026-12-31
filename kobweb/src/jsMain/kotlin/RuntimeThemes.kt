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
import org.w3c.dom.HTMLMetaElement
import org.w3c.dom.HTMLStyleElement
import xyz.malefic.kutint.KutintTheme
import xyz.malefic.kutint.Palette
import xyz.malefic.kutint.PaletteDefinition
import xyz.malefic.kutint.isKutintDark

/**
 * The runtime half of the setup: provides [kutint]'s palette to the whole page without a wrapper element, and keeps the
 * page in step with it as it changes (e.g. `palette.primary = ...`):
 *
 * - the palette's `--kutint-<name>` variables on the document root, for both color modes, so
 *   `AdaptiveColor.variable` and the Kutint styles resolve anywhere;
 * - with a [KutintKobweb.silk] mapping, Silk's widget CSS variables (`--silk-*`), so Silk widgets follow too (all
 *   but the few colors Silk reads from its startup palettes; see [installKutint]);
 * - the [KutintPage.themeColor] meta tag, for the current color mode.
 *
 * Put this once, near the root of your app (inside `SilkApp`), instead of [PaletteDefinition.Provide], and call
 * [installKutint] with the same [kutint] at startup. Colors follow Silk's `ColorMode`. A [PaletteDefinition.Provide],
 * `KutintTheme` or [ProvideWithSilk] further down still overrides the variables for its subtree.
 *
 * ```
 * @App
 * @Composable
 * fun AppEntry(content: @Composable () -> Unit) {
 *     SilkApp {
 *         AppTheme.ProvideGlobally(kutint) {
 *             Surface(SmoothColorStyle.toModifier().minHeight(100.vh)) { content() }
 *         }
 *     }
 * }
 * ```
 */
@Composable
fun <P : Palette> PaletteDefinition<P>.ProvideGlobally(
    kutint: KutintKobweb<P>,
    content: @Composable () -> Unit,
) {
    KutintGlobalVariables(kutint.palette, kutint.silk)
    kutint.page?.themeColor?.let { role -> KutintThemeColor(kutint.palette, role) }
    CompositionLocalProvider(local provides kutint.palette, content = content)
}

/**
 * Keeps [palette]'s `--kutint-<name>` variables (and, with [silk], Silk's `--silk-*` widget variables) up to date on
 * the document root.
 */
@Composable
internal fun <P : Palette> KutintGlobalVariables(
    palette: P,
    silk: (KutintSilkPaletteScope<P>.() -> Unit)?,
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
 * Keeps `<meta name="theme-color">` set to the palette color [role] for the current color mode, reusing an existing
 * tag if there is one (and restoring its content when this leaves composition).
 */
@Composable
internal fun KutintThemeColor(
    palette: Palette,
    role: String,
) {
    val value = palette.colors[role]?.resolve(ColorMode.current.isDark)?.toHex() ?: return
    val meta =
        remember {
            document.querySelector("meta[name='theme-color']") as HTMLMetaElement?
                ?: (document.createElement("meta") as HTMLMetaElement).apply { name = "theme-color" }
        }
    DisposableEffect(meta) {
        val created = meta.parentNode == null
        val original = meta.content
        if (created) document.head?.appendChild(meta)
        onDispose { if (created) meta.remove() else meta.content = original }
    }
    SideEffect {
        if (meta.content != value) meta.content = value
    }
}

/**
 * Like [PaletteDefinition.Provide], but also applies [silk] to Silk's widget CSS variables (`--silk-*`) for this
 * subtree, so Silk widgets inside it use [palette]: for example, a section of the page with its own brand colors.
 *
 * Only the entries Silk reads through CSS variables can change this way; the rest are only set at startup by [installKutint].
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
