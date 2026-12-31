package xyz.malefic.kutint.material3

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Animates every color of [target], so switching color mode or changing the palette fades between schemes instead of
 * jumping. [ProvideMaterial] uses this when [KutintMaterial.animation] is set.
 *
 * @param target The scheme to animate toward.
 * @param animationSpec How each color animates.
 */
@Composable
fun animateColorScheme(
    target: ColorScheme,
    animationSpec: AnimationSpec<Color> = spring(),
): ColorScheme =
    target.withRoles { role, color ->
        animateColorAsState(color, animationSpec, label = role).value
    }
