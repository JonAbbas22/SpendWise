package com.example.expensetracker.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class SpendWiseExtraColors(
    val isDark: Boolean,
    val card: Color,
    val cardElevated: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val income: Color,
    val incomeSoft: Color,
    val expense: Color,
    val expenseSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val outlineSubtle: Color,
    val accentText: Color
)

private val DarkExtraColors = SpendWiseExtraColors(
    isDark = true,
    card = DarkCard,
    cardElevated = DarkCardElevated,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    income = IncomeGreen,
    incomeSoft = IncomeGreenSoft,
    expense = ExpenseRed,
    expenseSoft = ExpenseRedSoft,
    warning = WarningAmber,
    warningSoft = WarningAmberSoft,
    outlineSubtle = DarkOutline,
    accentText = NeonLime
)

private val LightExtraColors = SpendWiseExtraColors(
    isDark = false,
    card = LightCard,
    cardElevated = LightCardElevated,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    income = Color(0xFF16A34A),
    incomeSoft = Color(0x1E16A34A),
    expense = Color(0xFFDC2626),
    expenseSoft = Color(0x1EDC2626),
    warning = Color(0xFFD97706),
    warningSoft = Color(0x1ED97706),
    outlineSubtle = LightOutline,
    accentText = LimeDeepAccent
)

val LocalSpendWiseColors = staticCompositionLocalOf { DarkExtraColors }

private val DarkColorScheme = darkColorScheme(
    primary = NeonLime,
    onPrimary = DarkBackground,
    primaryContainer = LimeSoftTint,
    onPrimaryContainer = NeonLime,
    secondary = NeonLimeDark,
    onSecondary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkCard,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkCardElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    error = ExpenseRed,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = NeonLime,
    onPrimary = DarkBackground,
    primaryContainer = Color(0xFFE7F9BE),
    onPrimaryContainer = LimeDeepAccent,
    secondary = LimeDeepAccent,
    onSecondary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightCard,
    onSurface = LightTextPrimary,
    surfaceVariant = LightCardElevated,
    onSurfaceVariant = LightTextSecondary,
    outline = LightOutline,
    error = Color(0xFFDC2626),
    onError = Color.White
)

private val SpendWiseShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object SpendWiseTheme {
    val colors: SpendWiseExtraColors
        @Composable
        get() = LocalSpendWiseColors.current
}

@Composable
fun SpendWiseTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = if (darkTheme) DarkExtraColors else LightExtraColors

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

    CompositionLocalProvider(LocalSpendWiseColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SpendWiseTypography,
            shapes = SpendWiseShapes,
            content = content
        )
    }
}
