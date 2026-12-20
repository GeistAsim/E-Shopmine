package com.eshopmine.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Fonts mirror the web app's fallback rendering (system sans-serif and serif + monospace).
 * Drop static Inter / Playfair Display font files into res/font/ and replace these families
 * if custom bundled typography is chosen.
 */
object ShopFonts {
    val Sans = FontFamily.SansSerif
    val Serif = FontFamily.Serif
    val Mono = FontFamily.Monospace
}

object ShopTextStyles {
    val LoginBrandTitle = TextStyle(
        fontFamily = ShopFonts.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        color = ShopColors.TextPrimary,
    )

    val LoginCardTitle = TextStyle(
        fontFamily = ShopFonts.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        color = ShopColors.TextPrimary,
    )

    val PageTitle = TextStyle(
        fontFamily = ShopFonts.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        color = ShopColors.TextPrimary,
    )

    val FormTitle = TextStyle(
        fontFamily = ShopFonts.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        color = ShopColors.TextPrimary,
    )

    val CardName = TextStyle(
        fontFamily = ShopFonts.Sans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        color = ShopColors.TextPrimary,
    )

    val FieldLabel = TextStyle(
        fontFamily = ShopFonts.Sans,
        fontWeight = FontWeight.Medium,
        fontSize = 11.6.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.3.sp,
        color = ShopColors.TextSecondary,
    )

    val FieldValue = TextStyle(
        fontFamily = ShopFonts.Sans,
        fontWeight = FontWeight.Medium,
        fontSize = 13.6.sp,
        lineHeight = 18.sp,
        color = ShopColors.TextPrimary,
    )

    val FieldValueMono = FieldValue.copy(fontFamily = ShopFonts.Mono)

    val SectionLabel = TextStyle(
        fontFamily = ShopFonts.Sans,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 1.sp,
        color = ShopColors.TextSecondary,
    )

    val Input = TextStyle(
        fontFamily = ShopFonts.Sans,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = ShopColors.TextPrimary,
    )

    val NavButton = TextStyle(
        fontFamily = ShopFonts.Sans,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    )
}

val EShopmineTypography = Typography(
    headlineLarge = ShopTextStyles.LoginBrandTitle,
    headlineMedium = ShopTextStyles.LoginCardTitle,
    titleLarge = ShopTextStyles.PageTitle,
    titleMedium = ShopTextStyles.CardName,
    bodyLarge = ShopTextStyles.Input,
    bodyMedium = ShopTextStyles.FieldValue,
    bodySmall = ShopTextStyles.NavButton,
    labelMedium = ShopTextStyles.FieldLabel,
    labelSmall = ShopTextStyles.SectionLabel,
)
