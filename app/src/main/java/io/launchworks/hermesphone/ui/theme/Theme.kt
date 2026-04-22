package io.launchworks.hermesphone.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat

private val HermesLightColorScheme: ColorScheme = lightColorScheme(
    primary = HermesPrimary,
    onPrimary = HermesOnPrimary,
    primaryContainer = HermesPrimaryContainer,
    onPrimaryContainer = HermesOnPrimaryContainer,
    secondary = HermesSecondary,
    onSecondary = HermesOnSecondary,
    secondaryContainer = HermesSecondaryContainer,
    onSecondaryContainer = HermesOnSecondaryContainer,
    tertiary = HermesTertiary,
    onTertiary = HermesOnTertiary,
    tertiaryContainer = HermesTertiaryContainer,
    onTertiaryContainer = HermesOnTertiaryContainer,
    error = HermesError,
    onError = HermesOnError,
    errorContainer = HermesErrorContainer,
    onErrorContainer = HermesOnErrorContainer,
    background = HermesBackground,
    onBackground = HermesOnBackground,
    surface = HermesSurface,
    onSurface = HermesOnSurface,
    surfaceVariant = HermesSurfaceVariant,
    onSurfaceVariant = HermesOnSurfaceVariant,
    outline = HermesOutline,
    inversePrimary = HermesInversePrimary,
    inverseSurface = HermesInverseSurface,
    inverseOnSurface = HermesInverseOnSurface,
    surfaceTint = HermesSurfaceTint,
    scrim = HermesScrim
)

private val HermesDarkColorScheme: ColorScheme = darkColorScheme(
    primary = HermesPrimary,
    onPrimary = HermesOnPrimary,
    primaryContainer = HermesPrimaryContainer,
    onPrimaryContainer = HermesOnPrimaryContainer,
    secondary = HermesSecondary,
    onSecondary = HermesOnSecondary,
    secondaryContainer = HermesSecondaryContainer,
    onSecondaryContainer = HermesOnSecondaryContainer,
    tertiary = HermesTertiary,
    onTertiary = HermesOnTertiary,
    tertiaryContainer = HermesTertiaryContainer,
    onTertiaryContainer = HermesOnTertiaryContainer,
    error = HermesError,
    onError = HermesOnError,
    errorContainer = HermesErrorContainer,
    onErrorContainer = HermesOnErrorContainer,
    background = HermesOnBackground,           // dark background = dark brown
    onBackground = HermesBackground,
    surface = HermesOnBackground,
    onSurface = HermesBackground,
    surfaceVariant = HermesPrimaryContainer,
    onSurfaceVariant = HermesSurfaceVariant,
    outline = HermesOutline,
    inversePrimary = HermesInversePrimary,
    inverseSurface = HermesInverseSurface,
    inverseOnSurface = HermesInverseOnSurface,
    surfaceTint = HermesSurfaceTint,
    scrim = HermesScrim
)

@Composable
fun HermesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) HermesDarkColorScheme else HermesLightColorScheme
    val view = LocalView.current
    val context = LocalContext.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (context as? Activity)?.window
            if (window != null) {
                WindowCompat.setDecorFitsSystemWindows(window, false)
                WindowInsetsControllerCompat(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowInsetsControllerCompat(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = HermesTypography,
        shapes = HermesShapes,
        content = content
    )
}
