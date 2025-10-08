package com.bibble.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.bibble.app.data.models.AppTheme

private val DarkColorScheme = darkColorScheme(
    primary = PowderBlue400,
    secondary = SoftPink400,
    tertiary = SoftYellow400,
    background = BibbleGray900,
    surface = BibbleGray800,
    onPrimary = BibbleWhite,
    onSecondary = BibbleWhite,
    onTertiary = BibbleBlack,
    onBackground = BibbleWhite,
    onSurface = BibbleWhite,
)

private val LightColorScheme = lightColorScheme(
    primary = PowderBlue500,
    secondary = SoftPink500,
    tertiary = SoftYellow500,
    background = BibbleWhite,
    surface = BibbleGray50,
    onPrimary = BibbleWhite,
    onSecondary = BibbleWhite,
    onTertiary = BibbleBlack,
    onBackground = BibbleBlack,
    onSurface = BibbleBlack,
)

// Theme-specific color schemes
fun getThemeColors(theme: AppTheme, isDark: Boolean = false): BibbleColors {
    return when (theme) {
        AppTheme.POWDER_BLUE -> BibbleColors(
            primary = if (isDark) PowderBlue400 else PowderBlue500,
            primaryVariant = if (isDark) PowderBlue300 else PowderBlue600,
            secondary = if (isDark) PowderBlue300 else PowderBlue400,
            background = if (isDark) BibbleGray900 else BibbleWhite,
            surface = if (isDark) BibbleGray800 else PowderBlue50,
            onPrimary = BibbleWhite,
            onSecondary = BibbleWhite,
            onBackground = if (isDark) BibbleWhite else BibbleBlack,
            onSurface = if (isDark) BibbleWhite else BibbleBlack,
            accent = PowderBlue200,
            success = BibbleSuccess,
            warning = BibbleWarning,
            error = BibbleError,
            info = BibbleInfo
        )
        AppTheme.SOFT_PINK -> BibbleColors(
            primary = if (isDark) SoftPink400 else SoftPink500,
            primaryVariant = if (isDark) SoftPink300 else SoftPink600,
            secondary = if (isDark) SoftPink300 else SoftPink400,
            background = if (isDark) BibbleGray900 else BibbleWhite,
            surface = if (isDark) BibbleGray800 else SoftPink50,
            onPrimary = BibbleWhite,
            onSecondary = BibbleWhite,
            onBackground = if (isDark) BibbleWhite else BibbleBlack,
            onSurface = if (isDark) BibbleWhite else BibbleBlack,
            accent = SoftPink200,
            success = BibbleSuccess,
            warning = BibbleWarning,
            error = BibbleError,
            info = BibbleInfo
        )
        AppTheme.SOFT_YELLOW -> BibbleColors(
            primary = if (isDark) SoftYellow400 else SoftYellow500,
            primaryVariant = if (isDark) SoftYellow300 else SoftYellow600,
            secondary = if (isDark) SoftYellow300 else SoftYellow400,
            background = if (isDark) BibbleGray900 else BibbleWhite,
            surface = if (isDark) BibbleGray800 else SoftYellow50,
            onPrimary = BibbleBlack,
            onSecondary = BibbleBlack,
            onBackground = if (isDark) BibbleWhite else BibbleBlack,
            onSurface = if (isDark) BibbleWhite else BibbleBlack,
            accent = SoftYellow200,
            success = BibbleSuccess,
            warning = BibbleWarning,
            error = BibbleError,
            info = BibbleInfo
        )
        AppTheme.SOFT_GREEN -> BibbleColors(
            primary = if (isDark) SoftGreen400 else SoftGreen500,
            primaryVariant = if (isDark) SoftGreen300 else SoftGreen600,
            secondary = if (isDark) SoftGreen300 else SoftGreen400,
            background = if (isDark) BibbleGray900 else BibbleWhite,
            surface = if (isDark) BibbleGray800 else SoftGreen50,
            onPrimary = BibbleWhite,
            onSecondary = BibbleWhite,
            onBackground = if (isDark) BibbleWhite else BibbleBlack,
            onSurface = if (isDark) BibbleWhite else BibbleBlack,
            accent = SoftGreen200,
            success = BibbleSuccess,
            warning = BibbleWarning,
            error = BibbleError,
            info = BibbleInfo
        )
    }
}

data class BibbleColors(
    val primary: Color,
    val primaryVariant: Color,
    val secondary: Color,
    val background: Color,
    val surface: Color,
    val onPrimary: Color,
    val onSecondary: Color,
    val onBackground: Color,
    val onSurface: Color,
    val accent: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val info: Color
)

val LocalBibbleColors = staticCompositionLocalOf { getThemeColors(AppTheme.POWDER_BLUE) }

@Composable
fun BibbleTheme(
    theme: AppTheme = AppTheme.POWDER_BLUE,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = getThemeColors(theme, darkTheme)
    
    CompositionLocalProvider(LocalBibbleColors provides colors) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            content = content
        )
    }
}