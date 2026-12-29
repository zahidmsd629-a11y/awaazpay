package com.awaazpay.soundbox.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val EmeraldPrimary = Color(0xFF0B6E4F)
val EmeraldDark = Color(0xFF074D37)
val EmeraldSoft = Color(0xFFE6F4EE)
val GoldAccent = Color(0xFFD4A017)
val GoldSoft = Color(0xFFFFF8E1)
val ExpenseRed = Color(0xFFC62828)
val ExpenseSoft = Color(0xFFFDECEC)
val SurfaceBg = Color(0xFFF5F8F6)
val CardWhite = Color(0xFFFFFFFF)
val CardBorder = Color(0xFFE2EBE5)
val InkDark = Color(0xFF13221C)
val InkMuted = Color(0xFF5A6D64)

private val AwaazPayColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldDark,
    secondary = GoldAccent,
    onSecondary = Color(0xFF1E1600),
    secondaryContainer = GoldSoft,
    background = SurfaceBg,
    onBackground = InkDark,
    surface = CardWhite,
    onSurface = InkDark,
    surfaceVariant = Color(0xFFEDF3EF),
    onSurfaceVariant = InkMuted,
    error = ExpenseRed,
    outline = CardBorder
)

private val AwaazPayTypography = Typography(
    headlineLarge = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp, color = InkDark),
    headlineMedium = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = InkDark),
    titleLarge = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = InkDark),
    titleMedium = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = InkDark),
    bodyLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal, color = InkDark),
    bodyMedium = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Normal, color = InkMuted),
    labelLarge = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium, color = InkMuted)
)

@Composable
fun AwaazPayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AwaazPayColors,
        typography = AwaazPayTypography,
        content = content
    )
}
