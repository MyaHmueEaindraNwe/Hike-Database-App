package com.example.hikedatabaseapp.dat

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase


@Database(
    entities = [
        Hike::class,
        Observation::class
    ],
    version = 2,
    exportSchema = false
)
abstract class HikeDatabase : RoomDatabase() {

    abstract fun hikeDao(): HikeDao

    companion object {
        @Volatile
        private var INSTANCE: HikeDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Add all the new columns with default values
                database.execSQL("ALTER TABLE hikes ADD COLUMN weather TEXT NOT NULL DEFAULT ''")
                database.execSQL("ALTER TABLE hikes ADD COLUMN photoPath TEXT NOT NULL DEFAULT ''")
                database.execSQL("ALTER TABLE hikes ADD COLUMN latitude REAL NOT NULL DEFAULT 0.0")
                database.execSQL("ALTER TABLE hikes ADD COLUMN longitude REAL NOT NULL DEFAULT 0.0")
                database.execSQL("ALTER TABLE hikes ADD COLUMN elevation REAL NOT NULL DEFAULT 0.0")
                database.execSQL("ALTER TABLE hikes ADD COLUMN estimatedTime INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE hikes ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE hikes ADD COLUMN rating REAL NOT NULL DEFAULT 0.0")
                database.execSQL("ALTER TABLE hikes ADD COLUMN trailType TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getDatabase(context: Context): HikeDatabase{
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HikeDatabase::class.java,
                    "hike_db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}