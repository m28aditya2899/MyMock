package com.mymock.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Centralized Design Tokens — ubah palet warna, tipografi, atau radius sudut di sini
 * untuk langsung mengubah tampilan seluruh aplikasi MyMock.
 */
object MyMockPalette {
    val TealPrimary = Color(0xFF0F766E)
    val TealOnPrimary = Color(0xFFFFFFFF)
    val TealContainer = Color(0xFFCCFBF1)
    val TealOnContainer = Color(0xFF042F2E)

    val TealPrimaryDark = Color(0xFF5EEAD4)
    val TealOnPrimaryDark = Color(0xFF042F2E)
    val TealContainerDark = Color(0xFF115E59)
    val TealOnContainerDark = Color(0xFFCCFBF1)

    val MockActiveGreen = Color(0xFF16A34A)
    val MockStopRed = Color(0xFFDC2626)
    val PinAmber = Color(0xFFD97706)
}

private val LightColorScheme = lightColorScheme(
    primary = MyMockPalette.TealPrimary,
    onPrimary = MyMockPalette.TealOnPrimary,
    primaryContainer = MyMockPalette.TealContainer,
    onPrimaryContainer = MyMockPalette.TealOnContainer,
    secondary = Color(0xFF475569),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE2E8F0),
    onSecondaryContainer = Color(0xFF0F172A),
    surface = Color(0xFFF8FAFC),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF475569),
    error = MyMockPalette.MockStopRed
)

private val DarkColorScheme = darkColorScheme(
    primary = MyMockPalette.TealPrimaryDark,
    onPrimary = MyMockPalette.TealOnPrimaryDark,
    primaryContainer = MyMockPalette.TealContainerDark,
    onPrimaryContainer = MyMockPalette.TealOnContainerDark,
    secondary = Color(0xFF94A3B8),
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF1E293B),
    onSecondaryContainer = Color(0xFFE2E8F0),
    surface = Color(0xFF0F172A),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF94A3B8),
    error = Color(0xFFF87171)
)

val MyMockShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

val MyMockTypography = Typography(
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun MyMockTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MyMockTypography,
        shapes = MyMockShapes,
        content = content
    )
}
