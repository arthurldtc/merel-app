// SPDX-License-Identifier: AGPL-3.0-only

package eu.merel.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

private val LocalMerelColors = staticCompositionLocalOf { LightMerelColors }
private val LocalMerelTypography = staticCompositionLocalOf<MerelTypography> {
    error("MerelTypography is only available inside MerelTheme")
}

private const val DISPLAY_FONT_DIRECTORY = "fonts/atkinson-hyperlegible-next"

/**
 * Root of every Merel screen. It follows the system light or dark setting (no forced theme
 * and no dynamic colors) and exposes the design tokens through [MerelTheme.colors] and
 * [MerelTheme.typography], and through Material 3 for the standard components.
 */
@Composable
internal fun MerelTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (darkTheme) DarkMerelColors else LightMerelColors
    val assets = LocalContext.current.assets
    val typography = remember(assets) {
        merelTypography(
            display = FontFamily(
                Font("$DISPLAY_FONT_DIRECTORY/AtkinsonHyperlegibleNext-Regular.ttf", assets, FontWeight.Normal),
                Font("$DISPLAY_FONT_DIRECTORY/AtkinsonHyperlegibleNext-Bold.ttf", assets, FontWeight.Bold),
            ),
            ui = FontFamily.Default,
        )
    }
    CompositionLocalProvider(
        LocalMerelColors provides colors,
        LocalMerelTypography provides typography,
    ) {
        MaterialTheme(
            colorScheme = colors.toColorScheme(darkTheme),
            typography = typography.toMaterialTypography(),
            shapes = Shapes(
                extraSmall = MerelShapes.extraSmall,
                small = MerelShapes.small,
                medium = MerelShapes.medium,
                large = MerelShapes.large,
                extraLarge = MerelShapes.extraLarge,
            ),
            content = content,
        )
    }
}

/** Design tokens of the current theme. */
internal object MerelTheme {
    val colors: MerelColors
        @Composable @ReadOnlyComposable
        get() = LocalMerelColors.current

    val typography: MerelTypography
        @Composable @ReadOnlyComposable
        get() = LocalMerelTypography.current
}

/** Material 3 roles, as mapped in docs/design-system.md, plus the roles Merel components rely on. */
private fun MerelColors.toColorScheme(darkTheme: Boolean): ColorScheme {
    val scheme = if (darkTheme) darkColorScheme() else lightColorScheme()
    return scheme.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryTint,
        onPrimaryContainer = ink,
        secondaryContainer = primaryTint,
        onSecondaryContainer = ink,
        background = bg,
        onBackground = ink,
        surface = bg,
        onSurface = ink,
        surfaceVariant = surface2,
        onSurfaceVariant = inkMuted,
        surfaceContainerLow = surface,
        surfaceContainer = surfaceNav,
        surfaceContainerHigh = surface2,
        surfaceContainerHighest = surface2,
        outline = outline,
        outlineVariant = line,
        error = error,
        onError = onError,
        errorContainer = errorTint,
        onErrorContainer = ink,
        scrim = scrim,
    )
}

/** Text styles used by the Material 3 components that Merel components are built on. */
private fun MerelTypography.toMaterialTypography(): Typography = Typography(
    bodyLarge = body,
    bodyMedium = bodySm,
    bodySmall = caption,
    labelLarge = button,
    labelMedium = labelSm,
)
