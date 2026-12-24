package com.metalref.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.metalref.app.data.db.dao.FavoriteDao
import com.metalref.app.data.db.entity.FavoriteEntity

@Database(
    entities = [FavoriteEntity::class],
    version  = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao

    companion object {
        /** Сохраняем избранное при переходе схемы 3 -> 4 (без потери данных). */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) { /* схема не менялась */ }
        }
    }
}
