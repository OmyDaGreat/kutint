package xyz.malefic.kutint.kobweb

import com.varabyte.kobweb.compose.css.Cursor
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.TextDecorationLine
import com.varabyte.kobweb.compose.css.Transition
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.border
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.cursor
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.opacity
import com.varabyte.kobweb.compose.ui.modifiers.outline
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.textDecorationLine
import com.varabyte.kobweb.compose.ui.modifiers.transition
import com.varabyte.kobweb.silk.style.ComponentKind
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.addVariant
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.selectors.active
import com.varabyte.kobweb.silk.style.selectors.focusVisible
import com.varabyte.kobweb.silk.style.selectors.hover
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.ms
import org.jetbrains.compose.web.css.px
import xyz.malefic.kutint.SeedPalette
import xyz.malefic.kutint.SeedTheme

// Ready-made styles built on the `--kutint-*` variables of the SeedPalette roles (primary, onPrimary, surface, ...).
//
// They work with any SeedPalette subclass once its variables are present, either globally via
// `registerKutintVariables` / `installKutint`, or under a `KutintTheme` / `PaletteDefinition.Provide` wrapper. With no
// variables at all they fall back to SeedTheme's default colors for the current color mode.
//
// Being public top-level `CssStyle`s in a Kobweb library, they are registered automatically in any Kobweb app that
// depends on kutint-kobweb; use them with `KutintCardStyle.toModifier()`.

private val seed: SeedPalette get() = SeedTheme.static

/** `background` behind `onBackground` text. */
val KutintBackgroundStyle =
    CssStyle.base {
        Modifier
            .backgroundColor(kutintColor("background", seed.background))
            .color(kutintColor("onBackground", seed.onBackground))
    }

/** `surface` behind `onSurface` text. */
val KutintSurfaceStyle =
    CssStyle.base {
        Modifier
            .backgroundColor(kutintColor("surface", seed.surface))
            .color(kutintColor("onSurface", seed.onSurface))
    }

/** `primary` behind `onPrimary` text. */
val KutintPrimaryStyle =
    CssStyle.base {
        Modifier
            .backgroundColor(kutintColor("primary", seed.primary))
            .color(kutintColor("onPrimary", seed.onPrimary))
    }

/** `primaryContainer` behind `onPrimaryContainer` text. */
val KutintPrimaryContainerStyle =
    CssStyle.base {
        Modifier
            .backgroundColor(kutintColor("primaryContainer", seed.primaryContainer))
            .color(kutintColor("onPrimaryContainer", seed.onPrimaryContainer))
    }

/** `secondary` behind `onSecondary` text. */
val KutintSecondaryStyle =
    CssStyle.base {
        Modifier
            .backgroundColor(kutintColor("secondary", seed.secondary))
            .color(kutintColor("onSecondary", seed.onSecondary))
    }

/** `secondaryContainer` behind `onSecondaryContainer` text. */
val KutintSecondaryContainerStyle =
    CssStyle.base {
        Modifier
            .backgroundColor(kutintColor("secondaryContainer", seed.secondaryContainer))
            .color(kutintColor("onSecondaryContainer", seed.onSecondaryContainer))
    }

/** `error`-colored text, e.g. for validation messages. */
val KutintErrorTextStyle = CssStyle.base { Modifier.color(kutintColor("error", seed.error)) }

/** A 1px `outline`-colored border. */
val KutintOutlinedStyle = CssStyle.base { Modifier.border(1.px, LineStyle.Solid, kutintColor("outline", seed.outline)) }

/** A rounded, padded `surface` container with an `outline` border. */
val KutintCardStyle =
    CssStyle.base {
        Modifier
            .backgroundColor(kutintColor("surface", seed.surface))
            .color(kutintColor("onSurface", seed.onSurface))
            .border(1.px, LineStyle.Solid, kutintColor("outline", seed.outline))
            .borderRadius(0.75.cssRem)
            .padding(1.cssRem)
    }

/** `primary`-colored text links, underlined on hover, `secondary` focus ring. */
val KutintLinkStyle =
    CssStyle {
        base {
            Modifier
                .color(kutintColor("primary", seed.primary))
                .textDecorationLine(TextDecorationLine.None)
        }
        hover { Modifier.textDecorationLine(TextDecorationLine.Underline) }
        focusVisible { Modifier.outline(2.px, LineStyle.Solid, kutintColor("secondary", seed.secondary)) }
    }

/** Kind for [KutintButtonStyle] and its variants. */
sealed interface KutintButtonKind : ComponentKind

/**
 * A filled `primary` button, for use on plain HTML buttons or any clickable element:
 * `Button(KutintButtonStyle.toModifier(TonalKutintButtonVariant).toAttrs()) { ... }`.
 */
val KutintButtonStyle =
    CssStyle<KutintButtonKind> {
        base {
            Modifier
                .backgroundColor(kutintColor("primary", seed.primary))
                .color(kutintColor("onPrimary", seed.onPrimary))
                .border(0.px)
                .borderRadius(0.5.cssRem)
                .padding(0.5.cssRem, 1.cssRem)
                .fontWeight(FontWeight.Medium)
                .cursor(Cursor.Pointer)
                .transition(Transition.of("opacity", 150.ms))
        }
        hover { Modifier.opacity(0.9) }
        active { Modifier.opacity(0.8) }
        focusVisible { Modifier.outline(2.px, LineStyle.Solid, kutintColor("outline", seed.outline)) }
    }

/** A [KutintButtonStyle] variant on `secondaryContainer`, for less prominent actions. */
val TonalKutintButtonVariant =
    KutintButtonStyle.addVariant {
        base {
            Modifier
                .backgroundColor(kutintColor("secondaryContainer", seed.secondaryContainer))
                .color(kutintColor("onSecondaryContainer", seed.onSecondaryContainer))
        }
    }

/** A transparent [KutintButtonStyle] variant with an `outline` border and `primary` text. */
val OutlinedKutintButtonVariant =
    KutintButtonStyle.addVariant {
        base {
            Modifier
                .backgroundColor(Colors.Transparent)
                .color(kutintColor("primary", seed.primary))
                .border(1.px, LineStyle.Solid, kutintColor("outline", seed.outline))
        }
    }
