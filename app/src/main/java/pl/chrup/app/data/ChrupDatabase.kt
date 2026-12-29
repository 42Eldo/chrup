package pl.chrup.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [FlavorEntity::class, WeightEntity::class, BrandEntity::class, EntryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ChrupDatabase : RoomDatabase() {
    abstract fun dao(): ChrupDao

    companion object {
        @Volatile private var INSTANCE: ChrupDatabase? = null

        fun get(context: Context): ChrupDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context.applicationContext, ChrupDatabase::class.java, "chrup.db")
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                seed(get(context).dao())
                            }
                        }
                    })
                    .build()
                    .also { INSTANCE = it }
            }

        private suspend fun seed(dao: ChrupDao) {
            listOf(
                FlavorEntity(name = "Papryka", colorHex = "#FF5252", imageKey = "res_papryka"),
                FlavorEntity(name = "Zielona cebulka", colorHex = "#2ECC71", imageKey = "res_cebulka"),
                FlavorEntity(name = "Solone", colorHex = "#FFD23F", imageKey = "res_solone"),
                FlavorEntity(name = "Ser-cebula", colorHex = "#FF9F1C", imageKey = "res_ser"),
                FlavorEntity(name = "Fromage", colorHex = "#38BDF8", imageKey = "res_fromage"),
                FlavorEntity(name = "Bekon", colorHex = "#F472B6", imageKey = "res_bekon"),
                FlavorEntity(name = "Chakalaka", colorHex = "#9B5DE5", imageKey = "res_chakalaka"),
                FlavorEntity(name = "Popcorn", colorHex = "#FAF3DD", imageKey = "res_popcorn")
            ).forEach { dao.insertFlavor(it) }

            listOf(100, 130, 160, 200).forEach { dao.insertWeight(WeightEntity(grams = it)) }

            listOf(
                BrandEntity(name = "Lay's", colorHex = "#FFD23F", logoKey = "logo_lays"),
                BrandEntity(name = "Crunchips", colorHex = "#FF5252", logoKey = "logo_crunchips"),
                BrandEntity(name = "Wiejskie Ziemniaczki", colorHex = "#2ECC71", logoKey = "logo_wiejskie"),
                BrandEntity(name = "Przysnacki", colorHex = "#B45309", logoKey = "logo_przysnacki"),
                BrandEntity(name = "Top Chips", colorHex = "#38BDF8", logoKey = "logo_topchips", storeBadge = "Biedronka"),
                BrandEntity(name = "Big Snack", colorHex = "#0F766E", logoKey = "logo_bigsnack", storeBadge = "Dino"),
                BrandEntity(name = "Bez marki", colorHex = "#E5E7EB", logoKey = "logo_none")
            ).forEach { dao.insertBrand(it) }
        }
    }
}
