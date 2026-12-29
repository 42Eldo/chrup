package pl.chrup.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import pl.chrup.app.data.*
import pl.chrup.app.ui.screens.*
import pl.chrup.app.ui.theme.NeoBrutalTokens
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = ChrupDatabase.get(this)
        val dao = db.dao()

        val sharedImagePath: String? = if (intent?.action == Intent.ACTION_SEND && intent.type?.startsWith("image/") == true) {
            val uri = intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
            uri?.let {
                val dest = File(filesDir, "shared_${System.currentTimeMillis()}.jpg")
                contentResolver.openInputStream(it)?.use { input -> dest.outputStream().use { out -> input.copyTo(out) } }
                dest.absolutePath
            }
        } else null

        setContent {
            val scope = rememberCoroutineScope()
            var tab by remember { mutableIntStateOf(0) } // 0=Dodaj, 1=Statystyki, 2=Ustawienia
            var activeModal by remember { mutableStateOf(if (sharedImagePath != null) AddModalType.FLAVOR else null) }

            val flavors by dao.observePinnedFlavorsSorted().collectAsStateWithLifecycle(emptyList())
            val allFlavors by dao.observeAllFlavors().collectAsStateWithLifecycle(emptyList())
            val weights by dao.observePinnedWeights().collectAsStateWithLifecycle(emptyList())
            val brands by dao.observePinnedBrands().collectAsStateWithLifecycle(emptyList())
            val allBrands by dao.observeAllBrands().collectAsStateWithLifecycle(emptyList())
            val entries by dao.observeAllEntries().collectAsStateWithLifecycle(emptyList())

            var lastEntryId by remember { mutableStateOf<Long?>(null) }
            var lastEntry by remember { mutableStateOf<EntryEntity?>(null) }
            var toastText by remember { mutableStateOf<String?>(null) }

            LaunchedEffect(toastText) {
                if (toastText != null) {
                    delay(4000)
                    toastText = null
                }
            }

            Scaffold(
                containerColor = NeoBrutalTokens.bg,
                bottomBar = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(NeoBrutalTokens.bg)
                            .border(2.dp, NeoBrutalTokens.ink)
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(Icons.Rounded.Fastfood, Icons.Rounded.BarChart, Icons.Rounded.Settings).forEachIndexed { i, icon ->
                            Box(
                                modifier = Modifier
                                    .then(
                                        if (tab == i) Modifier
                                            .background(Color.White, RoundedCornerShape(20.dp))
                                            .border(2.dp, NeoBrutalTokens.ink, RoundedCornerShape(20.dp))
                                        else Modifier
                                    )
                                    .clickable { tab = i }
                                    .padding(horizontal = 18.dp, vertical = 6.dp)
                            ) {
                                Icon(icon, contentDescription = null, tint = NeoBrutalTokens.ink)
                            }
                        }
                    }
                }
            ) { pad ->
                Box(Modifier.padding(pad)) {
                    when (tab) {
                        0 -> AddFlowScreen(
                            flavors = flavors,
                            weights = weights,
                            brands = brands,
                            lastToastText = toastText,
                            onOpenAddModal = { activeModal = it },
                            onCommitEntry = { fId, grams, isHalf, bId ->
                                val e = EntryEntity(
                                    flavorId = fId,
                                    brandId = bId,
                                    packGrams = grams,
                                    isHalfPack = isHalf,
                                    effectiveGrams = if (isHalf) grams / 2 else grams,
                                    packsCount = if (isHalf) 0.5f else 1f
                                )
                                scope.launch {
                                    lastEntryId = dao.insertEntry(e)
                                    lastEntry = e
                                    val fName = allFlavors.find { it.id == fId }?.name ?: ""
                                    val bName = allBrands.find { it.id == bId }?.name ?: ""
                                    toastText = "$fName · ${if (isHalf) "½ · " else ""}$grams g · $bName"
                                }
                            },
                            onUndoLast = {
                                scope.launch {
                                    lastEntryId?.let { dao.deleteEntry(it) }
                                    toastText = null
                                }
                            },
                            onRepeatLast = {
                                scope.launch {
                                    lastEntry?.let {
                                        lastEntryId = dao.insertEntry(it.copy(id = 0, timestamp = System.currentTimeMillis()))
                                    }
                                }
                            }
                        )
                        1 -> StatsScreen(entries = entries, flavors = allFlavors, brands = allBrands, onDeleteEntry = { id -> scope.launch { dao.deleteEntry(id) } })
                        2 -> SettingsScreen(
    entries = entries,
    flavors = allFlavors,
    brands = allBrands,
    onClearEntries = { scope.launch { dao.deleteAllEntries() } }
)
                    }
                }
            }

            activeModal?.let { type ->
                AddCustomModal(
                    type = type,
                    preselectedImagePath = sharedImagePath,
                    onDismiss = { activeModal = null },
                    onConfirm = { text, colorHex, imagePath, isPinned ->
                        scope.launch {
                            when (type) {
                                AddModalType.FLAVOR -> dao.insertFlavor(
                                    FlavorEntity(name = text, colorHex = colorHex, imageKey = imagePath, isPinned = isPinned)
                                )
                                AddModalType.WEIGHT -> text.toIntOrNull()?.let { g ->
                                    dao.insertWeight(WeightEntity(grams = g, isPinned = isPinned))
                                }
                                AddModalType.BRAND -> dao.insertBrand(
                                    BrandEntity(name = text, colorHex = colorHex, logoKey = imagePath, isPinned = isPinned)
                                )
                            }
                            activeModal = null
                        }
                    }
                )
            }
        }
    }
}
