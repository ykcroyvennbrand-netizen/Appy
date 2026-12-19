package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val IslamicQuizColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = PureWhite,
    primaryContainer = MintTintSurface,
    onPrimaryContainer = EmeraldDeep,
    secondary = GoldAccent,
    onSecondary = PureWhite,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = TextPrimary,
    tertiary = EmeraldDark,
    onTertiary = PureWhite,
    tertiaryContainer = EmeraldSoft,
    onTertiaryContainer = EmeraldDeep,
    background = PureWhite,
    onBackground = TextPrimary,
    surface = PureWhite,
    onSurface = TextPrimary,
    surfaceVariant = SoftSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = SoftSurface,
    surfaceContainer = ElevatedSurface,
    outline = SubtleBorder,
    outlineVariant = SubtleBorder,
    error = HeartRed,
    onError = PureWhite,
    errorContainer = HeartSoft,
    onErrorContainer = HeartRed
)

val IslamicQuizShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun IslamicQuizTheme(
    isBangla: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = IslamicQuizColorScheme,
        typography = appTypography(isBangla = isBangla),
        shapes = IslamicQuizShapes,
        content = content
    )
}
