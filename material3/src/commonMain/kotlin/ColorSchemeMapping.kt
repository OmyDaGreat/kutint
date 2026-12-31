package xyz.malefic.kutint.material3

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import xyz.malefic.kutint.AdaptiveColor
import xyz.malefic.kutint.Kutint
import xyz.malefic.kutint.Palette
import xyz.malefic.kutint.SeedPalette
import xyz.malefic.kutint.composeColor

/**
 * Receiver for mapping a Kutint palette onto a Material 3 [ColorScheme]. The mapping runs for one color mode at a time
 * and builds up [scheme], which starts as Material's default light or dark scheme.
 *
 * ```
 * {
 *     applySeedDefaults()
 *     scheme = scheme.copy(tertiary = palette.accent.material)
 * }
 * ```
 *
 * @property palette The Kutint palette being mapped.
 * @property isDark Whether the dark scheme is being built.
 */
class KutintMaterialScope<out P : Palette> internal constructor(
    val palette: P,
    val isDark: Boolean,
) {
    /** The scheme being built; replace it, e.g. with `scheme.copy(...)`. */
    var scheme: ColorScheme = if (isDark) darkColorScheme() else lightColorScheme()

    /** This adaptive color's variant for the mode being built. */
    val AdaptiveColor.resolved: Kutint<*> get() = resolve(isDark)

    /** This adaptive color's variant for the mode being built, as a Compose [Color] ready for [scheme]. */
    val AdaptiveColor.material: Color get() = resolve(isDark).composeColor

    /** The palette color named [role] for the mode being built, or `null` if the palette has no such color. */
    fun role(role: String): Kutint<*>? = palette.colors[role]?.resolve(isDark)
}

/**
 * Builds a Material 3 [ColorScheme] for one color mode from this palette, using [mapping].
 *
 * @param isDark Whether to build the dark scheme.
 * @param mapping How the palette maps onto the scheme, e.g. `{ applySeedDefaults() }` for a [SeedPalette] or
 *   `{ applyMatchingRoles() }` for any palette.
 */
fun <P : Palette> P.toColorScheme(
    isDark: Boolean,
    mapping: KutintMaterialScope<P>.() -> Unit,
): ColorScheme = KutintMaterialScope(this, isDark).apply(mapping).scheme

/**
 * Uses every palette color whose name is a [ColorScheme] role (`primary`, `surfaceContainerHigh`, ...; see
 * [ColorSchemeRoles]) for that role, and leaves the other roles as they are. Works with any palette.
 */
fun KutintMaterialScope<Palette>.applyMatchingRoles() {
    scheme = scheme.withRoles { name, current -> role(name)?.composeColor ?: current }
}

/**
 * The default mapping from a [SeedPalette] onto all 48 [ColorScheme] roles.
 *
 * Palette colors named after a role are used directly, so the 14 seed roles map one-to-one, and a subclass that adds
 * e.g. `var tertiary by color(...)` or `var surfaceContainerHigh by color(...)` gets those used too. Every other role
 * is derived from the palette:
 *
 * - `tertiary` roles from a third seed, the primary seed rotated by 60°, built the way `SeedPalette` builds `secondary`;
 * - `onX` roles as the best contrast (black or white) for their `X`;
 * - `errorContainer` by lightening (light) or darkening (dark) `error`;
 * - `inversePrimary` / `inverseSurface` / `inverseOnSurface` from the opposite mode or the swapped surface colors;
 * - `surfaceVariant`, `outlineVariant`, `surfaceDim` / `surfaceBright` and the `surfaceContainer*` levels by blending
 *   `surface` toward `onSurface` (or `outline`) in small steps;
 * - the `*Fixed` roles from the light container colors, which keep the same value in both modes.
 *
 * `scrim` stays Material's black. Override anything afterwards with `scheme = scheme.copy(...)`.
 */
fun KutintMaterialScope<SeedPalette>.applySeedDefaults() {
    val derived = seedDerivedRoles(palette, isDark)
    scheme = scheme.withRoles { name, current -> (role(name) ?: derived[name])?.composeColor ?: current }
}

private fun seedDerivedRoles(
    p: SeedPalette,
    isDark: Boolean,
): Map<String, Kutint<*>> {
    fun AdaptiveColor.r() = resolve(isDark)

    val surface = p.surface.r()
    val onSurface = p.onSurface.r()
    val outline = p.outline.r()
    val error = p.error.r()

    fun towardOnSurface(amount: Float) = surface.blend(onSurface, amount)

    val tertiarySeed = p.primarySeed.hueRotate(60)
    val tertiary = if (isDark) tertiarySeed.lighten(0.2f) else tertiarySeed
    val tertiaryContainer = tertiarySeed.lighten(0.4f).let { if (isDark) it.darken(0.1f) else it }
    val errorContainer = if (isDark) error.darken(0.45f) else error.lighten(0.45f)
    val surfaceVariant = surface.blend(outline, 0.2f)

    val primaryFixed = p.primaryContainer.light
    val secondaryFixed = p.secondaryContainer.light
    val tertiaryFixed = tertiarySeed.lighten(0.4f)

    return buildMap {
        put("inversePrimary", p.primary.resolve(!isDark))
        put("tertiary", tertiary)
        put("onTertiary", tertiary.contrast())
        put("tertiaryContainer", tertiaryContainer)
        put("onTertiaryContainer", tertiaryContainer.contrast())
        put("surfaceVariant", surfaceVariant)
        put("onSurfaceVariant", onSurface.blend(surfaceVariant, 0.25f))
        put("surfaceTint", p.primary.r())
        put("inverseSurface", onSurface)
        put("inverseOnSurface", surface)
        put("onError", error.contrast())
        put("errorContainer", errorContainer)
        put("onErrorContainer", errorContainer.contrast())
        put("outlineVariant", outline.blend(surface, 0.5f))
        put("surfaceBright", if (isDark) towardOnSurface(0.14f) else surface)
        put("surfaceDim", if (isDark) surface else towardOnSurface(0.10f))
        put("surfaceContainerLowest", if (isDark) surface.shade(0.3f) else surface.tint(0.6f))
        put("surfaceContainerLow", towardOnSurface(0.03f))
        put("surfaceContainer", towardOnSurface(0.06f))
        put("surfaceContainerHigh", towardOnSurface(0.09f))
        put("surfaceContainerHighest", towardOnSurface(0.12f))
        putFixed("primary", primaryFixed)
        putFixed("secondary", secondaryFixed)
        putFixed("tertiary", tertiaryFixed)
    }
}

private fun MutableMap<String, Kutint<*>>.putFixed(
    prefix: String,
    fixed: Kutint<*>,
) {
    val on = fixed.contrast()
    put("${prefix}Fixed", fixed)
    put("${prefix}FixedDim", fixed.darken(0.1f))
    put("on${prefix.replaceFirstChar(Char::uppercase)}Fixed", on)
    put("on${prefix.replaceFirstChar(Char::uppercase)}FixedVariant", on.blend(fixed, 0.25f))
}
