// SPDX-License-Identifier: AGPL-3.0-only
// Generated from design/tokens.json by ./gradlew generateDesignTokens. Do not edit.

package eu.merel.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** Every color token of the design system, for one theme. */
@Immutable
internal data class MerelColors(
    /** App screen background (warm linen in light, green night in dark). */
    val bg: Color,
    /** Cards, sheets and fields placed on bg. */
    val surface: Color,
    /** Secondary containers: period selector track, profile button, quiet cards. */
    val surface2: Color,
    /** Bottom navigation bar background. */
    val surfaceNav: Color,
    /** Decorative dividers only. Never for a control border (insufficient contrast). */
    val line: Color,
    /** Border of fields and controls. At least 3:1 on bg, surface and surface-2 in both themes. */
    val outline: Color,
    /** Primary text on bg, surface, surface-2 and on every group background (*-tint). */
    val ink: Color,
    /** Secondary text (dates, legends, help) on bg, surface, surface-2 and primary-tint. At least 5:1. */
    val inkMuted: Color,
    /** Brand color: primary buttons, active navigation item, links, focus ring. Never a group color. */
    val primary: Color,
    /** Text and icons on primary (8:1 in light, 8.9:1 in dark). */
    val onPrimary: Color,
    /** Background of the "on your phone" indicator, the active navigation item and trust callouts. Text in ink. */
    val primaryTint: Color,
    /** Keyboard focus ring, 2 px solid, 2 px offset. At least 7:1 on bg. */
    val focusRing: Color,
    /** Input errors and technical failures (never a health value). Always with text and an icon. */
    val error: Color,
    /** Text on error. */
    val onError: Color,
    /** Error message background; text in ink, title in error. */
    val errorTint: Color,
    /** Technical warnings (overdue backup, battery). Always with text. */
    val warning: Color,
    /** Warning background; text in ink. */
    val warningTint: Color,
    /** Veil behind sheets and dialogs. */
    val scrim: Color,
    /** Logo gradient start (top left). */
    val logoStart: Color,
    /** Logo gradient end (bottom right). */
    val logoEnd: Color,
    /**
     * Movement group (steps, activities, workouts, distance): pebbles, bars and chart lines. At least 4:1
     * on bg and surface.
     */
    val movement: Color,
    /** Movement group: card and topic header background. Text in ink. */
    val movementTint: Color,
    /** Movement group: group name and colored labels on movement-tint, surface and bg (at least 5:1). */
    val movementText: Color,
    /**
     * Heart group (resting heart rate, variability, breathing): pebbles, bars and chart lines. At least
     * 4:1 on bg and surface.
     */
    val heart: Color,
    /** Heart group: card and topic header background. Text in ink. */
    val heartTint: Color,
    /** Heart group: group name and colored labels on heart-tint, surface and bg (at least 5:1). */
    val heartText: Color,
    /** Rest group (sleep, naps, mood, mindfulness): pebbles, bars and chart lines. At least 4:1 on bg and surface. */
    val rest: Color,
    /** Rest group: card and topic header background. Text in ink. */
    val restTint: Color,
    /** Rest group: group name and colored labels on rest-tint, surface and bg (at least 5:1). */
    val restText: Color,
    /** Nutrition group (meals, hydration, caffeine): pebbles, bars and chart lines. At least 4:1 on bg and surface. */
    val nutrition: Color,
    /** Nutrition group: card and topic header background. Text in ink. */
    val nutritionTint: Color,
    /** Nutrition group: group name and colored labels on nutrition-tint, surface and bg (at least 5:1). */
    val nutritionText: Color,
    /**
     * Body group (weight, measurements, temperature, cycle): pebbles, bars and chart lines. At least 4:1
     * on bg and surface.
     */
    val body: Color,
    /** Body group: card and topic header background. Text in ink. */
    val bodyTint: Color,
    /** Body group: group name and colored labels on body-tint, surface and bg (at least 5:1). */
    val bodyText: Color,
    /**
     * Text and icons of the hero card, on a group *-text color (at least 6.5:1 for all five groups, in
     * both themes).
     */
    val onGroup: Color,
)

internal val LightMerelColors: MerelColors = MerelColors(
    bg = Color(0xFFF6F1E9),
    surface = Color(0xFFFFFDF8),
    surface2 = Color(0xFFEDE5D8),
    surfaceNav = Color(0xFFEFE8DC),
    line = Color(0xFFE2D9CB),
    outline = Color(0xFF78807A),
    ink = Color(0xFF1E2A24),
    inkMuted = Color(0xFF56625B),
    primary = Color(0xFF1F5A47),
    onPrimary = Color(0xFFFFFFFF),
    primaryTint = Color(0xFFDCE8E0),
    focusRing = Color(0xFF1F5A47),
    error = Color(0xFFA4262C),
    onError = Color(0xFFFFFFFF),
    errorTint = Color(0xFFF9E3DF),
    warning = Color(0xFF7A5200),
    warningTint = Color(0xFFF7E8C8),
    scrim = Color(0x80111814),
    logoStart = Color(0xFF3F8C71),
    logoEnd = Color(0xFF133A2E),
    movement = Color(0xFFC4562E),
    movementTint = Color(0xFFF6DFD2),
    movementText = Color(0xFF9A3F1F),
    heart = Color(0xFFB4385C),
    heartTint = Color(0xFFF4D9E0),
    heartText = Color(0xFF92284A),
    rest = Color(0xFF4B4FA6),
    restTint = Color(0xFFDFE0F2),
    restText = Color(0xFF3B3F8C),
    nutrition = Color(0xFF8C7A12),
    nutritionTint = Color(0xFFEEE6C4),
    nutritionText = Color(0xFF6B5C0A),
    body = Color(0xFF3C6E8C),
    bodyTint = Color(0xFFD8E6EE),
    bodyText = Color(0xFF2C5670),
    onGroup = Color(0xFFFFFFFF),
)

internal val DarkMerelColors: MerelColors = MerelColors(
    bg = Color(0xFF111814),
    surface = Color(0xFF1A241F),
    surface2 = Color(0xFF24302A),
    surfaceNav = Color(0xFF1A241F),
    line = Color(0xFF2C3832),
    outline = Color(0xFF76847C),
    ink = Color(0xFFEEF0EA),
    inkMuted = Color(0xFFA6B3AB),
    primary = Color(0xFF86CBAE),
    onPrimary = Color(0xFF0E2219),
    primaryTint = Color(0xFF23382F),
    focusRing = Color(0xFF86CBAE),
    error = Color(0xFFFF9A8F),
    onError = Color(0xFF3A0B08),
    errorTint = Color(0xFF3D1A17),
    warning = Color(0xFFE8B34B),
    warningTint = Color(0xFF352A12),
    scrim = Color(0x99000000),
    logoStart = Color(0xFFC2E6D3),
    logoEnd = Color(0xFF4F8F74),
    movement = Color(0xFFF0956E),
    movementTint = Color(0xFF3A2419),
    movementText = Color(0xFFF0956E),
    heart = Color(0xFFEE8AA8),
    heartTint = Color(0xFF3A1E28),
    heartText = Color(0xFFEE8AA8),
    rest = Color(0xFFA7ABF2),
    restTint = Color(0xFF23254A),
    restText = Color(0xFFA7ABF2),
    nutrition = Color(0xFFD9C45A),
    nutritionTint = Color(0xFF2F2B12),
    nutritionText = Color(0xFFD9C45A),
    body = Color(0xFF8EC0DD),
    bodyTint = Color(0xFF1A2E3A),
    bodyText = Color(0xFF8EC0DD),
    onGroup = Color(0xFF111814),
)
