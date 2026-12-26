package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ChatThreadEntity::class, ChatMessageEntity::class],
    version = 1,
    exportSchema = false
)
abstract class LexaDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao

    companion object {
        @Volatile
        private var INSTANCE: LexaDatabase? = null

        fun getInstance(context: Context): LexaDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LexaDatabase::class.java,
                    "lexa_ai_db"
                ).build().also { INSTANCE = it }
            }
    }
}
