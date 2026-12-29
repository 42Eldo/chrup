package pl.chrup.app.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp

data class BagSlice(val label: String, val color: Color, val value: Float)

@Composable
fun ChipBagChart(slices: List<BagSlice>, modifier: Modifier = Modifier.size(120.dp, 145.dp)) {
    val total = slices.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(1f)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val teeth = 7
        val step = w / teeth
        val crimpH = h * 0.08f

        val bagPath = Path().apply {
            moveTo(0f, crimpH)
            for (i in 0 until teeth) {
                lineTo(i * step + step / 2f, 0f)
                lineTo((i + 1) * step, crimpH)
            }
            lineTo(w * 0.94f, h * 0.5f)
            lineTo(w, h - crimpH)
            for (i in teeth downTo 1) {
                lineTo(i * step - step / 2f, h)
                lineTo((i - 1) * step, h - crimpH)
            }
            lineTo(w * 0.06f, h * 0.5f)
            close()
        }

        clipPath(bagPath) {
            var currentBottom = h
            slices.forEach { slice ->
                val sliceH = (slice.value / total) * h
                drawRect(
                    color = slice.color,
                    topLeft = Offset(0f, currentBottom - sliceH),
                    size = Size(w, sliceH)
                )
                drawLine(
                    color = Color(0xFF111111),
                    start = Offset(0f, currentBottom - sliceH),
                    end = Offset(w, currentBottom - sliceH),
                    strokeWidth = 3f
                )
                currentBottom -= sliceH
            }
            // Dwa delikatne połyski folii
            drawLine(Color.White.copy(alpha = 0.45f), Offset(w * 0.18f, h * 0.22f), Offset(w * 0.30f, h * 0.12f), 6f)
            drawLine(Color.White.copy(alpha = 0.35f), Offset(w * 0.18f, h * 0.30f), Offset(w * 0.26f, h * 0.23f), 4f)
        }
        drawPath(bagPath, Color(0xFF111111), style = Stroke(width = 7f))
    }
}
