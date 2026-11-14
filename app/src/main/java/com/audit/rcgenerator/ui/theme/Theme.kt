package com.audit.rcgenerator.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.audit.rcgenerator.R

// Bundled Tamil Font Family
val TamilFontFamily = FontFamily(
    Font(R.font.noto_sans_tamil, FontWeight.Normal),
    Font(R.font.noto_sans_tamil, FontWeight.Medium),
    Font(R.font.noto_sans_tamil, FontWeight.Bold)
)

val CooperativePrimary = Color(0xFF1B5E20)
val CooperativePrimaryDark = Color(0xFF003300)
val CooperativeSecondary = Color(0xFF2E7D32)
val CooperativeTertiary = Color(0xFF0D47A1)
val BalanceGreen = Color(0xFF2E7D32)
val WarningAmber = Color(0xFFE65100)
val ErrorRed = Color(0xFFC62828)

private val LightColorScheme = lightColorScheme(
    primary = CooperativePrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8F5E9),
    onPrimaryContainer = CooperativePrimaryDark,
    secondary = CooperativeSecondary,
    onSecondary = Color.White,
    tertiary = CooperativeTertiary,
    background = Color(0xFFF9FBF9),
    surface = Color.White,
    onSurface = Color(0xFF1C1B1F),
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun RCGeneratorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography(),
        content = content
    )
}

