package com.example.smartrecetario.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable

// LIGHT THEME

private val LightColors = lightColorScheme(

    primary = AmarilloPrincipal,
    onPrimary = NegroFondo,

    secondary = NaranjaAccion,
    onSecondary = Blanco,

    tertiary = VerdeGris,

    background = GrisClaro,
    onBackground = NegroFondo,

    surface = Blanco,
    onSurface = NegroFondo,

    outline = VerdeGris
)

// DARK THEME (opcional)

private val DarkColors = darkColorScheme(

    primary = AmarilloPrincipal,
    onPrimary = NegroFondo,

    secondary = NaranjaAccion,
    onSecondary = Blanco,

    tertiary = VerdeGris,

    background = NegroFondo,
    onBackground = Blanco,

    surface = FondoCard,
    onSurface = Blanco,

    outline = VerdeGris
)

// THEME PRINCIPAL

@Composable
fun SmartRecetarioTheme(
    darkTheme: Boolean = false, // dejamos claro fijo
    content: @Composable () -> Unit
) {

    val colorScheme = if (darkTheme && isSystemInDarkTheme()) {
        DarkColors
    } else {
        LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}