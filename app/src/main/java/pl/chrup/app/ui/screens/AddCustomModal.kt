package pl.chrup.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import pl.chrup.app.ui.theme.NeoBrutalTokens
import pl.chrup.app.ui.theme.NeoCard
import pl.chrup.app.ui.theme.toComposeColor
import java.io.File

enum class AddModalType { FLAVOR, WEIGHT, BRAND }

@Composable
fun AddCustomModal(
    type: AddModalType,
    preselectedImagePath: String? = null,
    onDismiss: () -> Unit,
    onConfirm: (text: String, colorHex: String, imagePath: String?, isPinned: Boolean) -> Unit
) {
    val context = LocalContext.current
    var text by remember { mutableStateOf("") }
    val palette = listOf("#FF5252", "#2ECC71", "#FFD23F", "#FF9F1C", "#38BDF8", "#F472B6", "#9B5DE5", "#E5E7EB")
    var selectedColor by remember { mutableStateOf(palette.first()) }
    var imagePath by remember { mutableStateOf(preselectedImagePath) }
    var isPinned by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val dest = File(context.filesDir, "custom_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
            imagePath = dest.absolutePath
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        NeoCard(bgColor = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp).clickable { onDismiss() }
                    )
                }

                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    keyboardOptions = if (type == AddModalType.WEIGHT)
                        KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default,
                    modifier = Modifier.fillMaxWidth()
                )

                if (type != AddModalType.WEIGHT) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        palette.forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(hex.toComposeColor(), CircleShape)
                                    .border(
                                        width = if (hex == selectedColor) 3.dp else 1.5.dp,
                                        color = NeoBrutalTokens.ink,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedColor = hex }
                            )
                        }
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { galleryLauncher.launch("image/*") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Galeria")
                        }
                        OutlinedButton(
                            onClick = {
                                val q = Uri.encode(text.ifBlank { "chipsy" })
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?tbm=isch&q=$q"))
                                context.startActivity(intent)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Search, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Grafika")
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isPinned, onCheckedChange = { isPinned = it })
                    Text("Na stałe", fontWeight = FontWeight.Bold)
                }

                NeoCard(
                    bgColor = Color(0xFFFFD23F),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    onClick = {
                        if (text.isNotBlank()) onConfirm(text.trim(), selectedColor, imagePath, isPinned)
                    }
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("OK", fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}
