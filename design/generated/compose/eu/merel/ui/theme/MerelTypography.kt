// SPDX-License-Identifier: AGPL-3.0-only
// Generated from design/tokens.json by ./gradlew generateDesignTokens. Do not edit.

package eu.merel.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/** Every text style of the design system. Sizes are in sp so they follow the user's text size. */
@Immutable
internal data class MerelTypography(
    /** Main figure of a hero card (today's steps). */
    val metricXl: TextStyle,
    /** Average at the top of a topic screen. */
    val metricLg: TextStyle,
    /** Value of a topic card on today's dashboard. */
    val metricMd: TextStyle,
    /** Top-level screen title (Today). */
    val titleScreen: TextStyle,
    /** Question or title of a flow screen (onboarding, backup). */
    val headline: TextStyle,
    /** Second-level screen title, topic header. */
    val title: TextStyle,
    /** Welcome sentence and flow text. */
    val bodyLg: TextStyle,
    /** Running text. */
    val body: TextStyle,
    /** Option descriptions, help under a field. */
    val bodySm: TextStyle,
    /** Button labels. */
    val button: TextStyle,
    /** Topic name in a card, option title. */
    val label: TextStyle,
    /** Navigation bar labels, chips. */
    val labelSm: TextStyle,
    /** Legends, dates, chart axes. */
    val caption: TextStyle,
    /** Uppercase overline (group name above a value). */
    val overline: TextStyle,
)

/** Builds the text styles from the font families named in tokens.json. */
internal fun merelTypography(display: FontFamily, ui: FontFamily): MerelTypography = MerelTypography(
    metricXl = TextStyle(
        fontFamily = display,
        fontWeight = FontWeight(700),
        fontSize = 56.sp,
        lineHeight = 60.sp,
    ),
    metricLg = TextStyle(
        fontFamily = display,
        fontWeight = FontWeight(700),
        fontSize = 48.sp,
        lineHeight = 52.sp,
    ),
    metricMd = TextStyle(
        fontFamily = display,
        fontWeight = FontWeight(700),
        fontSize = 30.sp,
        lineHeight = 36.sp,
    ),
    titleScreen = TextStyle(
        fontFamily = display,
        fontWeight = FontWeight(700),
        fontSize = 32.sp,
        lineHeight = 40.sp,
    ),
    headline = TextStyle(
        fontFamily = display,
        fontWeight = FontWeight(700),
        fontSize = 28.sp,
        lineHeight = 34.sp,
    ),
    title = TextStyle(
        fontFamily = display,
        fontWeight = FontWeight(700),
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    bodyLg = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight(400),
        fontSize = 18.sp,
        lineHeight = 26.sp,
    ),
    body = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight(400),
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodySm = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight(400),
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    button = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight(600),
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    label = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight(600),
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelSm = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight(600),
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    caption = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight(400),
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    overline = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight(700),
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.06.em,
    ),
)
