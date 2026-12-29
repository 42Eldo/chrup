package pl.chrup.app.ui.icons

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import java.io.File

/**
 * Resolver obrazków smaków:
 * 1. Lokalny plik zapisany z galerii / Share Sheet
 * 2. Docelowo res/drawable/<imageKey>.png (łatwa podmiana grafik bez zmian w UI)
 * 3. Fallback: płaski kolor + neutralna ikona
 */
@Composable
fun FlavorImage(
    imageKey: String?,
    fallbackColor: Color,
    modifier: Modifier = Modifier
) {
    val localFile = imageKey?.let { File(it) }?.takeIf { it.exists() }
    if (localFile != null) {
        Image(
            painter = rememberAsyncImagePainter(localFile),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
    } else {
        Box(
            modifier = modifier.fillMaxSize().background(fallbackColor.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Fastfood,
                contentDescription = null,
                tint = Color(0xFF111111).copy(alpha = 0.55f),
                modifier = Modifier.size(36.dp)
            )
        }
    }
}
