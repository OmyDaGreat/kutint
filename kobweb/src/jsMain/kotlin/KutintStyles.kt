package xyz.malefic.kutint.kobweb

import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.border
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.px
import xyz.malefic.kutint.SeedPalette
import xyz.malefic.kutint.SeedTheme
import xyz.malefic.kutint.variable

// Color-only utility styles for the SeedPalette roles. They set nothing but colors, so they combine with your own
// layout styles, e.g. `KutintSurfaceStyle.toModifier().then(MyCardStyle.toModifier())`.
//
// Each one reads a `--kutint-<role>` variable with no fallback, so it needs a palette with SeedPalette's role names
// (any SeedPalette subclass) whose variables are set by `ProvideGlobally`, `registerKutintVariables`, or a
// `Provide` / `KutintTheme` wrapper. Where a variable is missing, the property is simply left unset.
//
// Being public top-level `CssStyle`s in a Kobweb library, they are registered automatically in any Kobweb app that
// depends on kutint-kobweb.

private val roles: SeedPalette get() = SeedTheme.static

/** `background` behind `onBackground` text. */
val KutintBackgroundStyle =
    CssStyle.base {
        Modifier.backgroundColor(roles.background.variable).color(roles.onBackground.variable)
    }

/** `surface` behind `onSurface` text. */
val KutintSurfaceStyle =
    CssStyle.base {
        Modifier.backgroundColor(roles.surface.variable).color(roles.onSurface.variable)
    }

/** `primary` behind `onPrimary` text. */
val KutintPrimaryStyle =
    CssStyle.base {
        Modifier.backgroundColor(roles.primary.variable).color(roles.onPrimary.variable)
    }

/** `primaryContainer` behind `onPrimaryContainer` text. */
val KutintPrimaryContainerStyle =
    CssStyle.base {
        Modifier.backgroundColor(roles.primaryContainer.variable).color(roles.onPrimaryContainer.variable)
    }

/** `secondary` behind `onSecondary` text. */
val KutintSecondaryStyle =
    CssStyle.base {
        Modifier.backgroundColor(roles.secondary.variable).color(roles.onSecondary.variable)
    }

/** `secondaryContainer` behind `onSecondaryContainer` text. */
val KutintSecondaryContainerStyle =
    CssStyle.base {
        Modifier.backgroundColor(roles.secondaryContainer.variable).color(roles.onSecondaryContainer.variable)
    }

/** `error`-colored text, e.g. for validation messages. */
val KutintErrorTextStyle = CssStyle.base { Modifier.color(roles.error.variable) }

/** A 1px `outline`-colored border. */
val KutintOutlinedStyle = CssStyle.base { Modifier.border(1.px, LineStyle.Solid, roles.outline.variable) }
