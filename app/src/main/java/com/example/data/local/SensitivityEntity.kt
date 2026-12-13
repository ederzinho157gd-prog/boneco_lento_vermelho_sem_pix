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
import androidx.room.Update
import com.example.data.model.FreeFireVersion
import com.example.data.model.SensitivityProfile
import com.example.data.model.SensitivityStyle
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "sensitivity_history")
data class SensitivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val deviceModel: String,
    val freeFireVersion: String,
    val style: String,
    val geral: Int,
    val pontoVermelho: Int,
    val mira2x: Int,
    val mira4x: Int,
    val miraAwm: Int,
    val olhadinha: Int,
    val recommendedDpi: Int,
    val minDpiSuggestion: Int,
    val maxDpiSuggestion: Int,
    val createdAt: Long
) {
    fun toDomain(): SensitivityProfile = SensitivityProfile(
        id = id,
        deviceModel = deviceModel,
        freeFireVersion = FreeFireVersion.fromStored(freeFireVersion),
        style = SensitivityStyle.fromStored(style),
        geral = geral,
        pontoVermelho = pontoVermelho,
        mira2x = mira2x,
        mira4x = mira4x,
        miraAwm = miraAwm,
        olhadinha = olhadinha,
        recommendedDpi = recommendedDpi,
        minDpiSuggestion = minDpiSuggestion,
        maxDpiSuggestion = maxDpiSuggestion,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(profile: SensitivityProfile): SensitivityEntity = SensitivityEntity(
            id = profile.id,
            deviceModel = profile.deviceModel,
            freeFireVersion = profile.freeFireVersion.name,
            style = profile.style.name,
            geral = profile.geral,
            pontoVermelho = profile.pontoVermelho,
            mira2x = profile.mira2x,
            mira4x = profile.mira4x,
            miraAwm = profile.miraAwm,
            olhadinha = profile.olhadinha,
            recommendedDpi = profile.recommendedDpi,
            minDpiSuggestion = profile.minDpiSuggestion,
            maxDpiSuggestion = profile.maxDpiSuggestion,
            createdAt = profile.createdAt
        )
    }
}

@Dao
interface SensitivityDao {
    @Query("SELECT * FROM sensitivity_history ORDER BY createdAt DESC, id DESC")
    fun observeAll(): Flow<List<SensitivityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SensitivityEntity): Long

    @Update
    suspend fun update(entity: SensitivityEntity)

    @Query("DELETE FROM sensitivity_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM sensitivity_history")
    suspend fun clearAll()
}

@Database(entities = [SensitivityEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sensitivityDao(): SensitivityDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sensi_generator_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
