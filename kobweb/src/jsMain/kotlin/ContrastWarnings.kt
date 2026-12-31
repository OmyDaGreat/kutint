package xyz.malefic.kutint.kobweb

import com.varabyte.kobweb.core.AppGlobals
import com.varabyte.kobweb.core.isExporting
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import com.varabyte.kobweb.silk.theme.colors.palette.Palettes
import kotlinx.browser.window
import xyz.malefic.kutint.ContrastIssue
import xyz.malefic.kutint.Palette
import xyz.malefic.kutint.WCAG_AA_TEXT
import xyz.malefic.kutint.contrastIssues
import xyz.malefic.kutint.contrastPairs
import xyz.malefic.kutint.kutint

/**
 * Settings for the contrast check [installKutint] runs at startup. It checks the palette's own text/background pairs
 * (`onPrimary` on `primary`, ...), the [KutintPage] text on its background, and, with a Silk mapping, the text colors
 * Silk widgets end up with (page text on buttons, link colors on the page, tooltip and tab text, ...). Pairs below
 * [minimumRatio] are reported in one `console.warn`. Nothing is changed.
 *
 * @property minimumRatio The contrast ratio each pair must reach; WCAG AA for normal text by default.
 * @property onlyOnLocalhost Only check when the site is served from `localhost` (Kobweb's dev server), so visitors of
 *   the deployed site never see the warning. Set to `false` to check everywhere.
 */
data class KutintContrastCheck(
    val minimumRatio: Double = WCAG_AA_TEXT,
    val onlyOnLocalhost: Boolean = true,
)

/** Silk palette entries drawn as text (first) over a background (second). */
internal val silkTextPairs: List<Pair<String, String>> =
    listOf(
        "color" to "background",
        "color" to "button.default",
        "color" to "button.hover",
        "color" to "button.pressed",
        "link.default" to "background",
        "link.visited" to "background",
        "tooltip.color" to "tooltip.background",
        "tab.color" to "tab.background",
        "tab.selectedColor" to "tab.selectedBackground",
        "checkbox.color" to "checkbox.background",
        "placeholder" to "input.filled",
    )

/** Every contrast issue [check] finds for [kutint], with Silk entries prefixed `silk.` in the report. */
internal fun <P : Palette> contrastReport(
    kutint: KutintKobweb<P>,
    silkPalettes: Palettes,
    check: KutintContrastCheck,
): List<ContrastIssue> {
    val palette = kutint.palette
    val pagePair = kutint.page?.let { page -> page.text?.let { text -> page.background?.let { text to it } } }
    val palettePairs = (palette.contrastPairs() + listOfNotNull(pagePair)).distinct()
    val colors = palette.colors

    return listOf(false, true).flatMap { isDark ->
        val own = contrastIssues(palettePairs, isDark, check.minimumRatio) { colors[it]?.resolve(isDark) }
        val silk =
            if (kutint.silk == null) {
                emptyList()
            } else {
                val silkPalette = silkPalettes[if (isDark) ColorMode.DARK else ColorMode.LIGHT]
                contrastIssues(silkTextPairs, isDark, check.minimumRatio) { silkPalette[it]?.toRgb()?.kutint }
                    .map { it.copy(foreground = "silk.${it.foreground}", background = "silk.${it.background}") }
            }
        own + silk
    }
}

/** Whether [check] should run here: not while exporting, and only on localhost unless configured otherwise. */
internal fun KutintContrastCheck.shouldRun(): Boolean {
    if (AppGlobals.isExporting) return false
    if (!onlyOnLocalhost) return true
    val host = window.location.hostname
    return host == "localhost" || host == "127.0.0.1" || host == "[::1]" || host.endsWith(".localhost")
}

internal fun warnAboutContrast(issues: List<ContrastIssue>) {
    if (issues.isEmpty()) return
    val lines = issues.joinToString("\n") { "  - $it" }
    console.warn(
        "Kutint: ${issues.size} color pair(s) are below the minimum contrast ratio and may be hard to read:\n$lines\n" +
            "Adjust the palette or the Silk mapping, or configure this with KutintKobweb(contrastCheck = ...). " +
            "This check only runs on localhost by default.",
    )
}
