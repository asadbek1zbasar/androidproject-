package com.example.andproject.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = ShelfInk,
    onPrimary = LabelWhite,
    primaryContainer = ShelfInkContainer,
    onPrimaryContainer = OnShelfInkContainer,
    secondary = SteelGrey,
    onSecondary = LabelWhite,
    secondaryContainer = SteelGreyContainer,
    onSecondaryContainer = OnSteelGreyContainer,
    tertiary = TapeAmberInk,
    onTertiary = LabelWhite,
    tertiaryContainer = TapeAmberContainer,
    onTertiaryContainer = OnTapeAmberContainer,
    background = ConcreteBackground,
    onBackground = ConcreteInk,
    surface = ConcreteSurface,
    onSurface = ConcreteInk,
    surfaceVariant = ConcreteHigh,
    onSurfaceVariant = ConcreteInkVariant,
    surfaceContainerLowest = LabelWhite,
    surfaceContainerLow = ConcreteLow,
    surfaceContainer = ConcreteMid,
    surfaceContainerHigh = ConcreteHigh,
    surfaceContainerHighest = ConcreteHighest,
    outline = ConcreteOutline,
    outlineVariant = ConcreteOutlineVariant,
    error = CrateRedInk,
    onError = LabelWhite,
    errorContainer = CrateRedContainer,
    onErrorContainer = OnCrateRedContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = ShelfInkDark,
    onPrimary = OnShelfInkDark,
    primaryContainer = ShelfInkContainerDark,
    onPrimaryContainer = OnShelfInkContainerDark,
    secondary = SteelGreyDark,
    onSecondary = OnSteelGreyDark,
    secondaryContainer = SteelGreyContainerDark,
    onSecondaryContainer = OnSteelGreyContainerDark,
    tertiary = TapeAmberDark,
    onTertiary = OnTapeAmberDark,
    tertiaryContainer = TapeAmberContainerDark,
    onTertiaryContainer = OnTapeAmberContainerDark,
    background = NightBackground,
    onBackground = NightInk,
    surface = NightSurface,
    onSurface = NightInk,
    surfaceVariant = NightHigh,
    onSurfaceVariant = NightInkVariant,
    surfaceContainerLowest = NightLowest,
    surfaceContainerLow = NightLow,
    surfaceContainer = NightMid,
    surfaceContainerHigh = NightHigh,
    surfaceContainerHighest = NightHighest,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant,
    error = CrateRedDark,
    onError = OnCrateRedDark,
    errorContainer = CrateRedContainerDark,
    onErrorContainer = CrateRedContainer
)

// Radius follows size: small controls stay tight, containers get softer.
private val StockShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val LocalStockColors = staticCompositionLocalOf { LightStockColors }

/** `MaterialTheme.stock.low` etc. — status colours that follow the current theme. */
val MaterialTheme.stock: StockColors
    @Composable
    @ReadOnlyComposable
    get() = LocalStockColors.current

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun AndprojectTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Off by default: the stock colours only work against the Qoyma palette.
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

    // The theme is switched inside the app, so system bar icons must follow it too.
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity()?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(
        LocalStockColors provides if (darkTheme) DarkStockColors else LightStockColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = StockShapes,
            content = content
        )
    }
}
