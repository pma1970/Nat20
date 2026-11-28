package com.mastropaolo.grimoirednd.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mastropaolo.grimoirednd.model.CharacterAccent

@Composable
fun GrimoireDnDTheme(
    darkTheme: Boolean = true,
    accent: CharacterAccent = CharacterAccent.CRIMSON_FIEND,
    content: @Composable () -> Unit
) {
    val p = accent.palette()
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = p.darkPrimary,
            onPrimary = p.darkOnPrimary,
            primaryContainer = p.darkContainer,
            onPrimaryContainer = p.darkOnContainer,
            secondary = Color(0xFF9FB4D6),
            onSecondary = Color(0xFF10223A),
            secondaryContainer = Color(0xFF24344D),
            onSecondaryContainer = Color(0xFFD6E4FA),
            tertiary = PactViolet,
            onTertiary = Color(0xFF2A0C45),
            tertiaryContainer = Color(0xFF432166),
            onTertiaryContainer = Color(0xFFF0DBFF),
            background = ObsidianBg,
            onBackground = ParchmentText,
            surface = ObsidianSurface,
            onSurface = ParchmentText,
            surfaceVariant = ObsidianSurfaceHigh,
            onSurfaceVariant = MutedTextDark,
            surfaceContainerLowest = ObsidianBg,
            surfaceContainerLow = ObsidianSurface,
            surfaceContainer = ObsidianSurfaceHigh,
            surfaceContainerHigh = ObsidianSurfaceHighest,
            surfaceContainerHighest = Color(0xFF32394E),
            outline = ObsidianOutline,
            outlineVariant = Color(0xFF2B3143),
            error = HpRedDark
        )
    } else {
        lightColorScheme(
            primary = p.lightPrimary,
            onPrimary = p.lightOnPrimary,
            primaryContainer = p.lightContainer,
            onPrimaryContainer = p.lightOnContainer,
            secondary = Color(0xFF455D7A),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFD9E6F5),
            onSecondaryContainer = Color(0xFF112338),
            tertiary = Color(0xFF6E3BA8),
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFEFDFFF),
            onTertiaryContainer = Color(0xFF280054),
            background = ParchmentBg,
            onBackground = InkText,
            surface = ParchmentSurface,
            onSurface = InkText,
            surfaceVariant = ParchmentSurfaceHigh,
            onSurfaceVariant = MutedTextLight,
            surfaceContainerLowest = ParchmentSurface,
            surfaceContainerLow = ParchmentBg,
            surfaceContainer = ParchmentSurfaceHigh,
            surfaceContainerHigh = ParchmentSurfaceHighest,
            surfaceContainerHighest = Color(0xFFD9CBB2),
            outline = ParchmentOutline,
            outlineVariant = Color(0xFFD7CBB6),
            error = Color(0xFFB3261E)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
