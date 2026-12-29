package com.airenissay.gesture.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        GestureProfileEntity::class,
        GestureRuleEntity::class,
        AppShortcutEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AirEnissayDatabase : RoomDatabase() {
    abstract fun airEnissayDao(): AirEnissayDao

    companion object {
        @Volatile
        private var INSTANCE: AirEnissayDatabase? = null

        fun getInstance(context: Context): AirEnissayDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AirEnissayDatabase::class.java,
                    "air_enissay.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
