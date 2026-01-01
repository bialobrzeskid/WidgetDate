package com.example.widgetdate.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [DailyEntry::class, Habit::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun dailyEntryDao(): DailyEntryDao
    abstract fun habitDao(): HabitDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE daily_entries ADD COLUMN cleanedRoom INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE daily_entries ADD COLUMN exercised INTEGER NOT NULL DEFAULT 0")
            }
        }
        
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // 1. Create habits table
                database.execSQL("CREATE TABLE IF NOT EXISTS `habits` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `isActive` INTEGER NOT NULL DEFAULT 1)")
                
                // 2. Insert default habits
                // We use specific IDs to match the migration logic
                database.execSQL("INSERT INTO habits (id, name, isActive) VALUES (1, 'Cleaned Room', 1)")
                database.execSQL("INSERT INTO habits (id, name, isActive) VALUES (2, 'Exercised', 1)")
                
                // 3. Add column to daily_entries
                database.execSQL("ALTER TABLE daily_entries ADD COLUMN completedHabitIds TEXT NOT NULL DEFAULT ''")
                
                // 4. Migrate data
                // Cleaned Room only
                database.execSQL("UPDATE daily_entries SET completedHabitIds = '1' WHERE cleanedRoom = 1 AND exercised = 0")
                // Exercised only
                database.execSQL("UPDATE daily_entries SET completedHabitIds = '2' WHERE cleanedRoom = 0 AND exercised = 1")
                // Both
                database.execSQL("UPDATE daily_entries SET completedHabitIds = '1,2' WHERE cleanedRoom = 1 AND exercised = 1")
            }
        }
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "daily_reflection_db"
                )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
