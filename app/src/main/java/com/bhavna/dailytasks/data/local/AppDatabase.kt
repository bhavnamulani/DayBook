package com.bhavna.dailytasks.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [TaskEntity::class, CategoryEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `categories` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `icon` TEXT NOT NULL,
                        `color` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL DEFAULT ${System.currentTimeMillis()},
                        `isDefault` INTEGER NOT NULL DEFAULT 0
                    )"""
                )
                db.execSQL("ALTER TABLE `tasks` ADD COLUMN `categoryId` INTEGER DEFAULT NULL")
                insertDefaults(db)
            }
        }

        private fun insertDefaults(db: SupportSQLiteDatabase) {
            val now = System.currentTimeMillis()
            val defaults = listOf(
                Triple("Office", "🏢", "#7BA0C4"),
                Triple("Home", "🏠", "#6E8A6A"),
                Triple("Market", "🛒", "#D4A574"),
                Triple("Personal", "👤", "#8B7EB8"),
                Triple("Ideas", "💡", "#C4A94D")
            )
            defaults.forEach { (name, icon, color) ->
                db.execSQL(
                    "INSERT OR IGNORE INTO categories (name, icon, color, createdAt, isDefault) VALUES (?, ?, ?, ?, 1)",
                    arrayOf<Any>(name, icon, color, now)
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "daily_tasks_db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            insertDefaults(db)
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
