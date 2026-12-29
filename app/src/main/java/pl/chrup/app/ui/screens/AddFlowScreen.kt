package pl.chrup.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.chrup.app.data.*
import pl.chrup.app.ui.icons.FlavorImage
import pl.chrup.app.ui.theme.*

@Composable
fun AddFlowScreen(
    flavors: List<FlavorWithStats>,
    weights: List<WeightEntity>,
    brands: List<BrandEntity>,
    onCommitEntry: (flavorId: Long, packGrams: Int, isHalf: Boolean, brandId: Long) -> Unit,
    onUndoLast: () -> Unit,
    onRepeatLast: () -> Unit,
    lastToastText: String?,
    onOpenAddModal: (AddModalType) -> Unit
) {
    var step by remember { mutableIntStateOf(1) }
    var selectedFlavor by remember { mutableStateOf<FlavorWithStats?>(null) }
    var selectedGrams by remember { mutableIntStateOf(130) }
    var isHalfPack by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NeoBrutalTokens.bg)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Pasek kroków 1 | 2 | 3 (zero zbędnego tekstu)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (step > 1) {
                NeoCard(
                    modifier = Modifier.size(40.dp),
                    onClick = { step-- }
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = NeoBrutalTokens.ink)
                    }
                }
                Spacer(Modifier.weight(1f))
            }
            Row(
                modifier = Modifier
                    .border(2.5.dp, NeoBrutalTokens.ink, RoundedCornerShape(10.dp))
                    .clip(RoundedCornerShape(10.dp))
            ) {
                (1..3).forEach { idx ->
                    val bg = when {
                        idx < step -> Color(0xFF2ECC71)
                        idx == step -> Color(0xFFFFD23F)
                        else -> Color.White
                    }
                    Box(
                        modifier = Modifier
                            .size(width = 38.dp, height = 30.dp)
                            .background(bg)
                            .border(1.dp, NeoBrutalTokens.ink),
                        contentAlignment = Alignment.Center
                    ) {
                        if (idx < step) Icon(Icons.Rounded.Check, null, Modifier.size(16.dp), tint = NeoBrutalTokens.ink)
                        else Text("$idx", fontWeight = FontWeight.Black, fontSize = 14.sp)
                    }
                }
            }
            if (step > 1) Spacer(Modifier.weight(1f).width(40.dp))
        }

        Spacer(Modifier.height(14.dp))

        when (step) {
            1 -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(flavors, key = { it.id }) { flavor ->
                        val color = flavor.colorHex.toComposeColor()
                        NeoCard(
                            modifier = Modifier.height(124.dp),
                            onClick = {
                                selectedFlavor = flavor
                                step = 2
                            }
                        ) {
                            Column(Modifier.fillMaxSize()) {
                                Box(Modifier.weight(1f).fillMaxWidth()) {
                                    FlavorImage(flavor.imageKey, color)
                                    val countText = if (flavor.totalPacks % 1f == 0f)
                                        flavor.totalPacks.toInt().toString()
                                    else String.format("%.1f", flavor.totalPacks)
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(26.dp)
                                            .background(Color.White, CircleShape)
                                            .border(2.dp, NeoBrutalTokens.ink, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(countText, fontSize = 11.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(color)
                                        .border(1.5.dp, NeoBrutalTokens.ink)
                                        .padding(vertical = 5.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(flavor.name.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Black, color = NeoBrutalTokens.ink)
                                }
                            }
                        }
                    }
                    item(span = { GridItemSpan(2) }) {
                        NeoDashedButton(
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            onClick = { onOpenAddModal(AddModalType.FLAVOR) }
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.ShoppingBag, null, tint = NeoBrutalTokens.ink)
                                Spacer(Modifier.width(8.dp))
                                Icon(Icons.Rounded.Add, null, tint = NeoBrutalTokens.ink)
                            }
                        }
                    }
                }
            }

            2 -> {
                selectedFlavor?.let {
                    Text(
                        text = it.name.uppercase(),
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .background(it.colorHex.toComposeColor(), RoundedCornerShape(8.dp))
                            .border(2.dp, NeoBrutalTokens.ink, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                    Spacer(Modifier.height(14.dp))
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(weights, key = { it.id }) { w ->
                        NeoCard(
                            modifier = Modifier.height(92.dp),
                            bgColor = if (w.grams == 130) Color(0xFFFFD23F) else Color.White,
                            onClick = {
                                selectedGrams = w.grams
                                step = 3
                            }
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("${w.grams} g", fontWeight = FontWeight.Black, fontSize = 24.sp)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                NeoCard(modifier = Modifier.fillMaxWidth().height(64.dp)) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("½", fontSize = 28.sp, fontWeight = FontWeight.Black)
                        Switch(checked = isHalfPack, onCheckedChange = { isHalfPack = it })
                    }
                }

                Spacer(Modifier.height(12.dp))
                NeoDashedButton(
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    onClick = { onOpenAddModal(AddModalType.WEIGHT) }
                ) {
                    Icon(Icons.Rounded.Add, null, tint = NeoBrutalTokens.ink)
                }
            }

            3 -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    selectedFlavor?.let {
                        Text(
                            text = it.name.uppercase(),
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .background(it.colorHex.toComposeColor(), RoundedCornerShape(8.dp))
                                .border(2.dp, NeoBrutalTokens.ink, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    val gLabel = if (isHalfPack) "½ · $selectedGrams g" else "$selectedGrams g"
                    Text(
                        text = gLabel,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .background(Color(0xFFFFD23F), RoundedCornerShape(8.dp))
                            .border(2.dp, NeoBrutalTokens.ink, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(brands, key = { it.id }) { brand ->
                        NeoCard(
                            modifier = Modifier.height(86.dp),
                            bgColor = brand.colorHex.toComposeColor(),
                            onClick = {
                                selectedFlavor?.let { fl ->
                                    onCommitEntry(fl.id, selectedGrams, isHalfPack, brand.id)
                                    isHalfPack = false
                                    step = 1
                                BrandMarkBadge(brand.name, brand.logoKey, Modifier.align(Alignment.TopStart))}
                            }
                        ) {
                            Box(Modifier.fillMaxSize().padding(8.dp)) {
                                Text(
                                    text = brand.name.uppercase(),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp,
                                    color = if (brand.colorHex.equals("#0F766E", true) || brand.colorHex.equals("#B45309", true)) Color.White else NeoBrutalTokens.ink,
                                    modifier = Modifier.align(Alignment.Center)
                                )
                                brand.storeBadge?.let { badge ->
                                    Text(
                                        text = badge,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (badge == "Dino") Color(0xFFDC2626) else NeoBrutalTokens.ink,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .background(Color.White, RoundedCornerShape(6.dp))
                                            .border(1.5.dp, NeoBrutalTokens.ink, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                    item {
                        NeoDashedButton(
                            modifier = Modifier.height(86.dp),
                            onClick = { onOpenAddModal(AddModalType.BRAND) }
                        ) {
                            Icon(Icons.Rounded.Add, null, tint = NeoBrutalTokens.ink)
                        }
                    }
                }
            }
        }

        if (lastToastText != null) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NeoBrutalTokens.heroBg, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(lastToastText, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(
                    "COFNIJ",
                    color = NeoBrutalTokens.ink,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier
                        .background(Color(0xFFFFD23F), RoundedCornerShape(8.dp))
                        .clickable { onUndoLast() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "+1",
                    color = NeoBrutalTokens.ink,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier
                        .background(Color(0xFF2ECC71), RoundedCornerShape(8.dp))
                        .clickable { onRepeatLast() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
