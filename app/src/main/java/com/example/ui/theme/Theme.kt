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

private val LightColorScheme = lightColorScheme(
    primary = AcademicNavy,
    onPrimary = CrispWhite,
    primaryContainer = NavyContainerLight,
    onPrimaryContainer = OnNavyContainerLight,
    secondary = BurnishedGold,
    onSecondary = CrispWhite,
    secondaryContainer = SoftGoldContainer,
    onSecondaryContainer = OnGoldContainerLight,
    tertiary = VerifiedEmerald,
    onTertiary = CrispWhite,
    tertiaryContainer = VerifiedEmeraldContainer,
    onTertiaryContainer = Color(0xFF063820),
    background = AlabasterBackground,
    onBackground = PrimaryInkLight,
    surface = CrispWhite,
    onSurface = PrimaryInkLight,
    surfaceVariant = SoftMistSurface,
    onSurfaceVariant = SecondaryInkLight,
    outline = SubtleOutlineLight,
    outlineVariant = Color(0xFFE2E8F0),
    error = ValidationCrimson,
    onError = CrispWhite,
    errorContainer = ValidationCrimsonContainer,
    onErrorContainer = Color(0xFF5F0A0A)
)

private val DarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = DeepMidnightNavy,
    primaryContainer = RoyalNavy,
    onPrimaryContainer = PrimaryInkDark,
    secondary = WarmGoldBright,
    onSecondary = DeepMidnightNavy,
    secondaryContainer = DarkGoldContainer,
    onSecondaryContainer = WarmGoldBright,
    tertiary = Color(0xFF66DBA2),
    onTertiary = Color(0xFF00381F),
    tertiaryContainer = Color(0xFF0F4C2F),
    onTertiaryContainer = Color(0xFFC2F5DA),
    background = DeepMidnightNavy,
    onBackground = PrimaryInkDark,
    surface = DarkCardSurface,
    onSurface = PrimaryInkDark,
    surfaceVariant = DarkElevatedSurface,
    onSurfaceVariant = SecondaryInkDark,
    outline = SubtleOutlineDark,
    outlineVariant = Color(0xFF1F3559),
    error = ValidationCrimsonDark,
    onError = Color(0xFF490000),
    errorContainer = Color(0xFF661414),
    onErrorContainer = Color(0xFFFFDAD6)
)

val BlissShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BlissAcademyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BlissTypography,
        shapes = BlissShapes,
        content = content
    )
}
