package com.example.widgetdate.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyEntryDao {
    
    @Query("SELECT * FROM daily_entries ORDER BY date DESC")
    fun getAllEntries(): Flow<List<DailyEntry>>
    
    @Query("SELECT * FROM daily_entries ORDER BY date DESC LIMIT :limit")
    fun getRecentEntries(limit: Int): Flow<List<DailyEntry>>
    
    @Query("SELECT * FROM daily_entries WHERE date = :date")
    suspend fun getEntryByDate(date: String): DailyEntry?
    
    @Query("SELECT * FROM daily_entries WHERE date = :date")
    fun getEntryByDateFlow(date: String): Flow<DailyEntry?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: DailyEntry)
    
    @Delete
    suspend fun deleteEntry(entry: DailyEntry)
    
    @Query("DELETE FROM daily_entries WHERE date = :date")
    suspend fun deleteByDate(date: String)
    
    @Query("SELECT COUNT(*) FROM daily_entries")
    fun getEntryCount(): Flow<Int>
    
    @Query("SELECT COUNT(*) FROM daily_entries WHERE date >= :startDate")
    suspend fun getStreakCount(startDate: String): Int
    
    @Query("SELECT * FROM daily_entries WHERE date LIKE :monthPattern ORDER BY date ASC")
    fun getEntriesForMonth(monthPattern: String): Flow<List<DailyEntry>>
}
