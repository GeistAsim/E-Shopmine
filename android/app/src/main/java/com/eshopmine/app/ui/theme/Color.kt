package com.eshopmine.app.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object ShopColors {
    // Brand
    val Accent = Color(0xFF3A6AAF)
    val GradientEnd = Color(0xFF5B8DD9)
    val PrimaryGradient = Brush.linearGradient(
        colors = listOf(Accent, GradientEnd),
        start = Offset.Zero,
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
    )

    // Surfaces
    val BgPrimary = Color(0xFFFFFFFF)
    val CardBg = Color(0xFFFFFFFF)
    val Muted = Color(0xFFF2F6FB)
    val MutedHover = Color(0xFFEAF0F9)
    val GlassSurface = Color(0xEBFFFFFF)
    val PageGlowCyan = Color(0x0D00E5FF) // rgba(0, 229, 255, 0.05)

    // Text
    val TextPrimary = Color(0xFF18293F)
    val TextSecondary = Color(0xFF6B82A0)
    val TextInverse = Color(0xFFFFFFFF)

    // Borders & Inputs (CSS #RRGGBBAA converted to Android ARGB)
    val GlassBorder = Color(0x243A6AAF)
    val SubtleDivider = Color(0x143A6AAF)
    val InputBg = Color(0xA6F2F9FF) // #f2f9ffa6
    val InputBorderSubtle = Color(0x243A6AAF) // #3a6aaf24
    val InputBorderFocus = Color(0x403A6BAF) // #3a6baf40
    val InputRingFocus = Color(0x3A3A6BAF) // #3a6baf3a

    // Status
    val Danger = Color(0xFFE7000B)
    val DangerHover = Color(0xFFC10007)
    val DangerLight = Color(0xFFF87171)
    val DangerBg = Color(0xFFFEF2F2)
    val DangerBgSubtle = Color(0x80FEF2F2)
    val DangerBgTransparent = Color(0x1AEF4444)
    val DangerBorder = Color(0xFFFECACA)
    val DangerText = Color(0xFFB91C1C)

    val Success = Color(0xFF059669)

    val InfoBg = Color(0xFFEFF6FF)
    val InfoBorder = Color(0xFFBFDBFE)
    val InfoText = Color(0xFF1D4ED8)
    val GlowCyanMedium = Color(0x1A00E5FF)

    // Role: Admin
    val AdminBg = Color(0xFFF5F3FF)
    val AdminText = Color(0xFF6D28D9)
    val AdminBorder = Color(0xFFEDE9FE)
    val AdminBorderActive = Color(0xFF5D0EC0)
    val AdminBgActive = Color(0xFFDDD6FF)
    val AdminTextActive = Color(0xFF7008E7)

    // Role: Standard User
    val UserBg = Color(0xFFF0F9FF)
    val UserText = Color(0xFF0369A1)
    val UserBorder = Color(0xFFE0F2FE)
    val UserBorderActive = Color(0xFF0084D1)
    val UserBgActive = Color(0xFFB8E6FE)
    val UserTextActive = Color(0xFF017DCE)
    val UserTextDark = Color(0xFF0069A8)

    // Overlays & Loader
    val OverlayBg = Color(0x590A1428) // #0a142859
    val LoaderOuter = Color(0xFFCCCCCC)
    val LoaderInner = Color(0xFFF03355)
}
