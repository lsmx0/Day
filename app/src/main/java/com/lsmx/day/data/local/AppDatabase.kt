package com.lsmx.day.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.lsmx.day.data.local.entity.MainEvent
import com.lsmx.day.data.local.entity.SubEvent

/**
 * v1 → v2 迁移：添加 backgroundColor 列（已废弃，兼容旧版）
 */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE main_events ADD COLUMN backgroundColor TEXT DEFAULT NULL")
    }
}

/**
 * v2 → v3 迁移：添加 color 列（ARGB Int），替代 backgroundColor
 */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE main_events ADD COLUMN color INTEGER NOT NULL DEFAULT ${MainEvent.DEFAULT_COLOR}"
        )
    }
}

/**
 * v1 → v3 直跳迁移（兼容首次安装后直接从 v1 升级的场景）
 */
val MIGRATION_1_3 = object : Migration(1, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE main_events ADD COLUMN backgroundColor TEXT DEFAULT NULL")
        db.execSQL(
            "ALTER TABLE main_events ADD COLUMN color INTEGER NOT NULL DEFAULT ${MainEvent.DEFAULT_COLOR}"
        )
    }
}

@Database(
    entities = [MainEvent::class, SubEvent::class],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun eventDao(): EventDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "day_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_1_3)
                    .fallbackToDestructiveMigration()
                    .build().also { INSTANCE = it }
            }
        }
    }
}
