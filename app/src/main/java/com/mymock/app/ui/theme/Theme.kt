package com.mymock.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

/**
 * Palet Warna Modern Rendah Silau (Low-Glare Modern Slate).
 * Ubah warna di sini kapan saja untuk mengganti nuansa seluruh aplikasi MyMock.
 */
object MyMockPalette {
    // Modern Dark Slate surfaces (nyaman di mata, tidak menyilaukan)
    val SlateBg = Color(0xFF0E131B)
    val SlateSurface = Color(0xFF151C26)
    val SlateCard = Color(0xFF1B2432)
    val SlateSurfaceHigh = Color(0xFF232E3F)
    val SlateBorder = Color(0xFF2E3B4E)

    // Soft modern accents
    val AccentBlue = Color(0xFF5B9CF6)
    val AccentBlueDark = Color(0xFF2563EB)
    val AccentContainerDark = Color(0xFF1B3358)
    val AccentOnContainerDark = Color(0xFFDBEAFE)

    // Semantic status colors (lembut, tidak neon menyilaukan)
    val ActiveEmerald = Color(0xFF34D399)
    val ActiveEmeraldBg = Color(0xFF12352A)
    val StopCoral = Color(0xFFE05A5A)
    val PinAmber = Color(0xFFF0B44C)
    val WarningAmberBg = Color(0xFF342714)

    // Text hierarchy
    val TextPrimaryDark = Color(0xFFE6EDF6)
    val TextSecondaryDark = Color(0xFF94A3B8)
}

private val ModernDarkColorScheme = darkColorScheme(
    primary = MyMockPalette.AccentBlue,
    onPrimary = Color(0xFF0A192F),
    primaryContainer = MyMockPalette.AccentContainerDark,
    onPrimaryContainer = MyMockPalette.AccentOnContainerDark,
    secondary = Color(0xFF94A3B8),
    onSecondary = Color(0xFF0E131B),
    secondaryContainer = MyMockPalette.SlateSurfaceHigh,
    onSecondaryContainer = MyMockPalette.TextPrimaryDark,
    background = MyMockPalette.SlateBg,
    onBackground = MyMockPalette.TextPrimaryDark,
    surface = MyMockPalette.SlateSurface,
    onSurface = MyMockPalette.TextPrimaryDark,
    surfaceContainerLowest = MyMockPalette.SlateBg,
    surfaceContainerLow = MyMockPalette.SlateSurface,
    surfaceContainer = MyMockPalette.SlateCard,
    surfaceContainerHigh = MyMockPalette.SlateSurfaceHigh,
    surfaceVariant = MyMockPalette.SlateSurfaceHigh,
    onSurfaceVariant = MyMockPalette.TextSecondaryDark,
    outline = Color(0xFF475569),
    outlineVariant = MyMockPalette.SlateBorder,
    error = MyMockPalette.StopCoral,
    onError = Color.White
)

private val SoftLightColorScheme = lightColorScheme(
    primary = Color(0xFF2E63B8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE7FA),
    onPrimaryContainer = Color(0xFF102A54),
    secondary = Color(0xFF526071),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE2E8F0),
    onSecondaryContainer = Color(0xFF1E293B),
    background = Color(0xFFEBF0F5),
    onBackground = Color(0xFF182230),
    surface = Color(0xFFF3F6FA),
    onSurface = Color(0xFF182230),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF4F5D70),
    outlineVariant = Color(0xFFCBD5E1),
    error = Color(0xFFC84343)
)

val MyMockShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp)
)

val MyMockTypography = Typography(
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun MyMockTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ModernDarkColorScheme else SoftLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MyMockTypography,
        shapes = MyMockShapes,
        content = content
    )
}
