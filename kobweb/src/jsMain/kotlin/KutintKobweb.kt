package xyz.malefic.kutint.kobweb

import com.varabyte.kobweb.silk.init.InitSilkContext
import com.varabyte.kobweb.silk.init.layer
import com.varabyte.kobweb.silk.style.layer.SilkLayer
import xyz.malefic.kutint.Palette

/**
 * How a Kutint palette themes a Kobweb site. Build it once and pass it to both halves of the setup:
 * [installKutint] at startup and [ProvideGlobally] at the root of the app, so they can't drift apart.
 *
 * ```
 * val kutint = KutintKobweb(appPalette) { applySeedDefaults() }
 *
 * @InitSilk
 * fun initKutint(ctx: InitSilkContext) = ctx.installKutint(kutint)
 *
 * // In your @App composable, inside SilkApp:
 * AppTheme.ProvideGlobally(kutint) { content() }
 * ```
 *
 * @property palette The palette to theme the site with.
 * @property page Which palette colors to use for the page itself, or `null` to leave the page alone.
 * @property contrastCheck Startup check for hard-to-read color pairs, reported in the browser console; only on
 *   localhost by default. `null` turns it off. See [KutintContrastCheck].
 * @property silk The mapping onto Silk's palette entries, so Silk widgets use the palette, e.g.
 *   `{ applySeedDefaults() }` for a `SeedPalette`; `null` to leave Silk's colors alone. It starts from an empty Silk
 *   palette, so set entries rather than reading them.
 */
class KutintKobweb<P : Palette>(
    val palette: P,
    val page: KutintPage? = KutintPage(),
    val contrastCheck: KutintContrastCheck? = KutintContrastCheck(),
    val silk: (KutintSilkPaletteScope<P>.() -> Unit)? = null,
)

/**
 * Which palette colors theme the page itself, by palette color name. The defaults are `SeedPalette`'s roles; pass
 * `null` for any part you want to leave alone (or handle yourself).
 *
 * @property background Background of `<html>`, which is also what shows past the ends of the page and behind content
 *   shorter than the window. Without it, that area stays the browser's white.
 * @property text Default text color of the page.
 * @property accent CSS `accent-color` of the page, which tints native checkboxes, radio buttons, range sliders and
 *   progress bars. (Silk's own `Checkbox` and `Switch` take their colors from the Silk mapping instead.)
 * @property themeColor The `<meta name="theme-color">` value, which mobile browsers use to tint their toolbar and
 *   status bar. Kept up to date by [ProvideGlobally] for the current color mode; it replaces the content of an
 *   existing `theme-color` meta tag, so set this to `null` to keep your own.
 */
data class KutintPage(
    val background: String? = "background",
    val text: String? = "onBackground",
    val accent: String? = "primary",
    val themeColor: String? = background,
)

/**
 * The startup half of the setup, for your `@InitSilk` function. Everything here is part of the stylesheet or of Silk's
 * theme, so it is in place from the first paint, including in exported pages before any JavaScript runs:
 *
 * - a snapshot of the palette's `--kutint-<name>` CSS variables, on `:root` and Silk's `.silk-light` / `.silk-dark`;
 * - the [KutintKobweb.page] colors on `<html>` (except `theme-color`, which [ProvideGlobally] maintains), in Silk's
 *   low-priority `base` layer so an `html` style of your own wins;
 * - the [KutintKobweb.silk] mapping, applied to Silk's palettes. This is the only way to set the few Silk colors that
 *   Silk reads straight from its palettes (`button.focus`, the switch's on/off backgrounds, the selected-tab colors,
 *   the callout colors), which are fixed after startup.
 *
 * Finally, [KutintKobweb.contrastCheck] reports hard-to-read color pairs in the browser console (on localhost by
 * default).
 *
 * The snapshot doesn't follow later palette changes; [ProvideGlobally] does.
 */
fun <P : Palette> InitSilkContext.installKutint(kutint: KutintKobweb<P>) {
    stylesheet.registerKutintVariables(kutint.palette)
    kutint.page?.let { page -> stylesheet.layer(SilkLayer.BASE) { registerKutintPage(page) } }
    kutint.silk?.let { theme.palettes.syncKutint(kutint.palette, it) }
    kutint.contrastCheck?.takeIf { it.shouldRun() }?.let { warnAboutContrast(contrastReport(kutint, theme.palettes, it)) }
}
