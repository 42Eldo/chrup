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
import androidx.compose.ui.window.Dialog
import pl.chrup.app.data.BrandEntity
import pl.chrup.app.data.EntryEntity
import pl.chrup.app.data.FlavorEntity
import pl.chrup.app.ui.stats.BagSlice
import pl.chrup.app.ui.stats.ChipBagChart
import pl.chrup.app.ui.theme.NeoBrutalTokens
import pl.chrup.app.ui.theme.NeoCard
import pl.chrup.app.ui.theme.toComposeColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private sealed interface StatsDetail {
    data class Flavor(val flavorId: Long, val title: String) : StatsDetail
    data class Brand(val brandId: Long, val title: String) : StatsDetail
    data object All : StatsDetail
}

@Composable
fun StatsScreen(
    entries: List<EntryEntity>,
    flavors: List<FlavorEntity>,
    brands: List<BrandEntity>,
    onDeleteEntry: (Long) -> Unit
) {
    var byGrams by remember { mutableStateOf(true) }
    var detail by remember { mutableStateOf<StatsDetail?>(null) }

    val flavorMap = remember(flavors) { flavors.associateBy { it.id } }
    val brandMap = remember(brands) { brands.associateBy { it.id } }

    val totalGrams = entries.sumOf { it.effectiveGrams }
    val totalPacks = entries.sumOf { it.packsCount.toDouble() }.toFloat()

    val flavorTotals = entries.groupBy { it.flavorId }.mapNotNull { (fId, list) ->
        val fl = flavorMap[fId] ?: return@mapNotNull null
        val v = if (byGrams) list.sumOf { it.effectiveGrams }.toFloat() else list.sumOf { it.packsCount.toDouble() }.toFloat()
        Triple(fl, v, BagSlice(fl.name, fl.colorHex.toComposeColor(), v))
    }.sortedByDescending { it.second }

    val slices = flavorTotals.map { it.third }
    val topFlavorEntry = flavorTotals.firstOrNull()
    val topBrandEntry = entries.groupBy { it.brandId }
        .maxByOrNull { (_, list) -> list.sumOf { it.effectiveGrams } }
        ?.let { (bId, _) -> brandMap[bId] }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NeoBrutalTokens.bg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        NeoCard(
            bgColor = NeoBrutalTokens.heroBg,
            modifier = Modifier.fillMaxWidth(),
            onClick = { detail = StatsDetail.All }
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    String.format("%.2f kg", totalGrams / 1000f),
                    color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Black
                )
                Text(
                    String.format("%.1f paczki · ↗", totalPacks),
                    color = Color(0xFFFFD23F), fontSize = 14.sp, fontWeight = FontWeight.Bold
                )
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            NeoCard(
                bgColor = Color(0xFFFF5252),
                modifier = Modifier.weight(1f),
                onClick = {
                    topFlavorEntry?.let { detail = StatsDetail.Flavor(it.first.id, it.first.name) }
                }
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("TOP SMAK ↗", fontSize = 11.sp, fontWeight = FontWeight.Black)
                    Text(topFlavorEntry?.first?.name ?: "—", fontSize = 18.sp, fontWeight = FontWeight.Black)
                }
            }
            NeoCard(
                bgColor = Color(0xFFFFD23F),
                modifier = Modifier.weight(1f),
                onClick = {
                    topBrandEntry?.let { detail = StatsDetail.Brand(it.id, it.name) }
                }
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("TOP MARKA ↗", fontSize = 11.sp, fontWeight = FontWeight.Black)
                    Text(topBrandEntry?.name ?: "—", fontSize = 18.sp, fontWeight = FontWeight.Black)
                }
            }
        }

        NeoCard(
            bgColor = Color.White,
            modifier = Modifier.fillMaxWidth(),
            onClick = { detail = StatsDetail.All }
        ) {
            Column(Modifier.padding(14.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ROZKŁAD SMAKÓW ↗", fontWeight = FontWeight.Black, fontSize = 13.sp)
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
                        flavorTotals.take(5).forEach { (fl, valAmount, slice) ->
                            val pct = ((valAmount / total) * 100).toInt()
                            Text(
                                "${fl.name} $pct%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier
                                    .background(slice.color, RoundedCornerShape(8.dp))
                                    .border(1.5.dp, NeoBrutalTokens.ink, RoundedCornerShape(8.dp))
                                    .clickable { detail = StatsDetail.Flavor(fl.id, fl.name) }
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    detail?.let { current ->
        val filtered = when (current) {
            is StatsDetail.Flavor -> entries.filter { it.flavorId == current.flavorId }
            is StatsDetail.Brand -> entries.filter { it.brandId == current.brandId }
            StatsDetail.All -> entries
        }
        val title = when (current) {
            is StatsDetail.Flavor -> current.title.uppercase()
            is StatsDetail.Brand -> current.title.uppercase()
            StatsDetail.All -> "HISTORIA"
        }
        val fmt = remember { SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()) }

        Dialog(onDismissRequest = { detail = null }) {
            NeoCard(bgColor = Color.White, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(title, fontWeight = FontWeight.Black, fontSize = 16.sp)
                        Text("X", fontWeight = FontWeight.Black, modifier = Modifier.clickable { detail = null })
                    }

                    if (filtered.isEmpty()) {
                        Text("Brak wpisów", fontSize = 13.sp)
                    } else {
                        filtered.take(30).forEach { e ->
                            val flName = flavorMap[e.flavorId]?.name ?: "?"
                            val brName = brandMap[e.brandId]?.name ?: "?"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.5.dp, NeoBrutalTokens.ink, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "$flName · ${if (e.isHalfPack) "½·" else ""}${e.effectiveGrams}g",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Text("$brName · ${fmt.format(Date(e.timestamp))}", fontSize = 11.sp)
                                }
                                Text(
                                    "USUŃ",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFFDC2626),
                                    modifier = Modifier.clickable { onDeleteEntry(e.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
