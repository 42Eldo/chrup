package pl.chrup.app.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import pl.chrup.app.ui.theme.NeoBrutalTokens
import java.io.File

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
        return
    }

    val accent = when (imageKey) {
        "res_papryka" -> Color(0xFFDC2626)
        "res_cebulka" -> Color(0xFF16A34A)
        "res_solone" -> Color(0xFFFACC15)
        "res_ser" -> Color(0xFFF59E0B)
        "res_fromage" -> Color(0xFF0284C7)
        "res_bekon" -> Color(0xFFBE185D)
        "res_chakalaka" -> Color(0xFF7C3AED)
        "res_popcorn" -> Color(0xFFFEF08A)
        else -> fallbackColor
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(color = accent.copy(alpha = 0.28f))

        val w = size.width
        val h = size.height

        // Tło z powtarzalnych „chipsów” / ziaren
        val chipPositions = listOf(
            Offset(w * 0.22f, h * 0.32f),
            Offset(w * 0.72f, h * 0.28f),
            Offset(w * 0.48f, h * 0.68f)
        )
        chipPositions.forEachIndexed { idx, center ->
            val r = minOf(w, h) * if (idx == 2) 0.24f else 0.19f
            drawCircle(
                color = if (imageKey == "res_solone") Color(0xFFFFFBEB) else accent.copy(alpha = 0.85f),
                radius = r,
                center = center
            )
            drawCircle(
                color = Color(0xFF111111),
                radius = r,
                center = center,
                style = Stroke(width = 3f)
            )
        }

        // Dla "Solone" wyraźne kryształki soli zamiast płaskiego tła
        if (imageKey == "res_solone") {
            val crystals = listOf(
                Offset(w * 0.18f, h * 0.72f),
                Offset(w * 0.82f, h * 0.64f),
                Offset(w * 0.56f, h * 0.22f)
            )
            crystals.forEach { c ->
                val p = Path().apply {
                    moveTo(c.x, c.y - 12f)
                    lineTo(c.x + 12f, c.y)
                    lineTo(c.x, c.y + 12f)
                    lineTo(c.x - 12f, c.y)
                    close()
                }
                drawPath(p, color = Color.White)
                drawPath(p, color = Color(0xFF111111), style = Stroke(width = 2.5f))
            }
        }
    }
}

@Composable
fun BrandMarkBadge(
    brandName: String,
    logoKey: String?,
    modifier: Modifier = Modifier
) {
    val localFile = logoKey?.let { File(it) }?.takeIf { it.exists() }
    if (localFile != null) {
        Image(
            painter = rememberAsyncImagePainter(localFile),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(28.dp)
                .border(1.5.dp, NeoBrutalTokens.ink, RoundedCornerShape(6.dp))
        )
        return
    }

    val monogram = when (logoKey) {
        "logo_lays" -> "L'"
        "logo_crunchips" -> "CR"
        "logo_wiejskie" -> "WZ"
        "logo_przysnacki" -> "PR"
        "logo_topchips" -> "TC"
        "logo_bigsnack" -> "BS"
        "logo_none" -> "—"
        else -> brandName.take(2).uppercase()
    }

    Box(
        modifier = modifier
            .background(Color.White, RoundedCornerShape(6.dp))
            .border(1.5.dp, NeoBrutalTokens.ink, RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = monogram,
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            color = NeoBrutalTokens.ink
        )
    }
}
