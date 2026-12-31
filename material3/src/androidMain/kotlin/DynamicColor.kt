package xyz.malefic.kutint.material3

import android.content.Context
import android.os.Build
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * A [ColorSchemePalette] from Android's wallpaper-based dynamic colors (Material You), or `null` before Android 12,
 * where they don't exist.
 *
 * ```
 * val palette = rememberDynamicColorSchemePalette() ?: AppTheme.default
 * ```
 */
fun dynamicColorSchemePalette(context: Context): ColorSchemePalette? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        ColorSchemePalette(dynamicLightColorScheme(context), dynamicDarkColorScheme(context))
    } else {
        null
    }

/** [dynamicColorSchemePalette] for the current context, remembered across recompositions. */
@Composable
fun rememberDynamicColorSchemePalette(): ColorSchemePalette? {
    val context = LocalContext.current
    return remember(context) { dynamicColorSchemePalette(context) }
}
