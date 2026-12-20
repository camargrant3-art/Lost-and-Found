package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [
    ScanRecordEntity::class,
    PlatformCheckEntity::class,
    IdentityProfileEntity::class,
    HygieneStateEntity::class,
  ],
  version = 2,
  exportSchema = false,
)
abstract class MirrorCheckDatabase : RoomDatabase() {
  abstract fun appDao(): AppDao

  companion object {
    private val MIGRATION_1_2 = object : Migration(1, 2) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE identity_profile ADD COLUMN birthDate TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE identity_profile ADD COLUMN country TEXT NOT NULL DEFAULT ''")
      }
    }

    @Volatile
    private var instance: MirrorCheckDatabase? = null

    fun getInstance(context: Context): MirrorCheckDatabase {
      return instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
          context.applicationContext,
          MirrorCheckDatabase::class.java,
          "mirrorcheck_local.db",
        ).addMigrations(MIGRATION_1_2).build().also { instance = it }
      }
    }
  }
}
