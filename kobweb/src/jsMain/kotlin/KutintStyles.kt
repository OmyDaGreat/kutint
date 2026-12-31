package xyz.malefic.kutint.kobweb

import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import xyz.malefic.kutint.SeedPalette
import xyz.malefic.kutint.SeedTheme
import xyz.malefic.kutint.variable

// Color-pair utility styles for SeedPalette's accent roles; page and surface colors come from `KutintPage` and Silk's
// `Surface`. They set nothing but colors, so they combine with your own layout styles, e.g. `KutintPrimaryStyle.toModifier().then(MyBadgeStyle.toModifier())`.
//
// Each one reads a `--kutint-<role>` variable with no fallback, so it needs a palette with SeedPalette's role names
// (any SeedPalette subclass) whose variables are set by `installKutint` / `ProvideGlobally`, or a `Provide` /
// `KutintTheme` wrapper. Where a variable is missing, the property is simply left unset.
//
// Being public top-level `CssStyle`s in a Kobweb library, they are registered automatically in any Kobweb app that
// depends on kutint-kobweb.

private val roles: SeedPalette get() = SeedTheme.static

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
