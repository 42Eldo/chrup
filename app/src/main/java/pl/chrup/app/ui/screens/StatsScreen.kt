package pl.chrup.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.chrup.app.data.BrandEntity
import pl.chrup.app.data.EntryEntity
import pl.chrup.app.data.FlavorEntity
import pl.chrup.app.ui.stats.BagSlice
import pl.chrup.app.ui.stats.ChipBagChart
import pl.chrup.app.ui.theme.NeoBrutalTokens
import pl.chrup.app.ui.theme.NeoCard
import pl.chrup.app.ui.theme.toComposeColor

@Composable
fun StatsScreen(
    entries: List<EntryEntity>,
    flavors: List<FlavorEntity>,
    brands: List<BrandEntity>
) {
    var byGrams by remember { mutableStateOf(true) }
    val flavorMap = remember(flavors) { flavors.associateBy { it.id } }
    val brandMap = remember(brands) { brands.associateBy { it.id } }

    val totalGrams = entries.sumOf { it.effectiveGrams }
    val totalPacks = entries.sumOf { it.packsCount.toDouble() }.toFloat()

    val slices = entries.groupBy { it.flavorId }.mapNotNull { (fId, list) ->
        val fl = flavorMap[fId] ?: return@mapNotNull null
        val v = if (byGrams) list.sumOf { it.effectiveGrams }.toFloat() else list.sumOf { it.packsCount.toDouble() }.toFloat()
        BagSlice(fl.name, fl.colorHex.toComposeColor(), v)
    }.sortedByDescending { it.value }

    val topFlavor = slices.firstOrNull()?.label ?: "—"
    val topBrand = entries.groupBy { it.brandId }
        .maxByOrNull { (_, list) -> list.sumOf { it.effectiveGrams } }
        ?.let { brandMap[it.key]?.name } ?: "—"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NeoBrutalTokens.bg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        NeoCard(bgColor = NeoBrutalTokens.heroBg, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    String.format("%.2f kg", totalGrams / 1000f),
                    color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Black
                )
                Text(
                    String.format("%.1f paczki", totalPacks),
                    color = Color(0xFFFFD23F), fontSize = 14.sp, fontWeight = FontWeight.Bold
                )
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            NeoCard(bgColor = Color(0xFFFF5252), modifier = Modifier.weight(1f)) {
                Column(Modifier.padding(14.dp)) {
                    Text("TOP SMAK", fontSize = 11.sp, fontWeight = FontWeight.Black)
                    Text(topFlavor, fontSize = 18.sp, fontWeight = FontWeight.Black)
                }
            }
            NeoCard(bgColor = Color(0xFFFFD23F), modifier = Modifier.weight(1f)) {
                Column(Modifier.padding(14.dp)) {
                    Text("TOP MARKA", fontSize = 11.sp, fontWeight = FontWeight.Black)
                    Text(topBrand, fontSize = 18.sp, fontWeight = FontWeight.Black)
                }
            }
        }

        NeoCard(bgColor = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("ROZKŁAD SMAKÓW", fontWeight = FontWeight.Black, fontSize = 13.sp)
                    Row(
                        modifier = Modifier
                            .border(2.dp, NeoBrutalTokens.ink, RoundedCornerShape(8.dp))
                            .clickable { byGrams = !byGrams }
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(if (byGrams) "g" else "szt.", fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ChipBagChart(slices)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val total = slices.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(1f)
                        slices.take(5).forEach { s ->
                            val pct = ((s.value / total) * 100).toInt()
                            Text(
                                "${s.label} $pct%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier
                                    .background(s.color, RoundedCornerShape(8.dp))
                                    .border(1.5.dp, NeoBrutalTokens.ink, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
