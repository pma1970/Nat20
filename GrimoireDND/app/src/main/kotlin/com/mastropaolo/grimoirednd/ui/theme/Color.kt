package com.mastropaolo.grimoirednd.ui.theme

import androidx.compose.ui.graphics.Color
import com.mastropaolo.grimoirednd.model.CharacterAccent

// Dark Grimoire Palette
val ObsidianBg = Color(0xFF101218)
val ObsidianSurface = Color(0xFF171A23)
val ObsidianSurfaceHigh = Color(0xFF202533)
val ObsidianSurfaceHighest = Color(0xFF2A3042)
val ObsidianOutline = Color(0xFF394158)
val ParchmentText = Color(0xFFEEE8DC)
val MutedTextDark = Color(0xFFA9B1C3)

// Light Parchment Palette
val ParchmentBg = Color(0xFFF6F1E7)
val ParchmentSurface = Color(0xFFFFFBF4)
val ParchmentSurfaceHigh = Color(0xFFEDE4D4)
val ParchmentSurfaceHighest = Color(0xFFE3D7C3)
val ParchmentOutline = Color(0xFFC5B79F)
val InkText = Color(0xFF1E1B16)
val MutedTextLight = Color(0xFF5D5447)

// Semantic Colors
val HpGreenDark = Color(0xFF4ADE80)
val HpAmberDark = Color(0xFFFBBF24)
val HpRedDark = Color(0xFFF87171)
val TempHpCyan = Color(0xFF38BDF8)
val PactViolet = Color(0xFFC084FC)
val GoldHighlight = Color(0xFFF5C542)

data class AccentPalette(
    val darkPrimary: Color,
    val darkOnPrimary: Color,
    val darkContainer: Color,
    val darkOnContainer: Color,
    val lightPrimary: Color,
    val lightOnPrimary: Color,
    val lightContainer: Color,
    val lightOnContainer: Color
)

fun CharacterAccent.palette(): AccentPalette = when (this) {
    CharacterAccent.CRIMSON_FIEND -> AccentPalette(
        darkPrimary = Color(0xFFFF6B6B),
        darkOnPrimary = Color(0xFF2B0608),
        darkContainer = Color(0xFF52181E),
        darkOnContainer = Color(0xFFFFDAD9),
        lightPrimary = Color(0xFFA62632),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightContainer = Color(0xFFFFDAD9),
        lightOnContainer = Color(0xFF410008)
    )
    CharacterAccent.CLOCKWORK_BRONZE -> AccentPalette(
        darkPrimary = Color(0xFFE5A952),
        darkOnPrimary = Color(0xFF261702),
        darkContainer = Color(0xFF4A3112),
        darkOnContainer = Color(0xFFFFE1B3),
        lightPrimary = Color(0xFF8C5A16),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightContainer = Color(0xFFFFE1B3),
        lightOnContainer = Color(0xFF2D1900)
    )
    CharacterAccent.ARCANE_VIOLET -> AccentPalette(
        darkPrimary = Color(0xFFB69DF8),
        darkOnPrimary = Color(0xFF1F0E47),
        darkContainer = Color(0xFF3A256E),
        darkOnContainer = Color(0xFFE9DDFF),
        lightPrimary = Color(0xFF5D3FD3),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightContainer = Color(0xFFE9DDFF),
        lightOnContainer = Color(0xFF1D0060)
    )
    CharacterAccent.EMERALD_WILD -> AccentPalette(
        darkPrimary = Color(0xFF5EDB9C),
        darkOnPrimary = Color(0xFF042917),
        darkContainer = Color(0xFF15472E),
        darkOnContainer = Color(0xFFC8F7DD),
        lightPrimary = Color(0xFF1B6B46),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightContainer = Color(0xFFC8F7DD),
        lightOnContainer = Color(0xFF002112)
    )
    CharacterAccent.SAPPHIRE_STEEL -> AccentPalette(
        darkPrimary = Color(0xFF7BB8FF),
        darkOnPrimary = Color(0xFF071E3D),
        darkContainer = Color(0xFF193C66),
        darkOnContainer = Color(0xFFD5E6FF),
        lightPrimary = Color(0xFF1D5A9E),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightContainer = Color(0xFFD5E6FF),
        lightOnContainer = Color(0xFF001C3B)
    )
    CharacterAccent.GOLD_RADIANT -> AccentPalette(
        darkPrimary = Color(0xFFF3CA52),
        darkOnPrimary = Color(0xFF2A1F00),
        darkContainer = Color(0xFF4F3E0A),
        darkOnContainer = Color(0xFFFFECC0),
        lightPrimary = Color(0xFF7D5D00),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightContainer = Color(0xFFFFECC0),
        lightOnContainer = Color(0xFF271B00)
    )
}
