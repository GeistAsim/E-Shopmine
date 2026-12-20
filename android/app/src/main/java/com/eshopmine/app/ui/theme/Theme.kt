package com.eshopmine.app.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.math.max

private val EShopmineColorScheme = lightColorScheme(
    primary = ShopColors.Accent,
    onPrimary = ShopColors.TextInverse,
    primaryContainer = ShopColors.InfoBg,
    onPrimaryContainer = ShopColors.InfoText,
    secondary = ShopColors.GradientEnd,
    onSecondary = ShopColors.TextInverse,
    secondaryContainer = ShopColors.Muted,
    onSecondaryContainer = ShopColors.TextPrimary,
    background = ShopColors.BgPrimary,
    onBackground = ShopColors.TextPrimary,
    surface = ShopColors.CardBg,
    onSurface = ShopColors.TextPrimary,
    surfaceVariant = ShopColors.Muted,
    onSurfaceVariant = ShopColors.TextSecondary,
    outline = ShopColors.GlassBorder,
    outlineVariant = ShopColors.InputBorderSubtle,
    error = ShopColors.Danger,
    onError = ShopColors.TextInverse,
    errorContainer = ShopColors.DangerBg,
    onErrorContainer = ShopColors.DangerText,
)

@Composable
fun EShopmineTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = EShopmineColorScheme,
        typography = EShopmineTypography,
        shapes = EShopmineShapes,
        content = content,
    )
}

@Composable
fun PageGlowBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ShopColors.BgPrimary),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val glowRadius = max(size.width, size.height) * 0.55f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ShopColors.PageGlowCyan, Color.Transparent),
                    center = Offset(size.width, 0f),
                    radius = glowRadius,
                ),
                radius = glowRadius,
                center = Offset(size.width, 0f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ShopColors.PageGlowCyan, Color.Transparent),
                    center = Offset(0f, size.height),
                    radius = glowRadius,
                ),
                radius = glowRadius,
                center = Offset(0f, size.height),
            )
        }
        content()
    }
}
