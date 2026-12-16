package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

enum class FajrWakeStatus(val code: String, val labelAr: String) {
    PRAYED("PRAYED", "صليت الفجر"),
    SNOOZED("SNOOZED", "استيقظت بعد غفوة"),
    MISSED("MISSED", "فاتتني")
}

@Entity(tableName = "fajr_logs")
data class FajrLogEntity(
    @PrimaryKey val dateIso: String, // YYYY-MM-DD
    val status: String,
    val wokeUpTimeMillis: Long,
    val fajrTimeMillis: Long,
    val cityName: String
)

@Dao
interface FajrLogDao {
    @Query("SELECT * FROM fajr_logs ORDER BY dateIso DESC")
    fun observeAllLogs(): Flow<List<FajrLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: FajrLogEntity)

    @Query("SELECT * FROM fajr_logs WHERE dateIso = :dateIso LIMIT 1")
    suspend fun getByDate(dateIso: String): FajrLogEntity?

    @Query("DELETE FROM fajr_logs WHERE dateIso = :dateIso")
    suspend fun deleteByDate(dateIso: String)
}

@Database(entities = [FajrLogEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun fajrLogDao(): FajrLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "fajr_alarm_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
