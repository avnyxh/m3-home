package com.fenyx.jtv.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme
import androidx.tv.material3.lightColorScheme

private fun tvScheme(c: JtvColors) = if (c.isDark) darkColorScheme(
    primary = c.acc, onPrimary = c.accTx, primaryContainer = c.primaryContainer, onPrimaryContainer = c.onPrimaryContainer,
    secondary = c.t2, onSecondary = c.bg, background = c.bg, onBackground = c.tx,
    surface = c.s1, onSurface = c.tx, surfaceVariant = c.s2, onSurfaceVariant = c.t2,
    inverseSurface = c.inv, inverseOnSurface = c.invTx, border = c.line, error = c.error,
) else lightColorScheme(
    primary = c.acc, onPrimary = c.accTx, primaryContainer = c.primaryContainer, onPrimaryContainer = c.onPrimaryContainer,
    secondary = c.t2, onSecondary = c.bg, background = c.bg, onBackground = c.tx,
    surface = c.s1, onSurface = c.tx, surfaceVariant = c.s2, onSurfaceVariant = c.t2,
    inverseSurface = c.inv, inverseOnSurface = c.invTx, border = c.line, error = c.error,
)

/**
 * App theme. [themeMode] is the stored setting ("system" | "dark" | "light" | null). TV defaults to dark
 * (living rooms, OLED/LCD bloom); phone and tablet follow the system unless the user picks one.
 */
@Composable
fun JioTVGoTVTheme(
    form: FormFactor = FormFactor.Tv,
    themeMode: String? = null,
    accent: String? = null,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val dark = when (themeMode) {
        "dark" -> true
        "light" -> false
        "system" -> systemDark
        else -> form == FormFactor.Tv || systemDark
    }
    val colors = remember(dark, accent) { (if (dark) JtvDark else JtvLight).withAccent(accent) }
    val scheme = remember(colors) { tvScheme(colors) }
    // Status/navigation bar icons follow the theme (dark icons on the light background).
    val view = androidx.compose.ui.platform.LocalView.current
    if (!view.isInEditMode) {
        androidx.compose.runtime.SideEffect {
            val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
            androidx.core.view.WindowInsetsControllerCompat(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
    CompositionLocalProvider(LocalJtvColors provides colors, LocalFormFactor provides form, LocalAccentKey provides accent) {
        MaterialTheme(colorScheme = scheme, typography = Typography) {
            // Mobile Material components (fields, switches, sliders and progress) share the TV palette.
            val materialColors = remember(colors) {
                if (colors.isDark) androidx.compose.material3.darkColorScheme(
                    primary = colors.acc, onPrimary = colors.accTx,
                    primaryContainer = colors.primaryContainer, onPrimaryContainer = colors.onPrimaryContainer,
                    secondary = colors.t2, onSecondary = colors.bg,
                    background = colors.bg, onBackground = colors.tx,
                    surface = colors.s1, onSurface = colors.tx,
                    surfaceVariant = colors.s2, onSurfaceVariant = colors.t2,
                    outline = colors.line, error = colors.error,
                ) else androidx.compose.material3.lightColorScheme(
                    primary = colors.acc, onPrimary = colors.accTx,
                    primaryContainer = colors.primaryContainer, onPrimaryContainer = colors.onPrimaryContainer,
                    secondary = colors.t2, onSecondary = colors.bg,
                    background = colors.bg, onBackground = colors.tx,
                    surface = colors.s1, onSurface = colors.tx,
                    surfaceVariant = colors.s2, onSurfaceVariant = colors.t2,
                    outline = colors.line, error = colors.error,
                )
            }
            androidx.compose.material3.MaterialTheme(
                colorScheme = materialColors,
                shapes = androidx.compose.material3.Shapes(
                    extraSmall = JtvShapes.Small, small = JtvShapes.Logo,
                    medium = JtvShapes.Medium, large = JtvShapes.Large, extraLarge = JtvShapes.Panel,
                ), content = content,
            )
        }
    }
}
