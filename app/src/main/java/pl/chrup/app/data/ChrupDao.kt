package pl.chrup.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ChrupDao {
    // Smaki sortowane malejąco po liczbie zjedzonych paczek
    @Query("""
        SELECT f.id, f.name, f.colorHex, f.imageKey, f.isPinned, f.isArchived,
               COALESCE(SUM(e.packsCount), 0) AS totalPacks,
               MAX(e.timestamp) AS lastTimestamp
        FROM flavors f
        LEFT JOIN entries e ON e.flavorId = f.id
        WHERE f.isPinned = 1 AND f.isArchived = 0
        GROUP BY f.id
        ORDER BY totalPacks DESC, lastTimestamp DESC, f.name ASC
    """)
    fun observePinnedFlavorsSorted(): Flow<List<FlavorWithStats>>

    @Query("SELECT * FROM weights WHERE isPinned = 1 ORDER BY grams ASC")
    fun observePinnedWeights(): Flow<List<WeightEntity>>

    @Query("SELECT * FROM brands WHERE isPinned = 1 AND isArchived = 0 ORDER BY id ASC")
    fun observePinnedBrands(): Flow<List<BrandEntity>>

    @Query("SELECT * FROM flavors")
    fun observeAllFlavors(): Flow<List<FlavorEntity>>

    @Query("SELECT * FROM brands")
    fun observeAllBrands(): Flow<List<BrandEntity>>

    @Query("SELECT * FROM entries ORDER BY timestamp DESC")
    fun observeAllEntries(): Flow<List<EntryEntity>>

    @Insert suspend fun insertFlavor(flavor: FlavorEntity): Long
    @Insert suspend fun insertWeight(weight: WeightEntity): Long
    @Insert suspend fun insertBrand(brand: BrandEntity): Long
    @Insert suspend fun insertEntry(entry: EntryEntity): Long

    @Query("DELETE FROM entries WHERE id = :id")
    suspend fun deleteEntry(id: Long)
    @Query("DELETE FROM entries")
suspend fun deleteAllEntries()
}
