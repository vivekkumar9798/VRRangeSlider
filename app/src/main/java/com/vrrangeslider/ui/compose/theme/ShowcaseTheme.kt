package com.vrrangeslider.ui.compose.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.vrrangeslider.R

val Sora = FontFamily(
    Font(R.font.sora_regular, FontWeight.Normal),
    Font(R.font.sora_semibold, FontWeight.SemiBold),
    Font(R.font.sora_bold, FontWeight.Bold),
)

object ShowcaseColors {
    val Cobalt = Color(0xFF2747E8)
    val Marigold = Color(0xFFFFB020)
    val Coral = Color(0xFFFF6B5B)
    val Teal = Color(0xFF0FA37F)
    val Ink = Color(0xFF141B2D)
    val Slate = Color(0xFF66708A)
    val Mist = Color(0xFFEEF1F7)
    val Violet = Color(0xFF7B3FF2)
    val Pink = Color(0xFFF2508B)
    val Sky = Color(0xFF2BB5E8)
    val HeroStart = Color(0xFF1E1B6E)
    val HeroMiddle = Color(0xFF2F45D8)
    val HeroEnd = Color(0xFF0EA5E9)
    val CardShadow = Color(0x331E1B6E)
}

private val LightScheme = lightColorScheme(
    primary = ShowcaseColors.Cobalt,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE3E8FF),
    secondary = ShowcaseColors.Marigold,
    background = ShowcaseColors.Mist,
    surface = Color.White,
    onSurface = ShowcaseColors.Ink,
    onSurfaceVariant = ShowcaseColors.Slate,
    outline = Color(0xFFE2E6EF),
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF7B90FF),
    onPrimary = Color(0xFF0E1424),
    primaryContainer = Color(0xFF26305A),
    secondary = ShowcaseColors.Marigold,
    background = Color(0xFF0E1424),
    surface = Color(0xFF182036),
    onSurface = Color(0xFFE8ECF6),
    onSurfaceVariant = Color(0xFF9AA3BC),
    outline = Color(0xFF263049),
)

private val ShowcaseTypography = Typography(
    headlineSmall = TextStyle(fontFamily = Sora, fontWeight = FontWeight.Bold, fontSize = 24.sp, letterSpacing = (-0.01).em),
    titleMedium = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = Sora, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, fontFeatureSettings = "tnum"),
    labelSmall = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 11.sp),
)

@Composable
fun ShowcaseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkScheme else LightScheme,
        typography = ShowcaseTypography,
        content = content,
    )
}
