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

@Entity(tableName = "drill_history")
data class DrillHistoryEntity(
    @PrimaryKey val drillId: String,
    val topic: String,
    val questionType: String,
    val difficulty: String,
    val selectedOptionLabel: String,
    val isCorrect: Boolean,
    val timeSpentSeconds: Int,
    val userSummary: String,
    val aiSummaryFeedback: String,
    val isBookmarked: Boolean,
    val drillJson: String,
    val timestamp: Long
)

@Entity(tableName = "saved_vocab")
data class SavedVocabEntity(
    @PrimaryKey val term: String,
    val meaning: String,
    val note: String,
    val sourceTopic: String,
    val savedAt: Long
)

@Dao
interface SnippetReadDao {
    @Query("SELECT * FROM drill_history ORDER BY timestamp DESC")
    fun observeAllHistory(): Flow<List<DrillHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHistory(entity: DrillHistoryEntity)

    @Query("UPDATE drill_history SET isBookmarked = :bookmarked WHERE drillId = :drillId")
    suspend fun updateBookmark(drillId: String, bookmarked: Boolean)

    @Query("UPDATE drill_history SET aiSummaryFeedback = :feedback WHERE drillId = :drillId")
    suspend fun updateSummaryFeedback(drillId: String, feedback: String)

    @Query("DELETE FROM drill_history WHERE drillId = :drillId")
    suspend fun deleteHistory(drillId: String)

    @Query("SELECT * FROM saved_vocab ORDER BY savedAt DESC")
    fun observeAllVocab(): Flow<List<SavedVocabEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVocab(entity: SavedVocabEntity)

    @Query("DELETE FROM saved_vocab WHERE term = :term")
    suspend fun deleteVocab(term: String)
}

@Database(
    entities = [DrillHistoryEntity::class, SavedVocabEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SnippetReadDatabase : RoomDatabase() {
    abstract fun dao(): SnippetReadDao

    companion object {
        @Volatile
        private var INSTANCE: SnippetReadDatabase? = null

        fun getInstance(context: Context): SnippetReadDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SnippetReadDatabase::class.java,
                    "snippet_read.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
