package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.IncomingMessageEntity
import com.example.data.model.ProactiveQuestionEntity
import com.example.data.model.SecurityEventEntity
import com.example.data.model.TwinChatEntity
import com.example.data.model.UserMemoryEntity

@Database(
    entities = [
        UserMemoryEntity::class,
        IncomingMessageEntity::class,
        ProactiveQuestionEntity::class,
        SecurityEventEntity::class,
        TwinChatEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun memoryDao(): MemoryDao
    abstract fun messageDao(): MessageDao
    abstract fun proactiveQuestionDao(): ProactiveQuestionDao
    abstract fun securityDao(): SecurityDao
    abstract fun twinChatDao(): TwinChatDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "virtual_ananta_db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
