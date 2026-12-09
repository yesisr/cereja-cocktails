package com.ipca.cocktail_dictionary.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

// Um só tema, sempre escuro. Sem cores dinâmicas do sistema:
// a identidade da app vem da paleta e da cor de cada bebida.
private val ColorScheme = darkColorScheme(
    primary = Cherry,
    onPrimary = Charcoal,
    secondary = Ash,
    onSecondary = Charcoal,
    background = Charcoal,
    onBackground = Cream,
    surface = Charcoal,
    onSurface = Cream,
    surfaceVariant = CharcoalLight,
    onSurfaceVariant = Ash,
    surfaceContainer = CharcoalLight,
    secondaryContainer = Cherry,
    onSecondaryContainer = Charcoal,
    outline = Ash.copy(alpha = 0.35f),
)

@Composable
fun Cocktail_dictionaryTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ColorScheme,
        typography = Typography,
        content = content
    )
}
