// SPDX-License-Identifier: AGPL-3.0-only
// Generated from design/tokens.json by ./gradlew generateDesignTokens. Do not edit.

package eu.merel.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing

/** Durations and easing curves of the design system. */
internal object MerelMotion {
    /** State change of a control (press, switch). In milliseconds. */
    const val DURATION_SHORT: Int = 150

    /** Card appearance, chart period change. In milliseconds. */
    const val DURATION_MEDIUM: Int = 250

    /** Screen transition, sheet opening. In milliseconds. */
    const val DURATION_LONG: Int = 400

    /** On-screen movement. */
    val easingStandard: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    /** Entering elements. */
    val easingEnter: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

    /** Exiting elements. */
    val easingExit: Easing = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
}
