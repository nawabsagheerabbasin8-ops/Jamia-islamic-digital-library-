package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage

private val JamiaLightColorScheme = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = PureWhite,
    primaryContainer = EmeraldLightContainer,
    onPrimaryContainer = EmeraldDarkest,
    secondary = GoldRoyal,
    onSecondary = PureWhite,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = GoldDark,
    tertiary = EmeraldMedium,
    onTertiary = PureWhite,
    tertiaryContainer = EmeraldSoftBg,
    onTertiaryContainer = EmeraldDeep,
    background = IvorySurface,
    onBackground = CharcoalInk,
    surface = PureWhite,
    onSurface = CharcoalInk,
    surfaceVariant = SoftCream,
    onSurfaceVariant = MutedSageText,
    outline = DividerSage,
    error = ErrorCrimson,
    errorContainer = ErrorContainerLight
)

private val JamiaDarkColorScheme = darkColorScheme(
    primary = NightMintPrimary,
    onPrimary = EmeraldDarkest,
    primaryContainer = NightMintContainer,
    onPrimaryContainer = NightTextPrimary,
    secondary = NightGoldSecondary,
    onSecondary = EmeraldDarkest,
    secondaryContainer = NightGoldContainer,
    onSecondaryContainer = GoldContainer,
    tertiary = EmeraldMedium,
    onTertiary = PureWhite,
    background = NightEmeraldBg,
    onBackground = NightTextPrimary,
    surface = NightEmeraldSurface,
    onSurface = NightTextPrimary,
    surfaceVariant = NightEmeraldCard,
    onSurfaceVariant = NightTextSecondary,
    outline = EmeraldMedium
)

val JamiaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun JamiaLibraryTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    language: AppLanguage = AppLanguage.URDU,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) JamiaDarkColorScheme else JamiaLightColorScheme
    val layoutDirection = if (language == AppLanguage.ENGLISH) LayoutDirection.Ltr else LayoutDirection.Rtl

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = JamiaTypography,
            shapes = JamiaShapes,
            content = content
        )
    }
}
