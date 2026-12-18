package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NaveenDarkColorScheme = darkColorScheme(
    primary = ElectricCobalt,
    onPrimary = PureWhite,
    primaryContainer = DeepRoyalBlue,
    onPrimaryContainer = PureWhite,
    secondary = IceBlueAccent,
    onSecondary = ObsidianBlack,
    secondaryContainer = CharcoalSurface,
    onSecondaryContainer = SoftBlueTint,
    tertiary = EmeraldSuccess,
    background = ObsidianBlack,
    onBackground = PureWhite,
    surface = DeepSlateNavy,
    onSurface = PureWhite,
    surfaceVariant = CharcoalSurface,
    onSurfaceVariant = LightTextSecondary,
    outline = DarkBorder,
    error = CrimsonError,
    onError = PureWhite
)

private val NaveenLightColorScheme = lightColorScheme(
    primary = ElectricCobalt,
    onPrimary = PureWhite,
    primaryContainer = SoftBlueTint,
    onPrimaryContainer = DeepRoyalBlue,
    secondary = ObsidianBlack,
    onSecondary = PureWhite,
    secondaryContainer = CoolAlabaster,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = IceBlueAccent,
    background = CoolAlabaster,
    onBackground = DarkTextPrimary,
    surface = PureWhite,
    onSurface = DarkTextPrimary,
    surfaceVariant = ColorTokens.LightSurfaceVariant,
    onSurfaceVariant = MutedSlateText,
    outline = SlateBorder,
    error = CrimsonError,
    onError = PureWhite
)

private object ColorTokens {
    val LightSurfaceVariant = androidx.compose.ui.graphics.Color(0xFFF1F5F9)
}

val NaveenShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NaveenMobilesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NaveenDarkColorScheme else NaveenLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = NaveenTypography,
        shapes = NaveenShapes,
        content = content
    )
}
