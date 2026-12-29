package pl.chrup.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "flavors")
data class FlavorEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val colorHex: String,
    val imageKey: String? = null, // "res_papryka", ścieżka lokalna pliku, albo null (fallback)
    val isPinned: Boolean = true,
    val isArchived: Boolean = false
)

@Entity(tableName = "weights")
data class WeightEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val grams: Int,
    val isPinned: Boolean = true
)

@Entity(tableName = "brands")
data class BrandEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val colorHex: String,
    val logoKey: String? = null,   // slot pod PNG/SVG marki
    val storeBadge: String? = null, // np. "Biedronka", "Dino"
    val isPinned: Boolean = true,
    val isArchived: Boolean = false
)

@Entity(tableName = "entries")
data class EntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val flavorId: Long,
    val brandId: Long,
    val packGrams: Int,        // nominalna waga opakowania (np. 160)
    val isHalfPack: Boolean,   // suwak ½
    val effectiveGrams: Int,   // 80 dla ½ z 160, inaczej 160
    val packsCount: Float      // 0.5f lub 1.0f
)

data class FlavorWithStats(
    val id: Long,
    val name: String,
    val colorHex: String,
    val imageKey: String?,
    val isPinned: Boolean,
    val isArchived: Boolean,
    val totalPacks: Float,
    val lastTimestamp: Long?
)
