package xyz.malefic.kutint

import kotlin.math.roundToInt

/** WCAG AA minimum contrast ratio for normal-size text. */
const val WCAG_AA_TEXT = 4.5

/** WCAG AA minimum contrast ratio for large text and for non-text UI parts (icons, borders, focus rings). */
const val WCAG_AA_LARGE_TEXT = 3.0

/**
 * A foreground/background color pair whose contrast is below a minimum.
 *
 * @property foreground Name of the foreground (text) color.
 * @property background Name of the background color.
 * @property isDark Whether the pair failed in dark mode (`false`: light mode).
 * @property ratio The pair's WCAG contrast ratio, after compositing a translucent foreground over the background.
 * @property minimumRatio The ratio it had to reach.
 */
data class ContrastIssue(
    val foreground: String,
    val background: String,
    val isDark: Boolean,
    val ratio: Double,
    val minimumRatio: Double,
) {
    override fun toString(): String {
        val mode = if (isDark) "dark" else "light"
        val shown = (ratio * 100).roundToInt() / 100.0
        return "$foreground on $background ($mode): $shown:1, needs $minimumRatio:1"
    }
}

/**
 * The WCAG contrast ratio of [foreground] drawn over [background]. A translucent foreground is composited over the
 * background first, since that is the color actually seen; the background's own alpha is ignored.
 */
fun contrastRatioOver(
    foreground: Kutint<*>,
    background: Kutint<*>,
): Double {
    val seen = if (foreground.alpha < 1f) background.withAlpha(1f).blend(foreground.withAlpha(1f), foreground.alpha) else foreground
    return seen contrastRatio background.withAlpha(1f)
}

/**
 * Checks color [pairs] (foreground name to background name) in one color mode, looking colors up with [color]. Pairs
 * where either color is missing are skipped.
 *
 * This is the building block for checking colors outside a Kutint palette, such as the colors a palette was mapped
 * onto in a UI toolkit's theme.
 */
fun contrastIssues(
    pairs: List<Pair<String, String>>,
    isDark: Boolean,
    minimumRatio: Double = WCAG_AA_TEXT,
    color: (name: String) -> Kutint<*>?,
): List<ContrastIssue> =
    pairs.mapNotNull { (fg, bg) ->
        val foreground = color(fg) ?: return@mapNotNull null
        val background = color(bg) ?: return@mapNotNull null
        val ratio = contrastRatioOver(foreground, background)
        if (ratio < minimumRatio) ContrastIssue(fg, bg, isDark, ratio, minimumRatio) else null
    }

/**
 * The palette's text/background pairs by naming convention: every `onX` color paired with `x` (`onPrimary` with
 * `primary`, `onSurface` with `surface`, ...), where both exist.
 */
fun Palette.contrastPairs(): List<Pair<String, String>> {
    val names = colors.keys
    return names.mapNotNull { name ->
        if (name.length < 3 || !name.startsWith("on") || !name[2].isUpperCase()) return@mapNotNull null
        val background = name.substring(2).replaceFirstChar(Char::lowercaseChar)
        if (background in names) name to background else null
    }
}

/**
 * Checks this palette's color [pairs] in both color modes and returns those below [minimumRatio]. An empty list means
 * every pair is readable.
 *
 * ```
 * AppTheme.default.contrastIssues().forEach { println("Low contrast: $it") }
 * ```
 *
 * @param minimumRatio The ratio each pair must reach; [WCAG_AA_TEXT] by default.
 * @param pairs Foreground name to background name; by default the `onX` / `x` pairs (see [contrastPairs]).
 */
fun Palette.contrastIssues(
    minimumRatio: Double = WCAG_AA_TEXT,
    pairs: List<Pair<String, String>> = contrastPairs(),
): List<ContrastIssue> {
    val colors = colors
    return listOf(false, true).flatMap { isDark ->
        contrastIssues(pairs, isDark, minimumRatio) { colors[it]?.resolve(isDark) }
    }
}
