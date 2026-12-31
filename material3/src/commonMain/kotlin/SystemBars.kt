package xyz.malefic.kutint.material3

import androidx.compose.runtime.Composable

/**
 * Keeps the system bar icons readable: dark icons on a light background, light icons on a dark one. Only Android has
 * system bars that the app draws behind; elsewhere this does nothing.
 */
@Composable
internal expect fun SystemBarsEffect(lightBackground: Boolean)
