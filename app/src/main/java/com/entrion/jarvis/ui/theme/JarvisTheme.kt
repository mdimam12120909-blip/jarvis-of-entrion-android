package com.entrion.jarvis.ui.theme

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object JarvisColors {
    val DeepNavy = Color(0xFF030612)
    val MidnightSlate = Color(0xFF091228)
    val CyanCore = Color(0xFF22D3EE)
    val ElectricBlue = Color(0xFF3B82F6)
    val DeepViolet = Color(0xFF8B5CF6)
    val EmeraldListen = Color(0xFF10B981)
    val AmberSpeak = Color(0xFFF59E0B)
    val CrimsonError = Color(0xFFEF4444)
    val TextPrimary = Color(0xFFF1F5F9)
    val TextSecondary = Color(0xFF94A3B8)
    val GlassSpecularTop = Color(0x47FFFFFF)
    val GlassSpecularBottom = Color(0x14FFFFFF)
    val GlassFillStart = Color(0x1FFFFFFF)
    val GlassFillEnd = Color(0x08FFFFFF)
}

private val JarvisColorScheme = darkColorScheme(
    primary = JarvisColors.CyanCore,
    secondary = JarvisColors.ElectricBlue,
    tertiary = JarvisColors.DeepViolet,
    background = JarvisColors.DeepNavy,
    surface = JarvisColors.MidnightSlate,
    onPrimary = JarvisColors.DeepNavy,
    onBackground = JarvisColors.TextPrimary,
    onSurface = JarvisColors.TextPrimary,
    error = JarvisColors.CrimsonError
)

private val JarvisTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        letterSpacing = 0.6.sp,
        color = JarvisColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        letterSpacing = 0.4.sp,
        color = JarvisColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = JarvisColors.TextPrimary
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        letterSpacing = 1.2.sp,
        color = JarvisColors.CyanCore
    )
)

/**
 * Liquid Glassmorphism surface modifier with multi-stop refractive border
 * and translucent gradient layering.
 */
fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(24.dp),
    borderWidth: Dp = 1.dp,
    accentGlow: Color = JarvisColors.GlassSpecularTop
): Modifier = this
    .clip(shape)
    .background(
        brush = Brush.linearGradient(
            colors = listOf(
                JarvisColors.GlassFillStart,
                JarvisColors.GlassFillEnd
            )
        )
    )
    .border(
        width = borderWidth,
        brush = Brush.linearGradient(
            colors = listOf(
                accentGlow,
                JarvisColors.GlassSpecularBottom
            )
        ),
        shape = shape
    )

@Composable
fun JarvisOfEntrionTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = JarvisColorScheme,
        typography = JarvisTypography,
        content = content
    )
}
