package com.example.widgetdate.data

import kotlinx.coroutines.flow.Flow

class HabitRepository(private val habitDao: HabitDao) {
    val activeHabits: Flow<List<Habit>> = habitDao.getAllActiveHabits()
    val allHabits: Flow<List<Habit>> = habitDao.getAllHabits()
    
    suspend fun addHabit(name: String) {
        val habit = Habit(name = name)
        habitDao.insertHabit(habit)
    }
    
    suspend fun deleteHabit(habit: Habit) {
        // Soft delete
        habitDao.archiveHabit(habit.id)
    }
}
