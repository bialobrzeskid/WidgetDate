package com.example.widgetdate.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/**
 * Represents a daily journal entry with mood, effort rating, and notes
 */
@Entity(tableName = "daily_entries")
data class DailyEntry(
    @PrimaryKey
    val date: String, // Format: "2026-01-01"
    val mood: Int, // 1-5 (😔 to 🤩)
    val effortPercent: Int, // 0-100
    val note: String,
    val cleanedRoom: Boolean = false,
    val exercised: Boolean = false,
    val completedHabitIds: String = "", // Comma-separated IDs: "1,2,5"
    val createdAt: Long = System.currentTimeMillis()
) {
    fun hasHabit(habitId: Long): Boolean {
        if (completedHabitIds.isBlank()) return false
        return completedHabitIds.split(",").any { it == habitId.toString() }
    }
    
    fun withToggledHabit(habitId: Long): DailyEntry {
        val currentIds = if (completedHabitIds.isBlank()) {
            mutableListOf()
        } else {
            completedHabitIds.split(",").toMutableList()
        }
        
        val idStr = habitId.toString()
        if (currentIds.contains(idStr)) {
            currentIds.remove(idStr)
        } else {
            currentIds.add(idStr)
        }
        
        return this.copy(completedHabitIds = currentIds.joinToString(","))
    }

    companion object {
        fun today(): String = LocalDate.now().toString()
        
        fun getMoodEmoji(mood: Int): String = when (mood) {
            1 -> "😔"
            2 -> "😐"
            3 -> "🙂"
            4 -> "😊"
            5 -> "🤩"
            else -> "🙂"
        }
        
        fun getMoodLabel(mood: Int): String = when (mood) {
            1 -> "Rough"
            2 -> "Meh"
            3 -> "Okay"
            4 -> "Good"
            5 -> "Amazing"
            else -> "Okay"
        }
    }
}
