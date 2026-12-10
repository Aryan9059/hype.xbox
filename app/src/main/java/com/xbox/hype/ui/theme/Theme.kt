package com.xbox.hype.ui.theme

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

/** The original scheme, kept exactly for the Classic theme. */
private val ClassicScheme = darkColorScheme(
    primary = Color(0xFF107C10),
    onPrimary = Color.White,
    secondary = Color(0xFF8CFF2E),
    onSecondary = Color.Black,
    tertiary = Color(0xFF8CFF2E),
    background = Color.Black,
    onBackground = Color(0xFFD9D9D9),
    surface = Color(0xFF101410),
    onSurface = Color(0xFFD9D9D9),
)

private fun schemeFor(t: PadTheme) = when {
    t.id == ThemeId.CLASSIC -> ClassicScheme
    t.isDark -> darkColorScheme(
        primary = t.accent, onPrimary = t.onAccent,
        secondary = t.highlight, tertiary = t.highlight,
        background = t.base, onBackground = t.text,
        surface = t.card, onSurface = t.text,
    )
    else -> lightColorScheme(
        primary = t.accent, onPrimary = t.onAccent,
        secondary = t.highlight, tertiary = t.highlight,
        background = t.base, onBackground = t.text,
        surface = t.card, onSurface = t.text,
    )
}

/** Material theme plus the app's [PadTheme], which every screen and control reads from [LocalPadTheme]. */
@Composable
fun HypexboxTheme(
    theme: PadTheme = Themes.Classic,
    content: @Composable () -> Unit,
) {
    MaterialTheme(colorScheme = schemeFor(theme), typography = Typography) {
        CompositionLocalProvider(
            LocalPadTheme provides theme,
            LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = theme.fontFamily),
            content = content,
        )
    }
}
