package com.nova.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object NovaColors {
    val Background = Color(0xFF121214)
    val Surface = Color(0xFF1C1C21)
    val SurfaceHigh = Color(0xFF26262D)
    val Outline = Color(0xFF33333D)
    val Purple = Color(0xFF8B5CF6)
    val Blue = Color(0xFF3B9CFF)
    val TextPrimary = Color(0xFFF4F4F8)
    val TextSecondary = Color(0xFF9A9AAD)
}

private val NovaTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold,
        fontSize = 28.sp, letterSpacing = (-0.5).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 17.sp
    ),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 14.sp),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 11.sp
    )
)

@Composable
fun NovaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = NovaColors.Purple,
            secondary = NovaColors.Blue,
            background = NovaColors.Background,
            surface = NovaColors.Surface,
            onBackground = NovaColors.TextPrimary,
            onSurface = NovaColors.TextPrimary
        ),
        typography = NovaTypography,
        content = content
    )
}
