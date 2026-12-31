package com.fenyx.jtv.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.fenyx.jtv.R

/** Fixed Material 3 colour roles. Channel artwork never changes the component palette. */
@Immutable
data class JtvColors(
    val isDark: Boolean,
    val bg: Color,
    val s1: Color,
    val s2: Color,
    val line: Color,
    val tx: Color,
    val t2: Color,
    val t3: Color,
    val inv: Color,
    val invTx: Color,
    val acc: Color,
    val accTx: Color,
    val plate: Color,
    val error: Color,
) {
    val primaryContainer: Color get() = androidx.compose.ui.graphics.lerp(bg, acc, if (isDark) 0.24f else 0.16f)
    val onPrimaryContainer: Color get() = tx
}

val JtvDark = JtvColors(
    isDark = true,
    bg = Color(0xFF141218), s1 = Color(0xFF211F26), s2 = Color(0xFF2B2930), line = Color(0xFF49454F),
    tx = Color(0xFFE6E0E9), t2 = Color(0xFFCAC4D0), t3 = Color(0xFFAEA9B4),
    inv = Color(0xFFD0BCFF), invTx = Color(0xFF381E72),
    acc = Color(0xFFD0BCFF), accTx = Color(0xFF381E72), plate = Color(0xFF2B2930), error = Color(0xFFFFB4AB),
)

val JtvLight = JtvColors(
    isDark = false,
    bg = Color(0xFFFEF7FF), s1 = Color(0xFFF3EDF7), s2 = Color(0xFFECE6F0), line = Color(0xFFCAC4D0),
    tx = Color(0xFF1D1B20), t2 = Color(0xFF49454F), t3 = Color(0xFF625D69),
    inv = Color(0xFF6750A4), invTx = Color(0xFFFFFFFF),
    acc = Color(0xFF6750A4), accTx = Color(0xFFFFFFFF), plate = Color(0xFF2B2930), error = Color(0xFFB3261E),
)

/** Accent choices: (key, label string resource, dark-theme colour, light-theme colour). Light values are deeper for contrast. */
val ACCENTS = listOf(
    Triple("amber", R.string.accent_amber, Color(0xFFF0A12E) to Color(0xFFE28E0B)),
    Triple("purple", R.string.accent_purple, Color(0xFFD0BCFF) to Color(0xFF6750A4)),
    Triple("blue", R.string.accent_blue, Color(0xFF6CA8FF) to Color(0xFF2563EB)),
    Triple("green", R.string.accent_green, Color(0xFF5FCB86) to Color(0xFF15803D)),
    Triple("rose", R.string.accent_rose, Color(0xFFFF7A90) to Color(0xFFE11D48)),
    Triple("teal", R.string.accent_teal, Color(0xFF3CC8C0) to Color(0xFF0F766E)),
)

/** [base] with the chosen accent; text on the accent is dark or white, whichever reads better. */
fun JtvColors.withAccent(key: String?): JtvColors {
    val a = ACCENTS.firstOrNull { it.first == key } ?: return this
    val acc = if (isDark) a.third.first else a.third.second
    val lum = 0.2126f * acc.red + 0.7152f * acc.green + 0.0722f * acc.blue
    val onAccent = if (lum > 0.45f) Color(0xFF1D1B20) else Color.White
    return copy(acc = acc, accTx = onAccent, inv = acc, invTx = onAccent)
}

/** Platform Roboto with Android's script fallbacks, matching native Material controls. */
object JtvFonts {
    val text = FontFamily.SansSerif
    val wide = FontFamily.SansSerif
}

enum class FormFactor { Tv, Phone, Tablet }

val LocalJtvColors = staticCompositionLocalOf { JtvDark }
val LocalFormFactor = staticCompositionLocalOf { FormFactor.Tv }
val LocalAccentKey = staticCompositionLocalOf<String?> { null }

object Jtv {
    val colors: JtvColors @Composable @ReadOnlyComposable get() = LocalJtvColors.current
    val form: FormFactor @Composable @ReadOnlyComposable get() = LocalFormFactor.current
    val isTv: Boolean @Composable @ReadOnlyComposable get() = LocalFormFactor.current == FormFactor.Tv
    /** Phone held sideways: uses the tablet-style rail/card layouts (the screen is short, not narrow). */
    val isPhoneLandscape: Boolean @Composable @ReadOnlyComposable get() =
        LocalFormFactor.current == FormFactor.Phone &&
            androidx.compose.ui.platform.LocalConfiguration.current.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
    /** Narrow phone layout (portrait): bottom tabs, full-width lists and dialogs. */
    val isPhonePortrait: Boolean @Composable @ReadOnlyComposable get() =
        LocalFormFactor.current == FormFactor.Phone && !isPhoneLandscape
}

/** The player is always dark, whatever the app theme. */
@Composable
fun JtvDarkOnly(content: @Composable () -> Unit) {
    val accent = LocalAccentKey.current
    CompositionLocalProvider(LocalJtvColors provides JtvDark.withAccent(accent), content = content)
}
