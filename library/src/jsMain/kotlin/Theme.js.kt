package xyz.malefic.kutint

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.StyleVariable
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.setVariable
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.CssStyleScopeBase
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import org.jetbrains.compose.web.css.CSSColorValue
import org.jetbrains.compose.web.css.DisplayStyle

@Composable
internal actual fun platformIsDark(): Boolean = ColorMode.current.isDark

/**
 * Mirrors every palette color to a `--kutint-<name>` CSS variable on a `display: contents` wrapper.
 */
@Composable
internal actual fun <P : Palette> PlatformTheme(
    palette: P,
    isDark: Boolean,
    content: @Composable () -> Unit,
) {
    val rootModifier =
        Modifier
            .display(DisplayStyle.Contents)
            .run {
                palette.colors.entries.fold(this) { acc, (name, color) ->
                    acc.setVariable(StyleVariable.PropertyValue<CSSColorValue>("kutint-$name"), color.resolve(isDark))
                }
            }

    Box(rootModifier) { content() }
}

/**
 * The color to use in the current color mode as a CSS variable or literal.
 *
 * For use within [CssStyle] blocks.
 */
context(scope: CssStyleScopeBase)
val AdaptiveColor.variable: CSSColorValue
    get() =
        if (name != null) {
            StyleVariable.PropertyValue<CSSColorValue>("kutint-$name").value(null)
        } else {
            resolve(scope.colorMode.isDark)
        }
