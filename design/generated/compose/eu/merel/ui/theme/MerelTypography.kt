// SPDX-License-Identifier: AGPL-3.0-only
// Generated from design/tokens.json by ./gradlew generateDesignTokens. Do not edit.

package eu.merel.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/** Every text style of the design system, in sp so they follow the user's text size. */
@Immutable
internal class MerelTypography(display: FontFamily, ui: FontFamily) {
    /** Main figure of a hero card (today's steps). */
    val metricXl: TextStyle = TextStyle(
        fontFamily = display,
        fontWeight = FontWeight.W700,
        fontSize = 56.sp,
        lineHeight = 60.sp,
    )

    /** Average at the top of a topic screen. */
    val metricLg: TextStyle = TextStyle(
        fontFamily = display,
        fontWeight = FontWeight.W700,
        fontSize = 48.sp,
        lineHeight = 52.sp,
    )

    /** Value of a topic card on today's dashboard. */
    val metricMd: TextStyle = TextStyle(
        fontFamily = display,
        fontWeight = FontWeight.W700,
        fontSize = 30.sp,
        lineHeight = 36.sp,
    )

    /** Top-level screen title (Today). */
    val titleScreen: TextStyle = TextStyle(
        fontFamily = display,
        fontWeight = FontWeight.W700,
        fontSize = 32.sp,
        lineHeight = 40.sp,
    )

    /** Question or title of a flow screen (onboarding, backup). */
    val headline: TextStyle = TextStyle(
        fontFamily = display,
        fontWeight = FontWeight.W700,
        fontSize = 28.sp,
        lineHeight = 34.sp,
    )

    /** Second-level screen title, topic header. */
    val title: TextStyle = TextStyle(
        fontFamily = display,
        fontWeight = FontWeight.W700,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    )

    /** Welcome sentence and flow text. */
    val bodyLg: TextStyle = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight.W400,
        fontSize = 18.sp,
        lineHeight = 26.sp,
    )

    /** Running text. */
    val body: TextStyle = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight.W400,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    )

    /** Option descriptions, help under a field. */
    val bodySm: TextStyle = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight.W400,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    )

    /** Button labels. */
    val button: TextStyle = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight.W600,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    )

    /** Topic name in a card, option title. */
    val label: TextStyle = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight.W600,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    )

    /** Navigation bar labels, chips. */
    val labelSm: TextStyle = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight.W600,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    )

    /** Legends, dates, chart axes. */
    val caption: TextStyle = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight.W400,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    )

    /** Uppercase overline (group name above a value). */
    val overline: TextStyle = TextStyle(
        fontFamily = ui,
        fontWeight = FontWeight.W700,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.06.em,
    )
}
