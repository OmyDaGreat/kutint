package xyz.malefic.kutint.material3

import androidx.compose.material3.ColorScheme
import xyz.malefic.kutint.SeedPalette
import xyz.malefic.kutint.color
import xyz.malefic.kutint.kutint
import xyz.malefic.kutint.with

/**
 * A Kutint palette holding all 48 roles of a light and a dark Material 3 [ColorScheme], e.g. an app's existing
 * Material theme or Android's wallpaper-based dynamic colors (see `dynamicColorSchemePalette`).
 *
 * It is a [SeedPalette] (seeded from the light `primary` / `secondary`), so it works anywhere a `SeedPalette` does,
 * including `applySeedDefaults()`, which then uses all 48 of its roles directly. Like any Kutint palette, its colors
 * can be changed afterwards and the change reaches everything reading them.
 *
 * @param light The light scheme.
 * @param dark The dark scheme.
 */
class ColorSchemePalette(
    light: ColorScheme,
    dark: ColorScheme,
) : SeedPalette(light.primary.kutint, light.secondary.kutint) {
    var inversePrimary by color(light.inversePrimary.kutint, dark.inversePrimary.kutint)
    var tertiary by color(light.tertiary.kutint, dark.tertiary.kutint)
    var onTertiary by color(light.onTertiary.kutint, dark.onTertiary.kutint)
    var tertiaryContainer by color(light.tertiaryContainer.kutint, dark.tertiaryContainer.kutint)
    var onTertiaryContainer by color(light.onTertiaryContainer.kutint, dark.onTertiaryContainer.kutint)
    var surfaceVariant by color(light.surfaceVariant.kutint, dark.surfaceVariant.kutint)
    var onSurfaceVariant by color(light.onSurfaceVariant.kutint, dark.onSurfaceVariant.kutint)
    var surfaceTint by color(light.surfaceTint.kutint, dark.surfaceTint.kutint)
    var inverseSurface by color(light.inverseSurface.kutint, dark.inverseSurface.kutint)
    var inverseOnSurface by color(light.inverseOnSurface.kutint, dark.inverseOnSurface.kutint)
    var onError by color(light.onError.kutint, dark.onError.kutint)
    var errorContainer by color(light.errorContainer.kutint, dark.errorContainer.kutint)
    var onErrorContainer by color(light.onErrorContainer.kutint, dark.onErrorContainer.kutint)
    var outlineVariant by color(light.outlineVariant.kutint, dark.outlineVariant.kutint)
    var scrim by color(light.scrim.kutint, dark.scrim.kutint)
    var surfaceBright by color(light.surfaceBright.kutint, dark.surfaceBright.kutint)
    var surfaceDim by color(light.surfaceDim.kutint, dark.surfaceDim.kutint)
    var surfaceContainer by color(light.surfaceContainer.kutint, dark.surfaceContainer.kutint)
    var surfaceContainerHigh by color(light.surfaceContainerHigh.kutint, dark.surfaceContainerHigh.kutint)
    var surfaceContainerHighest by color(light.surfaceContainerHighest.kutint, dark.surfaceContainerHighest.kutint)
    var surfaceContainerLow by color(light.surfaceContainerLow.kutint, dark.surfaceContainerLow.kutint)
    var surfaceContainerLowest by color(light.surfaceContainerLowest.kutint, dark.surfaceContainerLowest.kutint)
    var primaryFixed by color(light.primaryFixed.kutint, dark.primaryFixed.kutint)
    var primaryFixedDim by color(light.primaryFixedDim.kutint, dark.primaryFixedDim.kutint)
    var onPrimaryFixed by color(light.onPrimaryFixed.kutint, dark.onPrimaryFixed.kutint)
    var onPrimaryFixedVariant by color(light.onPrimaryFixedVariant.kutint, dark.onPrimaryFixedVariant.kutint)
    var secondaryFixed by color(light.secondaryFixed.kutint, dark.secondaryFixed.kutint)
    var secondaryFixedDim by color(light.secondaryFixedDim.kutint, dark.secondaryFixedDim.kutint)
    var onSecondaryFixed by color(light.onSecondaryFixed.kutint, dark.onSecondaryFixed.kutint)
    var onSecondaryFixedVariant by color(light.onSecondaryFixedVariant.kutint, dark.onSecondaryFixedVariant.kutint)
    var tertiaryFixed by color(light.tertiaryFixed.kutint, dark.tertiaryFixed.kutint)
    var tertiaryFixedDim by color(light.tertiaryFixedDim.kutint, dark.tertiaryFixedDim.kutint)
    var onTertiaryFixed by color(light.onTertiaryFixed.kutint, dark.onTertiaryFixed.kutint)
    var onTertiaryFixedVariant by color(light.onTertiaryFixedVariant.kutint, dark.onTertiaryFixedVariant.kutint)

    init {
        primary = light.primary.kutint with dark.primary.kutint
        onPrimary = light.onPrimary.kutint with dark.onPrimary.kutint
        primaryContainer = light.primaryContainer.kutint with dark.primaryContainer.kutint
        onPrimaryContainer = light.onPrimaryContainer.kutint with dark.onPrimaryContainer.kutint
        secondary = light.secondary.kutint with dark.secondary.kutint
        onSecondary = light.onSecondary.kutint with dark.onSecondary.kutint
        secondaryContainer = light.secondaryContainer.kutint with dark.secondaryContainer.kutint
        onSecondaryContainer = light.onSecondaryContainer.kutint with dark.onSecondaryContainer.kutint
        background = light.background.kutint with dark.background.kutint
        onBackground = light.onBackground.kutint with dark.onBackground.kutint
        surface = light.surface.kutint with dark.surface.kutint
        onSurface = light.onSurface.kutint with dark.onSurface.kutint
        outline = light.outline.kutint with dark.outline.kutint
        error = light.error.kutint with dark.error.kutint
    }
}
