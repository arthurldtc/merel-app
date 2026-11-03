// SPDX-License-Identifier: AGPL-3.0-only
// Generated from design/tokens.json by ./gradlew generateDesignTokens. Do not edit.

package eu.merel.ui.theme

import androidx.compose.runtime.Immutable

/**
 * Elliptical corner radii of a pebble, as in a CSS border-radius: each corner has a horizontal
 * radius (X) as a fraction of the width and a vertical radius (Y) as a fraction of the height.
 */
@Immutable
internal data class PebbleRadii(
    val topLeftX: Float,
    val topLeftY: Float,
    val topRightX: Float,
    val topRightY: Float,
    val bottomRightX: Float,
    val bottomRightY: Float,
    val bottomLeftX: Float,
    val bottomLeftY: Float,
)

/** Pebble shape tokens. */
internal object MerelPebbles {
    /**
     * Pebble shape of topic markers (CSS border-radius). In Compose: GenericShape built from these
     * percentages (MerelShapes.Pebble).
     */
    val pebbleA: PebbleRadii = PebbleRadii(
        topLeftX = 0.56f,
        topLeftY = 0.58f,
        topRightX = 0.44f,
        topRightY = 0.54f,
        bottomRightX = 0.52f,
        bottomRightY = 0.46f,
        bottomLeftX = 0.48f,
        bottomLeftY = 0.42f,
    )

    /** Variant for compositions of several pebbles (onboarding). */
    val pebbleB: PebbleRadii = PebbleRadii(
        topLeftX = 0.48f,
        topLeftY = 0.54f,
        topRightX = 0.52f,
        topRightY = 0.46f,
        bottomRightX = 0.56f,
        bottomRightY = 0.54f,
        bottomLeftX = 0.44f,
        bottomLeftY = 0.46f,
    )

    /** Variant for compositions of several pebbles (onboarding). */
    val pebbleC: PebbleRadii = PebbleRadii(
        topLeftX = 0.52f,
        topLeftY = 0.5f,
        topRightX = 0.48f,
        topRightY = 0.58f,
        bottomRightX = 0.44f,
        bottomRightY = 0.42f,
        bottomLeftX = 0.56f,
        bottomLeftY = 0.5f,
    )
}
