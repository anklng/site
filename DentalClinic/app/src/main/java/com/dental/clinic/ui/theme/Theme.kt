package com.dental.clinic.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ─────────────── Цветовая палитра ───────────────
val DentalBlue       = Color(0xFF1A6FBE)
val DentalBlueDark   = Color(0xFF0D4F8A)
val DentalBlueLight  = Color(0xFFE8F1FB)
val DentalMint       = Color(0xFF21A884)
val DentalMintLight  = Color(0xFFE6F7F3)
val DentalRed        = Color(0xFFE53935)
val DentalOrange     = Color(0xFFF57C00)
val DentalGray       = Color(0xFF78909C)
val DentalLightGray  = Color(0xFFF5F7FA)
val DentalWhite      = Color(0xFFFFFFFF)
val DentalDark       = Color(0xFF1C2B3A)

private val LightColors = lightColorScheme(
    primary          = DentalBlue,
    onPrimary        = Color.White,
    primaryContainer = DentalBlueLight,
    onPrimaryContainer = DentalBlueDark,
    secondary        = DentalMint,
    onSecondary      = Color.White,
    secondaryContainer = DentalMintLight,
    background       = DentalLightGray,
    onBackground     = DentalDark,
    surface          = DentalWhite,
    onSurface        = DentalDark,
    error            = DentalRed,
    outline          = Color(0xFFCFD8DC)
)

private val DarkColors = darkColorScheme(
    primary          = Color(0xFF5BA4E6),
    onPrimary        = Color(0xFF003063),
    primaryContainer = Color(0xFF0D4F8A),
    secondary        = Color(0xFF4ECBA9),
    onSecondary      = Color(0xFF00382A),
    background       = Color(0xFF121C26),
    onBackground     = Color(0xFFE1E8F0),
    surface          = Color(0xFF1A2535),
    onSurface        = Color(0xFFE1E8F0),
    error            = Color(0xFFFF8A80)
)

@Composable
fun DentalClinicTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = DentalTypography,
        content = content
    )
}

val DentalTypography = Typography(
    headlineLarge = TextStyle(fontWeight = FontWeight.Bold,   fontSize = 28.sp, letterSpacing = (-0.5).sp),
    headlineMedium= TextStyle(fontWeight = FontWeight.Bold,   fontSize = 22.sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.SemiBold,fontSize = 18.sp),
    titleLarge    = TextStyle(fontWeight = FontWeight.SemiBold,fontSize = 20.sp),
    titleMedium   = TextStyle(fontWeight = FontWeight.Medium, fontSize = 16.sp),
    titleSmall    = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp),
    bodyLarge     = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp),
    bodyMedium    = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp),
    bodySmall     = TextStyle(fontWeight = FontWeight.Normal, fontSize = 12.sp),
    labelLarge    = TextStyle(fontWeight = FontWeight.SemiBold,fontSize = 14.sp),
)
