package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Proxima Nova fallback: Roboto (FontFamily.SansSerif) per implementation guide
val TikTokFontFamily = FontFamily.SansSerif

object TikTokText {
    val DisplayName = TextStyle(
        fontFamily = TikTokFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 29.sp,
        letterSpacing = (-0.2).sp,
    )
    val SheetTitle = TextStyle(
        fontFamily = TikTokFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 21.sp,
        letterSpacing = (-0.1).sp,
    )
    val Username = TextStyle(
        fontFamily = TikTokFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 19.sp,
    )
    val Caption = TextStyle(
        fontFamily = TikTokFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    )
    val CaptionHashtag = TextStyle(
        fontFamily = TikTokFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    )
    val UsernameList = TextStyle(
        fontFamily = TikTokFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 19.sp,
    )
    val ActionCount = TextStyle(
        fontFamily = TikTokFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 16.sp,
    )
    val Music = TextStyle(
        fontFamily = TikTokFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 16.sp,
    )
    val Body = TextStyle(
        fontFamily = TikTokFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    )
    val Meta = TextStyle(
        fontFamily = TikTokFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    )
    val Tab = TextStyle(
        fontFamily = TikTokFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.1.sp,
    )
    val ButtonPrimary = TextStyle(
        fontFamily = TikTokFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 18.sp,
    )
    val ButtonSecondary = TextStyle(
        fontFamily = TikTokFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 16.sp,
    )
    val Follow = TextStyle(
        fontFamily = TikTokFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 16.sp,
    )
    val Chip = TextStyle(
        fontFamily = TikTokFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 15.sp,
    )
}

// Map onto Material 3 slots so stock components inherit TikTok typography
val TikTokTypography = Typography(
    displaySmall = TikTokText.DisplayName,
    headlineMedium = TikTokText.DisplayName,
    headlineSmall = TikTokText.SheetTitle,
    titleLarge = TikTokText.SheetTitle,
    titleMedium = TikTokText.Username,
    titleSmall = TikTokText.UsernameList,
    bodyLarge = TikTokText.Caption,
    bodyMedium = TikTokText.Body,
    bodySmall = TikTokText.Meta,
    labelLarge = TikTokText.ButtonPrimary,
    labelMedium = TikTokText.Chip,
    labelSmall = TikTokText.Tab,
)

// For Text overlaid on video/photo frames
fun TextStyle.onVideo(): TextStyle = copy(
    shadow = Shadow(
        color = TikTokColors.ScrimMedium,
        offset = Offset(0f, 1f),
        blurRadius = 4f,
    ),
)

// For icons / glyphs overlaid on video/photo frames
fun Modifier.tiktokIconShadow(): Modifier = this.shadow(
    elevation = 3.dp,
    clip = false,
    ambientColor = TikTokColors.ScrimLight,
    spotColor = TikTokColors.ScrimLight,
)
