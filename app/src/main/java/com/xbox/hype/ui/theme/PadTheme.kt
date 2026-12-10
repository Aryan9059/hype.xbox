package com.xbox.hype.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

/** The themes offered in Settings. Names are generic on purpose: the styles are original, not branded. */
enum class ThemeId(val label: String) {
    CLASSIC("Classic"),
    RETRO("Retro 8-bit"),
    COMIC("Comic Hero"),
    VICE("Vice Sunset"),
    KAWAII("Kawaii Pink");

    companion object {
        fun fromName(name: String?): ThemeId = entries.firstOrNull { it.name == name } ?: CLASSIC
    }
}

/** How controls are drawn. */
enum class Finish { Glossy, Pixel, Ink, Neon, Soft }

/** The background texture. */
enum class Backdrop { Matte, PixelSky, Halftone, Synthwave, Polka }

/**
 * Everything a theme changes. Menu colors ([card], [text], [accent]...) and control colors
 * ([key], [body], [well]...) are separate, since controls sit on the backdrop and menus on cards.
 */
data class PadTheme(
    val id: ThemeId,
    val isDark: Boolean,
    val finish: Finish,
    val backdrop: Backdrop,
    /** Black overlay drawn over the backdrop behind menus, for readable text. */
    val menuDim: Float,
    /** Solid color under the backdrop (screen transitions, Material background). */
    val base: Color,
    // Menus
    val card: Color,
    val cardBorder: Color?,
    val text: Color,
    val accent: Color,
    val onAccent: Color,
    /** Icons and accent text on cards and backdrop. */
    val highlight: Color,
    // Controls
    val key: Color,
    val keyText: Color,
    val guide: Color,
    val guideText: Color,
    val ring: Color,
    val body: Color,
    val bodyLit: Color,
    val bodyText: Color,
    val well: Color,
    val rim: Color,
    val arrow: Color,
    val arrowLit: Color,
    val outline: Color,
    val glow: Color,
    val fontFamily: FontFamily,
    val labelWeight: FontWeight,
    /** Tints the A/B/X/Y colors while keeping their hue. */
    val face: (Color) -> Color,
    /** Label color for a face button; [classic] is the Classic theme's label color for it. */
    val faceText: (base: Color, classic: Color) -> Color,
)

object Themes {
    val Classic = PadTheme(
        id = ThemeId.CLASSIC, isDark = true, finish = Finish.Glossy, backdrop = Backdrop.Matte,
        menuDim = 0f, base = Color.Black,
        card = Color(0xFF1A1C1A), cardBorder = null, text = Color(0xFFD9D9D9),
        accent = Color(0xFF107C10), onAccent = Color.White, highlight = Color(0xFF8CFF2E),
        key = Color(0xFF5A5A5A), keyText = Color(0xFFD9D9D9),
        guide = Color(0xFFE4E7E4), guideText = Color(0xFF3A3F3A), ring = Color(0xFF8CFF2E),
        body = Color(0xFF555555), bodyLit = Color(0xFF8A8A8A), bodyText = Color.White,
        well = Color(0xFF2A2A2A), rim = Color(0xFF9A9A9A),
        arrow = Color(0xFFC8C8C8), arrowLit = Color(0xFF8CFF2E),
        outline = Color.Black, glow = Color(0xFF8CFF2E),
        fontFamily = FontFamily.Default, labelWeight = FontWeight.Bold,
        face = { it },
        faceText = { _, classic -> classic },
    )

    val Retro = PadTheme(
        id = ThemeId.RETRO, isDark = false, finish = Finish.Pixel, backdrop = Backdrop.PixelSky,
        menuDim = 0f, base = Color(0xFF7DB4FF),
        card = Color(0xF2FFF6E0), cardBorder = Color(0xFF1B1F3B), text = Color(0xFF1B1F3B),
        accent = Color(0xFFD83A2B), onAccent = Color.White, highlight = Color(0xFFD83A2B),
        key = Color(0xFF8E8E9E), keyText = Color.White,
        guide = Color(0xFFFFC83D), guideText = Color(0xFF5A3A00), ring = Color(0xFFD83A2B),
        body = Color(0xFF6E6E82), bodyLit = Color(0xFFA6A6BA), bodyText = Color.White,
        well = Color(0xFF3B3F66), rim = Color(0xFF1B1F3B),
        arrow = Color(0xFFE8E8F0), arrowLit = Color(0xFFFFC83D),
        outline = Color(0xFF1B1F3B), glow = Color(0xFFFFC83D),
        fontFamily = FontFamily.Monospace, labelWeight = FontWeight.Bold,
        face = { it },
        faceText = { base, _ -> lerp(base, Color.Black, 0.65f) },
    )

