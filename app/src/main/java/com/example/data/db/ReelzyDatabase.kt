package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        VideoMetaEntity::class,
        VideoCommentEntity::class,
        PickedVideoEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class ReelzyDatabase : RoomDatabase() {
    abstract fun reelzyDao(): ReelzyDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE video_meta ADD COLUMN lastWatchedAt INTEGER NOT NULL DEFAULT 0",
                )
            }
        }

        @Volatile
        private var instance: ReelzyDatabase? = null

        fun getInstance(context: Context): ReelzyDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ReelzyDatabase::class.java,
                    "reelzy_local.db",
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
