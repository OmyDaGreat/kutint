package xyz.malefic.kutint.kobweb

import com.varabyte.kobweb.compose.ui.graphics.Color
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.silk.init.InitSilkContext
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import com.varabyte.kobweb.silk.theme.colors.palette.MutablePalette
import com.varabyte.kobweb.silk.theme.colors.palette.MutablePalettes
import com.varabyte.kobweb.silk.theme.colors.palette.background
import com.varabyte.kobweb.silk.theme.colors.palette.border
import com.varabyte.kobweb.silk.theme.colors.palette.button
import com.varabyte.kobweb.silk.theme.colors.palette.checkbox
import com.varabyte.kobweb.silk.theme.colors.palette.focusOutline
import com.varabyte.kobweb.silk.theme.colors.palette.input
import com.varabyte.kobweb.silk.theme.colors.palette.link
import com.varabyte.kobweb.silk.theme.colors.palette.overlay
import com.varabyte.kobweb.silk.theme.colors.palette.placeholder
import com.varabyte.kobweb.silk.theme.colors.palette.switch
import com.varabyte.kobweb.silk.theme.colors.palette.tab
import com.varabyte.kobweb.silk.theme.colors.palette.tooltip
import xyz.malefic.kutint.AdaptiveColor
import xyz.malefic.kutint.Kutint
import xyz.malefic.kutint.Palette
import xyz.malefic.kutint.SeedPalette
import xyz.malefic.kutint.color
import com.varabyte.kobweb.silk.theme.colors.palette.color as silkColor

/**
 * Receiver for mapping a Kutint palette onto one of Silk's palettes (light or dark). The mapping block runs once per
 * color mode.
 *
 * @property palette The Kutint palette being synced.
 * @property silk The Silk palette for [colorMode], e.g. `silk.background = ...`, `silk.button.default = ...`.
 * @property colorMode The color mode of [silk].
 */
class KutintSilkPaletteScope<out P : Palette> internal constructor(
    val palette: P,
    val silk: MutablePalette,
    val colorMode: ColorMode,
) {
    /** Whether [silk] is the dark palette. */
    val isDark: Boolean get() = colorMode.isDark

    /** This adaptive color's variant for [colorMode]. */
    val AdaptiveColor.resolved: Kutint<*> get() = resolve(isDark)

    /** This adaptive color's variant for [colorMode], as a Kobweb [Color] ready to assign to a Silk palette entry. */
    val AdaptiveColor.silk: Color get() = resolve(isDark).color
}

/**
 * Writes colors from [palette] into these Silk palettes, so Silk widgets (`Button`, `Link`, `Switch`, `Tabs`, ...)
 * pick up Kutint colors. [mapping] runs once for the light and once for the dark palette.
 *
 * Silk freezes its palettes after startup, so this is a one-time sync. To have Silk widgets follow runtime palette
 * changes, pass the same mapping to [ProvideGlobally] (whole page) or [ProvideWithSilk] (one subtree); they update the
 * entries Silk reads through CSS variables, which is most of them.
 *
 * Call it from your own `@InitSilk` function:
 *
 * ```
 * @InitSilk
 * fun initKutint(ctx: InitSilkContext) {
 *     ctx.theme.palettes.syncKutint(AppTheme.default) {
 *         applySeedDefaults()                 // only for SeedPalette subclasses
 *         silk.link.visited = palette.accent.silk
 *     }
 * }
 * ```
 */
fun <P : Palette> MutablePalettes.syncKutint(
    palette: P,
    mapping: KutintSilkPaletteScope<P>.() -> Unit,
) {
    KutintSilkPaletteScope(palette, light, ColorMode.LIGHT).mapping()
    KutintSilkPaletteScope(palette, dark, ColorMode.DARK).mapping()
}

/**
 * Writes a [SeedPalette] into these Silk palettes using [applySeedDefaults].
 */
fun MutablePalettes.syncKutint(palette: SeedPalette) = syncKutint(palette) { applySeedDefaults() }

