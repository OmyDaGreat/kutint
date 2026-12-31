package xyz.malefic.kutint.kobweb

import com.varabyte.kobweb.compose.css.StyleVariable
import com.varabyte.kobweb.silk.components.disclosure.TabVars
import com.varabyte.kobweb.silk.components.forms.ButtonVars
import com.varabyte.kobweb.silk.components.forms.CheckboxVars
import com.varabyte.kobweb.silk.components.forms.InputVars
import com.varabyte.kobweb.silk.components.forms.SwitchVars
import com.varabyte.kobweb.silk.components.navigation.LinkVars
import com.varabyte.kobweb.silk.components.overlay.OverlayVars
import com.varabyte.kobweb.silk.components.overlay.TooltipVars
import com.varabyte.kobweb.silk.style.vars.color.BackgroundColorVar
import com.varabyte.kobweb.silk.style.vars.color.BorderColorVar
import com.varabyte.kobweb.silk.style.vars.color.ColorVar
import com.varabyte.kobweb.silk.style.vars.color.FocusOutlineColorVar
import com.varabyte.kobweb.silk.style.vars.color.PlaceholderColorVar
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import com.varabyte.kobweb.silk.theme.colors.palette.MutablePalette
import org.jetbrains.compose.web.css.CSSColorValue
import xyz.malefic.kutint.Palette

/**
 * Silk palette entries that Silk widgets read through `--silk-*` CSS variables, mapped to those variables. This is
 * the list Silk itself writes on its `.silk-light` / `.silk-dark` classes, which is what makes these entries
 * overridable at runtime and per subtree.
 *
 * Entries not listed here (`button.focus`, `switch.backgroundOn` / `backgroundOff`, `tab.selectedColor` /
 * `selectedBackground` / `selectedBorder`, `callout.*`) are read by Silk from its palettes, which are frozen at
 * startup, so only the startup sync can change them.
 */
internal val silkPaletteVariables: Map<String, StyleVariable.PropertyValue<CSSColorValue>> =
    mapOf(
        "background" to BackgroundColorVar,
        "color" to ColorVar,
        "border" to BorderColorVar,
        "focusOutline" to FocusOutlineColorVar,
        "placeholder" to PlaceholderColorVar,
        "overlay" to OverlayVars.BackgroundColor,
        "button.default" to ButtonVars.BackgroundDefaultColor,
        "button.hover" to ButtonVars.BackgroundHoverColor,
        "button.pressed" to ButtonVars.BackgroundPressedColor,
        "checkbox.background" to CheckboxVars.IconBackgroundColor,
        "checkbox.hover" to CheckboxVars.IconBackgroundHoverColor,
        "checkbox.color" to CheckboxVars.IconColor,
        "input.hoveredBorder" to InputVars.BorderHoverColor,
        "input.invalidBorder" to InputVars.BorderInvalidColor,
        "input.filled" to InputVars.FilledColor,
        "input.filledHover" to InputVars.FilledHoverColor,
        "input.filledFocus" to InputVars.FilledFocusColor,
        "switch.thumb" to SwitchVars.ThumbColor,
        "tab.color" to TabVars.Color,
        "tab.background" to TabVars.BackgroundColor,
        "tab.disabled" to TabVars.DisabledBackgroundColor,
        "tab.hover" to TabVars.HoverBackgroundColor,
        "tab.pressed" to TabVars.PressedBackgroundColor,
        "tooltip.background" to TooltipVars.BackgroundColor,
        "tooltip.color" to TooltipVars.Color,
        "link.default" to LinkVars.DefaultColor,
        "link.visited" to LinkVars.VisitedColor,
    )

/**
 * Runs [mapping] against an empty scratch Silk palette for [colorMode] and returns the `--silk-*` values for the
 * entries it set (entries it leaves unset keep Silk's own values).
 */
internal fun <P : Palette> silkVariables(
    palette: P,
    colorMode: ColorMode,
    mapping: KutintSilkPaletteScope<P>.() -> Unit,
): List<VariableValue> {
    val scratch = MutablePalette()
    KutintSilkPaletteScope(palette, scratch, colorMode).mapping()
    return silkPaletteVariables.mapNotNull { (key, variable) -> scratch[key]?.let { variable to it } }
}
