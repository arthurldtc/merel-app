// SPDX-License-Identifier: AGPL-3.0-only

package eu.merel.ui.theme

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview

// Debug-only previews to review the generated tokens. The sample texts are developer
// fixtures, never shown to users, so they are not string resources.

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SurfacesAndBrandPreview() = MerelTheme {
    val colors = MerelTheme.colors
    Column(
        modifier = Modifier.background(colors.bg).padding(MerelDimens.space5),
        verticalArrangement = Arrangement.spacedBy(MerelDimens.space3),
    ) {
        Swatch("bg", colors.bg, colors.ink)
        Swatch("surface", colors.surface, colors.ink)
        Swatch("surface-2", colors.surface2, colors.ink)
        Swatch("surface-nav", colors.surfaceNav, colors.ink)
        Swatch("primary", colors.primary, colors.onPrimary)
        Swatch("primary-tint", colors.primaryTint, colors.ink)
        Swatch("error-tint", colors.errorTint, colors.error)
        Swatch("warning-tint", colors.warningTint, colors.warning)
        Text("ink-muted", style = MerelTheme.typography.body, color = colors.inkMuted)
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun GroupsPreview() = MerelTheme {
    val colors = MerelTheme.colors
    val groups = listOf(
        Group("Movement", colors.movement, colors.movementTint, colors.movementText),
        Group("Heart", colors.heart, colors.heartTint, colors.heartText),
        Group("Rest", colors.rest, colors.restTint, colors.restText),
        Group("Nutrition", colors.nutrition, colors.nutritionTint, colors.nutritionText),
        Group("Body", colors.body, colors.bodyTint, colors.bodyText),
    )
    Column(
        modifier = Modifier.background(colors.bg).padding(MerelDimens.space5),
        verticalArrangement = Arrangement.spacedBy(MerelDimens.space3),
    ) {
        groups.forEach { group ->
            Row(horizontalArrangement = Arrangement.spacedBy(MerelDimens.space3)) {
                Column(
                    modifier = Modifier
                        .width(MerelDimens.sizeNavbar * 2)
                        .background(group.tint, MerelShapes.extraLarge)
                        .padding(MerelDimens.space4),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MerelDimens.space2),
                    ) {
                        Box(Modifier.size(MerelDimens.sizePebble).background(group.marker, MerelShapes.Pebble))
                        Text(group.name, style = MerelTheme.typography.label, color = group.text)
                    }
                    Text("7 842", style = MerelTheme.typography.metricMd, color = colors.ink)
                }
                Column(
                    modifier = Modifier
                        .width(MerelDimens.sizeNavbar * 2)
                        .background(group.text, MerelShapes.HeroCard)
                        .padding(MerelDimens.space4),
                ) {
                    Text(group.name, style = MerelTheme.typography.label, color = colors.onGroup)
                    Text("7 842", style = MerelTheme.typography.metricMd, color = colors.onGroup)
                }
            }
        }
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TypographyPreview() = MerelTheme {
    val type = MerelTheme.typography
    val styles = listOf(
        "metric-xl" to type.metricXl,
        "metric-lg" to type.metricLg,
        "metric-md" to type.metricMd,
        "title-screen" to type.titleScreen,
        "headline" to type.headline,
        "title" to type.title,
        "body-lg" to type.bodyLg,
        "body" to type.body,
        "body-sm" to type.bodySm,
        "button" to type.button,
        "label" to type.label,
        "label-sm" to type.labelSm,
        "caption" to type.caption,
        "OVERLINE" to type.overline,
    )
    Column(Modifier.background(MerelTheme.colors.bg).padding(MerelDimens.space5)) {
        styles.forEach { (name, style) -> StyleSample(name, style) }
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PebblesPreview() = MerelTheme {
    val colors = MerelTheme.colors
    Row(
        modifier = Modifier.background(colors.bg).padding(MerelDimens.space5),
        horizontalArrangement = Arrangement.spacedBy(MerelDimens.space4),
    ) {
        listOf(
            MerelShapes.Pebble to colors.movement,
            MerelShapes.PebbleB to colors.rest,
            MerelShapes.PebbleC to colors.nutrition,
        ).forEach { (shape, color) ->
            Box(Modifier.size(MerelDimens.space12).background(color, shape))
        }
    }
}

private data class Group(val name: String, val marker: Color, val tint: Color, val text: Color)

@Composable
private fun Swatch(name: String, background: Color, content: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(background, MerelShapes.medium)
            .padding(MerelDimens.space4),
    ) {
        Text(name, style = MerelTheme.typography.label, color = content)
    }
}

@Composable
private fun StyleSample(name: String, style: TextStyle) {
    Text(name, style = style, color = MerelTheme.colors.ink)
}
