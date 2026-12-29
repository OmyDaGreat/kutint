package xyz.malefic.kutint

import androidx.compose.runtime.Composable

/**
 * Desktop has no built-in dark-mode signal without Compose Foundation; pass `isDark` to [KutintTheme] or provide
 * [LocalKutintDarkMode] (e.g. from `isSystemInDarkTheme()`).
 */
@Composable
internal actual fun platformIsDark(): Boolean = false

@Composable
internal actual fun <P : Palette> PlatformTheme(
    palette: P,
    isDark: Boolean,
    content: @Composable () -> Unit,
) = content()
