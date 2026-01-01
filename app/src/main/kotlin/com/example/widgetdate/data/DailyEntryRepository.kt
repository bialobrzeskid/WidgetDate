package com.example.widgetdate.data

import kotlinx.coroutines.flow.Flow

class DailyEntryRepository(private val dao: DailyEntryDao) {
    
    val allEntries: Flow<List<DailyEntry>> = dao.getAllEntries()
    
    fun getRecentEntries(limit: Int = 7): Flow<List<DailyEntry>> = dao.getRecentEntries(limit)
    
    fun getTodayEntry(): Flow<DailyEntry?> = dao.getEntryByDateFlow(DailyEntry.today())
    
    suspend fun getEntryByDate(date: String): DailyEntry? = dao.getEntryByDate(date)
    
    suspend fun saveEntry(entry: DailyEntry) = dao.insertEntry(entry)
    
    suspend fun deleteEntry(entry: DailyEntry) = dao.deleteEntry(entry)
    
    fun getEntryCount(): Flow<Int> = dao.getEntryCount()
    
    fun getEntriesForMonth(year: Int, month: Int): Flow<List<DailyEntry>> {
        // Format: "YYYY-MM-%"
        val monthStr = String.format("%04d-%02d-%%", year, month)
        return dao.getEntriesForMonth(monthStr)
    }

    fun getEntriesForYear(year: Int): Flow<List<DailyEntry>> {
        // Format: "YYYY-%"
        val yearStr = String.format("%04d-%%", year)
        return dao.getEntriesForMonth(yearStr) // Reusing the DAO method as it takes a pattern
    }
}
