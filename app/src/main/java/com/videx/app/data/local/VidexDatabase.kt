package com.videx.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [VideoProjectEntity::class, SceneClipEntity::class],
    version = 1,
    exportSchema = false
)
abstract class VidexDatabase : RoomDatabase() {
    abstract fun videxDao(): VidexDao

    companion object {
        const val DB_NAME = "videx_projects.db"

        @Volatile
        private var INSTANCE: VidexDatabase? = null

        fun getInstance(context: Context): VidexDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VidexDatabase::class.java,
                    DB_NAME
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
