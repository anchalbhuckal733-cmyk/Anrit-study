package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AnritDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = CosmosBlack,
    primaryContainer = CosmosSurfaceElevated,
    onPrimaryContainer = StarlightWhite,
    secondary = ElectricPurple,
    onSecondary = StarlightWhite,
    secondaryContainer = ColorTokens.SecondaryContainer,
    onSecondaryContainer = StarlightWhite,
    tertiary = AuroraTeal,
    onTertiary = CosmosBlack,
    background = CosmosBlack,
    onBackground = StarlightWhite,
    surface = CosmosNavy,
    onSurface = StarlightWhite,
    surfaceVariant = CosmosSurface,
    onSurfaceVariant = MistSlate,
    outline = GlassBorderBlue,
    error = CoralError,
    onError = StarlightWhite
)

private object ColorTokens {
    val SecondaryContainer = androidx.compose.ui.graphics.Color(0xFF2B1F5C)
}

val AnritShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun AnritStudyTheme(
    isHindi: Boolean = false,
    content: @Composable () -> Unit
) {
    val typography = if (isHindi) {
        AnritTypography.copy(
            bodyLarge = AnritTypography.bodyLarge.copy(fontFamily = NotoDevanagariFont),
            bodyMedium = AnritTypography.bodyMedium.copy(fontFamily = NotoDevanagariFont),
            titleLarge = AnritTypography.titleLarge.copy(fontFamily = NotoDevanagariFont),
            titleMedium = AnritTypography.titleMedium.copy(fontFamily = NotoDevanagariFont)
        )
    } else {
        AnritTypography
    }
    MaterialTheme(
        colorScheme = AnritDarkColorScheme,
        typography = typography,
        shapes = AnritShapes,
        content = content
    )
}
