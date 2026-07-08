package com.kiladarbar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/* ════════════════════════════════════════════════════════════════════════
 *  THEME ENTRY POINT
 *  Wrap content in KilaDarbarTheme(darkTheme = …). Screens read brand colors
 *  through KdTheme.colors.<role>, which flips automatically per theme.
 *  Material components (TextField, Switch, …) follow MaterialTheme.colorScheme.
 * ════════════════════════════════════════════════════════════════════════ */

val LocalKdColors = staticCompositionLocalOf { DarkColors }

object KdTheme {
    val colors: KdColors
        @Composable @ReadOnlyComposable
        get() = LocalKdColors.current
}

/* ── Material3 schemes (drive built-in widgets) ── */
private val LightScheme = lightColorScheme(
    primary              = Maroon,
    onPrimary            = Color.White,
    primaryContainer     = MaroonTint,
    onPrimaryContainer   = MaroonDark,
    secondary            = GoldDeep,
    onSecondary          = InkPrimary,
    secondaryContainer   = Beige,
    onSecondaryContainer = MaroonDark,
    tertiary             = MaroonLight,
    onTertiary           = Color.White,
    background           = Ivory,
    onBackground         = InkPrimary,
    surface              = Champagne,
    onSurface            = InkPrimary,
    surfaceVariant       = Sand,
    onSurfaceVariant     = InkSecondary,
    error                = ErrorRed,
    onError              = Color.White,
    outline              = DividerLight,
    outlineVariant       = Beige,
    scrim                = Color(0x66000000),
    inverseSurface       = Obsidian,
    inverseOnSurface     = Ivory,
    inversePrimary       = GoldLight,
)

private val DarkScheme = darkColorScheme(
    primary              = Gold,
    onPrimary            = Obsidian,
    primaryContainer     = Color(0xFF2A1C00),
    onPrimaryContainer   = GoldLight,
    secondary            = MaroonDeep,
    onSecondary          = Ivory,
    secondaryContainer   = MaroonDark,
    onSecondaryContainer = Color(0xFFFFCCCC),
    tertiary             = GoldLight,
    onTertiary           = Obsidian,
    background           = Obsidian,
    onBackground         = Ivory,
    surface              = Surface1,
    onSurface            = Ivory,
    surfaceVariant       = Surface2,
    onSurfaceVariant     = IvoryDim,
    error                = ErrorDark,
    onError              = Obsidian,
    outline              = Border,
    outlineVariant       = GoldBorder,
    scrim                = Color(0xCC000000),
    inverseSurface       = Ivory,
    inverseOnSurface     = Obsidian,
    inversePrimary       = MaroonDark,
)

@Composable
fun KilaDarbarTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val kdColors = if (darkTheme) DarkColors else LightColors
    CompositionLocalProvider(LocalKdColors provides kdColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography  = KilaDarbarTypography,
            shapes      = KilaDarbarShapes,
            content     = content,
        )
    }
}
