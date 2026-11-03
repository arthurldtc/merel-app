// SPDX-License-Identifier: AGPL-3.0-only

package eu.merel.ui.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Shape

/** Shapes of the design system, built from the radius and pebble tokens. */
internal object MerelShapes {
    val extraSmall: CornerBasedShape = RoundedCornerShape(MerelDimens.radiusXs)
    val small: CornerBasedShape = RoundedCornerShape(MerelDimens.radiusSm)
    val medium: CornerBasedShape = RoundedCornerShape(MerelDimens.radiusMd)
    val large: CornerBasedShape = RoundedCornerShape(MerelDimens.radiusLg)
    val extraLarge: CornerBasedShape = RoundedCornerShape(MerelDimens.radiusXl)

    /** Marker pebble before a topic name. */
    val Pebble: Shape = pebble(MerelPebbles.pebbleA)

    /** Pebble variants for compositions of several pebbles. */
    val PebbleB: Shape = pebble(MerelPebbles.pebbleB)
    val PebbleC: Shape = pebble(MerelPebbles.pebbleC)

    /** Hero card: three corners in radius-2xl, the cut corner (bottom start) in radius-sm. */
    val HeroCard: Shape = RoundedCornerShape(
        topStart = MerelDimens.radius2xl,
        topEnd = MerelDimens.radius2xl,
        bottomEnd = MerelDimens.radius2xl,
        bottomStart = MerelDimens.radiusSm,
    )
}

/**
 * Draws a CSS elliptical border-radius. As in CSS, when two radii on the same side add up to
 * more than that side, every radius is scaled down by the same factor.
 */
private fun pebble(radii: PebbleRadii): Shape = GenericShape { size, _ ->
    val scale = minOf(
        1f,
        1f / (radii.topLeftX + radii.topRightX),
        1f / (radii.bottomLeftX + radii.bottomRightX),
        1f / (radii.topLeftY + radii.bottomLeftY),
        1f / (radii.topRightY + radii.bottomRightY),
    )
    fun corner(x: Float, y: Float) = CornerRadius(x * size.width * scale, y * size.height * scale)
    addRoundRect(
        RoundRect(
            left = 0f,
            top = 0f,
            right = size.width,
            bottom = size.height,
            topLeftCornerRadius = corner(radii.topLeftX, radii.topLeftY),
            topRightCornerRadius = corner(radii.topRightX, radii.topRightY),
            bottomRightCornerRadius = corner(radii.bottomRightX, radii.bottomRightY),
            bottomLeftCornerRadius = corner(radii.bottomLeftX, radii.bottomLeftY),
        ),
    )
}
