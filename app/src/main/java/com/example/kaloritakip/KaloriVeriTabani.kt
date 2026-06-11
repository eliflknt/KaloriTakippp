package com.example.kaloritakip

class KaloriVeriTabani {
}package com.example.kaloritakip

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// 1. TABLO (Entity) - SQL'deki tabloların birebir aynısı
@Entity(tableName = "kalori_tablosu")
data class Kalori(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val yiyecekAdi: String,
    val miktar: Int
)

// 2. SORGULAR (DAO) - Veri ekleme ve okuma işlemleri
@Dao
interface KaloriDao {
    @Insert
    suspend fun kaloriEkle(kalori: Kalori)

    @Query("SELECT * FROM kalori_tablosu")
    fun tumKalorileriGetir(): Flow<List<Kalori>>
}

// 3. BAĞLANTI SINIFI (Database) - Arka plandaki motor
@Database(entities = [Kalori::class], version = 1, exportSchema = false)
abstract class KaloriVeritabani : RoomDatabase() {
    abstract fun kaloriDao(): KaloriDao

    companion object {
        @Volatile
        private var INSTANCE: KaloriVeritabani? = null

        fun getDatabase(context: Context): KaloriVeritabani {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KaloriVeritabani::class.java,
                    "kalori_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}