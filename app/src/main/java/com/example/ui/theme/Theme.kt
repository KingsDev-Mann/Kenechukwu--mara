package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = Color.White,
    primaryContainer = TerracottaContainerLight,
    onPrimaryContainer = Color(0xFF471909),
    secondary = OliveSecondary,
    onSecondary = Color.White,
    secondaryContainer = OliveContainerLight,
    onSecondaryContainer = Color(0xFF15271A),
    tertiary = OchreTertiary,
    onTertiary = Color.White,
    tertiaryContainer = OchreContainerLight,
    onTertiaryContainer = Color(0xFF3E2804),
    background = IvoryBackgroundLight,
    onBackground = EspressoInkLight,
    surface = LinenSurfaceLight,
    onSurface = EspressoInkLight,
    surfaceVariant = WarmSurfaceVariantLight,
    onSurfaceVariant = UmberMutedLight,
    outline = ParchmentOutlineLight,
    outlineVariant = SoftOutlineLight,
    error = ErrorCrimson,
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = TerracottaDark,
    onPrimary = Color(0xFF3B1508),
    primaryContainer = TerracottaContainerDark,
    onPrimaryContainer = Color(0xFFFBDCCF),
    secondary = OliveDark,
    onSecondary = Color(0xFF142718),
    secondaryContainer = OliveContainerDark,
    onSecondaryContainer = Color(0xFFCDE3D1),
    tertiary = OchreDark,
    onTertiary = Color(0xFF3B2805),
    tertiaryContainer = OchreContainerDark,
    onTertiaryContainer = Color(0xFFFCE2B0),
    background = EspressoBackgroundDark,
    onBackground = CreamInkDark,
    surface = CharcoalSurfaceDark,
    onSurface = CreamInkDark,
    surfaceVariant = ElevatedSurfaceDark,
    onSurfaceVariant = WarmGrayMutedDark,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

val KenechukwuShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KenechukwuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = KenechukwuTypography,
        shapes = KenechukwuShapes,
        content = content
    )
}
