package com.luleme.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.luleme.data.local.dao.RecordDao
import com.luleme.data.local.dao.UserSettingsDao
import com.luleme.data.local.entity.RecordEntity
import com.luleme.data.local.entity.UserSettingsEntity

@Database(entities = [RecordEntity::class, UserSettingsEntity::class], version = 2, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recordDao(): RecordDao
    abstract fun userSettingsDao(): UserSettingsDao

    companion object {
        /** v1 → v2：记录增加 type 列（takeoff | rest），存量数据全部视为起飞。 */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE records ADD COLUMN type TEXT NOT NULL DEFAULT 'takeoff'"
                )
            }
        }
    }
}
