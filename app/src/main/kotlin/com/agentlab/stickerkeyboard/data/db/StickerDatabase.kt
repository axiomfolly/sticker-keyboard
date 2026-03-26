package com.agentlab.stickerkeyboard.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.agentlab.stickerkeyboard.data.model.Sticker
import com.agentlab.stickerkeyboard.data.model.StickerPack

@Database(
    entities = [StickerPack::class, Sticker::class],
    version = 1,
    exportSchema = false
)
abstract class StickerDatabase : RoomDatabase() {
    abstract fun stickerPackDao(): StickerPackDao
    abstract fun stickerDao(): StickerDao

    companion object {
        @Volatile
        private var INSTANCE: StickerDatabase? = null

        fun getInstance(context: Context): StickerDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    StickerDatabase::class.java,
                    "sticker_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
