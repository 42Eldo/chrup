package pl.chrup.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class ChrupTokens(
    val bg: Color,
    val surface: Color,
    val heroBg: Color,
    val ink: Color,
    val borderWidth: Dp,
    val shadowOffset: Dp,
    val radius: Dp
)

val NeoBrutalTokens = ChrupTokens(
    bg = Color(0xFFFFFDF5),
    surface = Color(0xFFFFFFFF),
    heroBg = Color(0xFF1A1A1A),
    ink = Color(0xFF111111),
    borderWidth = 2.5.dp,
    shadowOffset = 4.dp,
    radius = 14.dp
)

fun String.toComposeColor(): Color =
    runCatching { Color(android.graphics.Color.parseColor(this)) }.getOrDefault(Color(0xFFE5E7EB))
