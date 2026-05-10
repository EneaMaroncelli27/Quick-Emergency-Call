package com.quickcall.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val AppColors = lightColorScheme(
    primary            = Color(0xFF2E7D32),
    onPrimary          = Color.White,
    primaryContainer   = Color(0xFFC8E6C9),
    onPrimaryContainer = Color(0xFF003300),
    secondary          = Color(0xFF1B5E20),
    onSecondary        = Color.White,
    surface            = Color(0xFFF4F4F4),
    onSurface          = Color(0xFF1A1A1A),
    background         = Color(0xFFFFFFFF),
    onBackground       = Color(0xFF1A1A1A),
    error              = Color(0xFFB71C1C),
    onError            = Color.White,
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold),
    bodyLarge      = TextStyle(fontSize = 18.sp),
    bodyMedium     = TextStyle(fontSize = 16.sp),
    bodySmall      = TextStyle(fontSize = 14.sp),
    labelLarge     = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Medium),
    labelMedium    = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
)

@Composable
fun QuickCallTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColors,
        typography  = AppTypography,
        content     = content
    )
}
