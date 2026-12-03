package io.github.f123r4.albumcopa.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Mesma identidade visual do app web: verde-gramado, papel e dourado. */
object Cores {
    val Gramado = Color(0xFF0B3D25)
    val GramadoEscuro = Color(0xFF072A19)
    val Papel = Color(0xFFF5F1E6)
    val Linha = Color(0xFFD8D2C0)
    val Tinta = Color(0xFF20211C)
    val Ouro = Color(0xFFC9A227)
    val OuroClaro = Color(0xFFF0DFA6)
    val OuroTexto = Color(0xFF3D2E00)
    val Vermelho = Color(0xFFCE3B2C)
    val Verde = Color(0xFF1E7A46)
    val Cinza = Color(0xFF6D675A)
}

private val esquema = lightColorScheme(
    primary = Cores.Gramado,
    onPrimary = Color.White,
    primaryContainer = Cores.Verde,
    onPrimaryContainer = Color.White,
    secondary = Cores.Ouro,
    onSecondary = Cores.OuroTexto,
    secondaryContainer = Cores.OuroClaro,
    onSecondaryContainer = Cores.OuroTexto,
    error = Cores.Vermelho,
    background = Cores.Papel,
    onBackground = Cores.Tinta,
    surface = Color.White,
    onSurface = Cores.Tinta,
    surfaceVariant = Cores.Papel,
    onSurfaceVariant = Cores.Cinza,
    surfaceContainer = Color.White,
    surfaceContainerLow = Color.White,
    outline = Cores.Linha,
    outlineVariant = Cores.Linha,
)

@Composable
fun TemaAlbum(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = esquema, content = content)
}