/**
 * The default mapping from [SeedPalette] roles to Silk's palette entries:
 *
 * | Silk entry | Kutint role |
 * |---|---|
 * | `background` / `color` | `background` / `onBackground` |
 * | `border` | `outline` |
 * | `focusOutline` | `primary` at 50% alpha |
 * | `overlay` | `onBackground` at 50% alpha |
 * | `placeholder` | `onSurface` at 60% alpha |
 * | `button` | `surface` tinted toward `onSurface` (8% / 14% hover / 20% pressed), `primary` focus |
 * | `link` | `primary`, `secondary` visited |
 * | `checkbox` | `primary` background, `onPrimary` check |
 * | `input` | `primary` hover border, `error` invalid border, `surface`-tinted fills |
 * | `switch` | `primary` on, `outline` off, `onPrimary` thumb |
 * | `tab` | `onSurface` on `surface`, `primary` selected |
 * | `tooltip` | `surface` on `onSurface` |
 *
 * Silk's `callout` colors are left as they are. Buttons stay neutral because Silk draws their text in the palette's
 * `color`, which is only guaranteed to contrast with surface-like colors.
 */
fun KutintSilkPaletteScope<SeedPalette>.applySeedDefaults() {
    val p = palette
    val surface = p.surface.resolved
    val onSurface = p.onSurface.resolved
    val primary = p.primary.resolved
    val onPrimary = p.onPrimary.resolved

    silk.background = p.background.silk
    silk.silkColor = p.onBackground.silk
    silk.border = p.outline.silk
    silk.focusOutline = primary.withAlpha(0.5f).color
    silk.overlay =
        p.onBackground.resolved
            .withAlpha(0.5f)
            .color
    silk.placeholder = onSurface.withAlpha(0.6f).color

    silk.button.set(
        default = surface.blend(onSurface, 0.08f).color,
        hover = surface.blend(onSurface, 0.14f).color,
        focus = primary.color,
        pressed = surface.blend(onSurface, 0.20f).color,
    )
    silk.link.set(default = primary.color, visited = p.secondary.silk)
    silk.checkbox.set(
        background = primary.color,
        hover = primary.blend(onPrimary, 0.12f).color,
        color = onPrimary.color,
    )
    silk.input.set(
        hoveredBorder = primary.color,
        invalidBorder = p.error.silk,
        filled = surface.blend(onSurface, 0.06f).color,
        filledHover = surface.blend(onSurface, 0.10f).color,
        filledFocus = Colors.Transparent,
    )
    silk.switch.set(backgroundOn = primary.color, backgroundOff = p.outline.silk, thumb = onPrimary.color)
    silk.tab.set(
        color = onSurface.color,
        background = surface.color,
        selectedColor = primary.color,
        hover = surface.blend(onSurface, 0.08f).color,
        pressed = surface.blend(onSurface, 0.16f).color,
        disabled = onSurface.withAlpha(0.38f).color,
    )
    silk.tooltip.set(background = onSurface.color, color = surface.color)
}

/**
 * One-call startup setup for a Kobweb site: writes a snapshot of [palette]'s `--kutint-*` variables to the global
 * stylesheet (see [registerKutintVariables]), paints the page background with them (see
 * [registerKutintPageBackground]) and, if [syncSilk] is given, syncs it into Silk's palettes (see [syncKutint]). All
 * of it is in place from the first paint. Pair it with [ProvideGlobally] to follow runtime changes.
 *
 * ```
 * @InitSilk
 * fun initKutint(ctx: InitSilkContext) {
 *     ctx.installKutint(AppTheme.default) { applySeedDefaults() }
 * }
 * ```
 *
 * @param pageBackground Whether to paint `<html>` with the palette's `background` / `onBackground` roles. Turn it off
 *   for palettes without those roles, and call [registerKutintPageBackground] with your own role names instead.
 */
fun <P : Palette> InitSilkContext.installKutint(
    palette: P,
    pageBackground: Boolean = true,
    syncSilk: (KutintSilkPaletteScope<P>.() -> Unit)? = null,
) {
    registerKutintVariables(palette)
    if (pageBackground) registerKutintPageBackground()
    if (syncSilk != null) theme.palettes.syncKutint(palette, syncSilk)
}

/**
 * One-call setup for a [SeedPalette]: writes its `--kutint-*` variables to the global stylesheet, paints the page
 * background with them, and syncs it into Silk's palettes with [applySeedDefaults].
 */
fun InitSilkContext.installKutint(palette: SeedPalette) = installKutint(palette) { applySeedDefaults() }
