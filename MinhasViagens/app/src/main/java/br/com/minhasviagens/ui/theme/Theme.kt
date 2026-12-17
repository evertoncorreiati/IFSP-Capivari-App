package br.com.minhasviagens.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape

// Paleta neutra com um único tom de destaque (azul petróleo escuro)
private val Grafite = Color(0xFF18181B)
private val Cinza700 = Color(0xFF3F3F46)
private val Cinza500 = Color(0xFF71717A)
private val Cinza300 = Color(0xFFD4D4D8)
private val Cinza200 = Color(0xFFE4E4E7)
private val Cinza100 = Color(0xFFF4F4F5)
private val OffWhite = Color(0xFFFAFAF9)
private val Destaque = Color(0xFF1E4E79)

private val Claro = lightColorScheme(
    primary = Grafite,
    onPrimary = Color.White,
    primaryContainer = Grafite,
    onPrimaryContainer = Color.White,
    secondary = Cinza700,
    onSecondary = Color.White,
    secondaryContainer = Cinza200,
    onSecondaryContainer = Grafite,
    tertiary = Destaque,
    onTertiary = Color.White,
    background = OffWhite,
    onBackground = Grafite,
    surface = OffWhite,
    onSurface = Grafite,
    surfaceVariant = Cinza100,
    onSurfaceVariant = Cinza500,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Cinza100,
    surfaceContainerHigh = Cinza100,
    surfaceContainerHighest = Cinza200,
    outline = Cinza300,
    outlineVariant = Cinza200,
    error = Color(0xFFB91C1C)
)

private val Escuro = darkColorScheme(
    primary = Color(0xFFF4F4F5),
    onPrimary = Grafite,
    primaryContainer = Color(0xFF27272A),
    onPrimaryContainer = Color(0xFFF4F4F5),
    secondary = Cinza300,
    onSecondary = Grafite,
    secondaryContainer = Color(0xFF3F3F46),
    onSecondaryContainer = Color(0xFFF4F4F5),
    tertiary = Color(0xFF93C5FD),
    onTertiary = Grafite,
    background = Color(0xFF0F0F11),
    onBackground = Color(0xFFF4F4F5),
    surface = Color(0xFF0F0F11),
    onSurface = Color(0xFFF4F4F5),
    surfaceVariant = Color(0xFF1C1C1F),
    onSurfaceVariant = Color(0xFFA1A1AA),
    surfaceContainerLowest = Color(0xFF18181B),
    surfaceContainerLow = Color(0xFF18181B),
    surfaceContainer = Color(0xFF1C1C1F),
    surfaceContainerHigh = Color(0xFF27272A),
    surfaceContainerHighest = Color(0xFF3F3F46),
    outline = Color(0xFF3F3F46),
    outlineVariant = Color(0xFF27272A)
)

private val base = Typography()

private val Tipografia = Typography(
    displaySmall = base.displaySmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp),
    headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp),
    headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.6.sp),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.8.sp)
)

private val Formas = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun MinhasViagensTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) Escuro else Claro,
        typography = Tipografia,
        shapes = Formas,
        content = content
    )
}
