package xyz.malefic.kutint

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable

/**
 * Follows the operating system's light/dark setting. To drive dark mode from an in-app toggle instead, pass `isDark`
 * to [KutintTheme] / [PaletteDefinition.Provide], or provide [LocalKutintDarkMode].
 */
@Composable
internal actual fun platformIsDark(): Boolean = isSystemInDarkTheme()

@Composable
internal actual fun <P : Palette> PlatformTheme(
    palette: P,
    isDark: Boolean,
    content: @Composable () -> Unit,
) = content()
