package com.example.widgetdate.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.widgetdate.data.AppDatabase
import com.example.widgetdate.data.DailyEntry
import com.example.widgetdate.data.DailyEntryRepository
import com.example.widgetdate.data.Habit
import com.example.widgetdate.data.HabitRepository
import com.example.widgetdate.data.SettingsRepository
import com.example.widgetdate.data.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar

class MainViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: DailyEntryRepository
    private val settingsRepository: SettingsRepository
    private val habitRepository: HabitRepository
    
    // Settings
    val useColoredGrid: StateFlow<Boolean>
    val themeMode: StateFlow<ThemeMode>
    
    // Habits
    val activeHabits: StateFlow<List<Habit>>
    val allHabitsMap: StateFlow<Map<Long, String>>
    
    // Today's entry state
    private val _todayMood = MutableStateFlow(3)
    val todayMood: StateFlow<Int> = _todayMood.asStateFlow()
    
    private val _todayEffort = MutableStateFlow(50)
    val todayEffort: StateFlow<Int> = _todayEffort.asStateFlow()
    
    private val _todayNote = MutableStateFlow("")
    val todayNote: StateFlow<String> = _todayNote.asStateFlow()
    
    private val _todayCompletedHabits = MutableStateFlow<Set<Long>>(emptySet())
    val todayCompletedHabits: StateFlow<Set<Long>> = _todayCompletedHabits.asStateFlow()
    
    private val _isSaved = MutableStateFlow(false)
    val isSaved: StateFlow<Boolean> = _isSaved.asStateFlow()
    
    // Recent entries for history
    val recentEntries: StateFlow<List<DailyEntry>>
    
    // Current year entries for the grid
    val currentYearEntries: StateFlow<List<DailyEntry>>
    
    // Year progress data
    val yearProgress: StateFlow<YearProgressData>
    
    // Streak count
    val streakCount: StateFlow<Int>
    
    init {
        val dao = AppDatabase.getDatabase(application).dailyEntryDao()
        val habitDao = AppDatabase.getDatabase(application).habitDao()
        repository = DailyEntryRepository(dao)
        settingsRepository = SettingsRepository(application)
        habitRepository = HabitRepository(habitDao)
        
        useColoredGrid = settingsRepository.useColoredGrid
            .stateIn(viewModelScope, SharingStarted.Lazily, false)
        
        themeMode = settingsRepository.themeMode
            .stateIn(viewModelScope, SharingStarted.Lazily, ThemeMode.SYSTEM)
            
        activeHabits = habitRepository.activeHabits
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
            
        allHabitsMap = habitRepository.allHabits
            .map { list -> list.associate { it.id to it.name } }
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyMap())
        
        recentEntries = repository.getRecentEntries(7)
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
            
        // Load current year entries
        val cal = Calendar.getInstance()
        currentYearEntries = repository.getEntriesForYear(
            cal.get(Calendar.YEAR)
        ).stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
        
        // Calculate Streak
        streakCount = repository.allEntries.map { entries ->
            calculateStreak(entries)
        }.stateIn(viewModelScope, SharingStarted.Lazily, 0)
        
        // Calculate year progress
        val calendar = Calendar.getInstance()
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        val totalDays = calendar.getActualMaximum(Calendar.DAY_OF_YEAR)
        val daysLeft = totalDays - dayOfYear
        val percent = (dayOfYear.toFloat() / totalDays.toFloat()) * 100
        val year = calendar.get(Calendar.YEAR)
        
        yearProgress = MutableStateFlow(
            YearProgressData(year, dayOfYear, daysLeft, percent)
        )
        
        // Load today's entry if exists
        loadTodayEntry()
    }
    
    fun setUseColoredGrid(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setUseColoredGrid(enabled)
        }
    }
    
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    private fun loadTodayEntry() {
        viewModelScope.launch {
            repository.getEntryByDate(DailyEntry.today())?.let { entry ->
                _todayMood.value = entry.mood
                _todayEffort.value = entry.effortPercent
                _todayNote.value = entry.note
                
                // Parse habits string "1,2,5" -> Set<Long>
                if (entry.completedHabitIds.isNotBlank()) {
                    _todayCompletedHabits.value = entry.completedHabitIds
                        .split(",")
                        .mapNotNull { it.toLongOrNull() }
                        .toSet()
                } else {
                    _todayCompletedHabits.value = emptySet()
                }
                
                _isSaved.value = true
            }
        }
    }
    
    fun updateMood(mood: Int) {
        _todayMood.value = mood
        _isSaved.value = false
    }
    
    fun updateEffort(percent: Int) {
        _todayEffort.value = percent
        
        // Auto-map effort/productivity to mood color (1-5)
        // 0-20% -> 1 (Red)
        // 21-40% -> 2 (Orange)
        // 41-60% -> 3 (Yellow)
        // 61-80% -> 4 (Light Green)
        // 81-100% -> 5 (Green)
        val calculatedMood = when (percent) {
            in 0..20 -> 1
            in 21..40 -> 2
            in 41..60 -> 3
            in 61..80 -> 4
            else -> 5
        }
        _todayMood.value = calculatedMood
        
        _isSaved.value = false
    }
    
    fun updateNote(note: String) {
        _todayNote.value = note
        _isSaved.value = false
    }
    
    fun toggleHabit(habitId: Long) {
        val current = _todayCompletedHabits.value.toMutableSet()
        if (current.contains(habitId)) {
            current.remove(habitId)
        } else {
            current.add(habitId)
        }
        _todayCompletedHabits.value = current
        _isSaved.value = false
    }
    
    fun addHabit(name: String) {
        viewModelScope.launch {
            habitRepository.addHabit(name)
        }
    }
    
    fun deleteHabit(habit: Habit) {
        viewModelScope.launch {
            habitRepository.deleteHabit(habit)
        }
    }
    
    fun saveEntry() {
        viewModelScope.launch {
            val entry = DailyEntry(
                date = DailyEntry.today(),
                mood = _todayMood.value,
                effortPercent = _todayEffort.value,
                note = _todayNote.value,
                completedHabitIds = _todayCompletedHabits.value.joinToString(",")
            )
            repository.saveEntry(entry)
            _isSaved.value = true
        }
    }
    
    // Motivational quotes
    private val quotes = listOf(
        "Make today count!",
        "Every day is a fresh start.",
        "You've got this!",
        "Progress, not perfection.",
        "Small steps lead to big changes.",
        "Be proud of how far you've come.",
        "Today is full of possibilities.",
        "Your only limit is your mind.",
        "Embrace the journey.",
        "You are capable of amazing things."
    )
    
    fun getRandomQuote(): String {
        return quotes.random()
    }
    
    private fun calculateStreak(entries: List<DailyEntry>): Int {
        if (entries.isEmpty()) return 0
        
        val sortedDates = entries.map { LocalDate.parse(it.date) }.sortedDescending().toSet().toList()
        if (sortedDates.isEmpty()) return 0
        
        val today = LocalDate.now()
        val yesterday = today.minusDays(1)
        
        // Streak is active if there is an entry for today OR yesterday
        // If the latest entry is before yesterday, the streak is broken (0)
        val latestEntryDate = sortedDates.first()
        if (latestEntryDate != today && latestEntryDate != yesterday) {
            return 0
        }
        
        var streak = 0
        var checkDate = if (sortedDates.contains(today)) today else yesterday
        
        // Check backwards
        for (date in sortedDates) {
            if (date == checkDate) {
                streak++
                checkDate = checkDate.minusDays(1)
            } else {
                // Gap found
                break
            }
        }
        return streak
    }
    
    fun formatDateForDisplay(dateString: String): String {
        return try {
            val date = LocalDate.parse(dateString)
            val today = LocalDate.now()
            val yesterday = today.minusDays(1)
            
            when (date) {
                today -> "Today"
                yesterday -> "Yesterday"
                else -> date.format(DateTimeFormatter.ofPattern("MMM d"))
            }
        } catch (e: Exception) {
            dateString
        }
    }
}

data class YearProgressData(
    val year: Int,
    val dayOfYear: Int,
    val daysLeft: Int,
    val percent: Float
)
