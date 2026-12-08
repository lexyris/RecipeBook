package ru.krotova.recipebook.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import ru.krotova.recipebook.R

val Paper = Color(0xFFF7F0E6)
val PaperDeep = Color(0xFFEFE4D4)
val CardIvory = Color(0xFFFFFBF5)
val Terracotta = Color(0xFFC45C3E)
val Sage = Color(0xFF6E8B74)
val SageSoft = Color(0xFFD7E3D4)
val Ink = Color(0xFF2C211C)
val InkMuted = Color(0xFF6B5A52)
val Gold = Color(0xFFC49A3C)

val Playfair = FontFamily(
    Font(R.font.playfair_semibold, FontWeight.SemiBold),
    Font(R.font.playfair_bold, FontWeight.Bold)
)
val Nunito = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold)
)

private val Colors = lightColorScheme(
    primary = Terracotta,
    onPrimary = Color.White,
    secondary = Sage,
    background = Paper,
    onBackground = Ink,
    surface = CardIvory,
    onSurface = Ink,
    surfaceVariant = PaperDeep,
    onSurfaceVariant = InkMuted
)

private val Types = Typography(
    displayLarge = TextStyle(fontFamily = Playfair, fontWeight = FontWeight.Bold, fontSize = 34.sp, color = Ink),
    headlineMedium = TextStyle(fontFamily = Playfair, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, color = Ink),
    titleLarge = TextStyle(fontFamily = Playfair, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, color = Ink),
    titleMedium = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = Ink),
    bodyLarge = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Normal, fontSize = 16.sp, color = Ink, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Normal, fontSize = 14.sp, color = InkMuted, lineHeight = 20.sp),
    labelLarge = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Ink)
)

@Composable
fun RecipeBookTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, typography = Types, content = content)
}
