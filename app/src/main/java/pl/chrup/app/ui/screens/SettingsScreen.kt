package pl.chrup.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.chrup.app.data.BrandEntity
import pl.chrup.app.data.EntryEntity
import pl.chrup.app.data.FlavorEntity
import pl.chrup.app.ui.theme.NeoBrutalTokens
import pl.chrup.app.ui.theme.NeoCard
import java.io.File

@Composable
fun SettingsScreen(
    entries: List<EntryEntity>,
    flavors: List<FlavorEntity>,
    brands: List<BrandEntity>,
    onClearEntries: () -> Unit
) {
    val context = LocalContext.current
    var status by remember { mutableStateOf<String?>(null) }
    var confirmClear by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NeoBrutalTokens.bg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        NeoCard(bgColor = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("BAZA LOKALNA", fontWeight = FontWeight.Black, fontSize = 14.sp)
                Text("Wpisy: ${entries.size} · Smaki: ${flavors.size} · Marki: ${brands.size}", fontSize = 13.sp)
                status?.let { Text(it, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF15803D)) }
            }
        }

        NeoCard(
            bgColor = Color(0xFFFFD23F),
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val fMap = flavors.associateBy { it.id }
                val bMap = brands.associateBy { it.id }
                val csv = buildString {
                    appendLine("id,timestamp,flavor,brand,pack_grams,is_half,effective_grams,packs_count")
                    entries.forEach { e ->
                        appendLine(
                            "${e.id},${e.timestamp},\"${fMap[e.flavorId]?.name ?: ""}\",\"${bMap[e.brandId]?.name ?: ""}\"," +
                                "${e.packGrams},${e.isHalfPack},${e.effectiveGrams},${e.packsCount}"
                        )
                    }
                }
                val file = File(context.filesDir, "chrup_export.csv")
                file.writeText(csv)
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("CHRUP CSV", csv))
                status = "CSV zapisany (${file.name}) i skopiowany"
            }
        ) {
            Box(Modifier.padding(16.dp)) {
                Text("EKSPORT CSV", fontWeight = FontWeight.Black, fontSize = 14.sp)
            }
        }

        NeoCard(
            bgColor = if (confirmClear) Color(0xFFFF5252) else Color.White,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (!confirmClear) {
                    confirmClear = true
                } else {
                    onClearEntries()
                    confirmClear = false
                    status = "Historia wyczyszczona"
                }
            }
        ) {
            Box(Modifier.padding(16.dp)) {
                Text(
                    if (confirmClear) "POTWIERDŹ CZYSZCZENIE" else "WYCZYŚĆ WPISY",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = if (confirmClear) Color.White else NeoBrutalTokens.ink
                )
            }
        }
    }
}