    val Comic = PadTheme(
        id = ThemeId.COMIC, isDark = false, finish = Finish.Ink, backdrop = Backdrop.Halftone,
        menuDim = 0f, base = Color(0xFFFFF4D6),
        card = Color.White, cardBorder = Color(0xFF111111), text = Color(0xFF111111),
        accent = Color(0xFFD7261E), onAccent = Color.White, highlight = Color(0xFFD7261E),
        key = Color(0xFFFFFFFF), keyText = Color(0xFF111111),
        guide = Color(0xFFFFC400), guideText = Color(0xFF111111), ring = Color(0xFFD7261E),
        body = Color(0xFF2F6FDB), bodyLit = Color(0xFF6E9EF0), bodyText = Color.White,
        well = Color(0xFFFFE08A), rim = Color(0xFF111111),
        arrow = Color(0xFF111111), arrowLit = Color(0xFFD7261E),
        outline = Color(0xFF111111), glow = Color(0xFFFFC400),
        fontFamily = FontFamily.SansSerif, labelWeight = FontWeight.Black,
        face = { it },
        faceText = { _, _ -> Color(0xFF111111) },
    )

    val Vice = PadTheme(
        id = ThemeId.VICE, isDark = true, finish = Finish.Neon, backdrop = Backdrop.Synthwave,
        menuDim = 0.5f, base = Color(0xFF120320),
        card = Color(0xD91A0B2E), cardBorder = Color(0x66FF2E88), text = Color(0xFFF7E9FF),
        accent = Color(0xFFFF2E88), onAccent = Color.White, highlight = Color(0xFF2EF2E0),
        key = Color(0xFF2EF2E0), keyText = Color(0xFF2EF2E0),
        guide = Color(0xFFFF9E4F), guideText = Color(0xFFFF9E4F), ring = Color(0xFFFF2E88),
        body = Color(0xFF1C0A30), bodyLit = Color(0xFF3A1460), bodyText = Color(0xFFFF7AC0),
        well = Color(0xFF14062A), rim = Color(0xFF2EF2E0),
        arrow = Color(0xFF7A5A9A), arrowLit = Color(0xFF2EF2E0),
        outline = Color(0xFF14062A), glow = Color(0xFFFF2E88),
        fontFamily = FontFamily.SansSerif, labelWeight = FontWeight.Bold,
        face = { lerp(it, Color.White, 0.25f) },
        faceText = { base, _ -> lerp(base, Color.White, 0.25f) },
    )

    val Kawaii = PadTheme(
        id = ThemeId.KAWAII, isDark = false, finish = Finish.Soft, backdrop = Backdrop.Polka,
        menuDim = 0f, base = Color(0xFFFFD6E8),
        card = Color(0xF2FFFFFF), cardBorder = Color(0xFFFFC2DD), text = Color(0xFF7A3B5C),
        accent = Color(0xFFFF6FAE), onAccent = Color.White, highlight = Color(0xFFFF4F9A),
        key = Color(0xFFFFB3D4), keyText = Color.White,
        guide = Color(0xFFB8F2E6), guideText = Color(0xFF3E8C7C), ring = Color(0xFFFF6FAE),
        body = Color(0xFFFFB3D4), bodyLit = Color(0xFFFF8FC1), bodyText = Color.White,
        well = Color(0xFFFFE6F1), rim = Color.White,
        arrow = Color.White, arrowLit = Color(0xFFFF4F9A),
        outline = Color.White, glow = Color(0xFFFF8FC1),
        fontFamily = FontFamily.SansSerif, labelWeight = FontWeight.Bold,
        face = { lerp(it, Color.White, 0.42f) },
        faceText = { base, _ -> lerp(base, Color.Black, 0.35f) },
    )

    fun of(id: ThemeId): PadTheme = when (id) {
        ThemeId.CLASSIC -> Classic
        ThemeId.RETRO -> Retro
        ThemeId.COMIC -> Comic
        ThemeId.VICE -> Vice
        ThemeId.KAWAII -> Kawaii
    }
}

val LocalPadTheme = staticCompositionLocalOf { Themes.Classic }
