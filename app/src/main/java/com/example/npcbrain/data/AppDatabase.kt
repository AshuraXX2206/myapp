package com.example.npcbrain.data

import android.content.Context
import androidx.room.*

@Dao
interface NPCDao {
    @Insert
    suspend fun insertLog(log: NPCLog)

    @Query("SELECT * FROM npc_logs ORDER BY timestamp DESC LIMIT 100")
    suspend fun getRecentLogs(): List<NPCLog>

    @Query("DELETE FROM npc_logs")
    suspend fun clearLogs()
}

@Database(entities = [NPCLog::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun npcDao(): NPCDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "npc_brain_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
