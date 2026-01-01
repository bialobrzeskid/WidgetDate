package com.example.widgetdate

import android.content.Context
import android.content.SharedPreferences
import java.util.Calendar

/**
 * Helper to track when the widget was last updated.
 * Used for self-healing: if the date changed but we missed the broadcast,
 * the widget can detect this and refresh itself.
 */
object WidgetUpdateHelper {
    private const val PREFS_NAME = "widget_update_prefs"
    private const val KEY_LAST_DAY_OF_YEAR = "last_day_of_year"
    private const val KEY_LAST_YEAR = "last_year"
    
    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
    
    /**
     * Save the current date as the last update date
     */
    fun saveLastUpdateDate(context: Context) {
        val calendar = Calendar.getInstance()
        getPrefs(context).edit()
            .putInt(KEY_LAST_DAY_OF_YEAR, calendar.get(Calendar.DAY_OF_YEAR))
            .putInt(KEY_LAST_YEAR, calendar.get(Calendar.YEAR))
            .apply()
    }
    
    /**
     * Check if the date has changed since the last update
     * Returns true if we need to update (date changed or never updated)
     */
    fun needsUpdate(context: Context): Boolean {
        val prefs = getPrefs(context)
        val calendar = Calendar.getInstance()
        
        val currentDayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        val currentYear = calendar.get(Calendar.YEAR)
        
        val lastDayOfYear = prefs.getInt(KEY_LAST_DAY_OF_YEAR, -1)
        val lastYear = prefs.getInt(KEY_LAST_YEAR, -1)
        
        // If never updated or date changed, we need to update
        return lastDayOfYear != currentDayOfYear || lastYear != currentYear
    }
    
    /**
     * Get last update info for debugging
     */
    fun getLastUpdateInfo(context: Context): String {
        val prefs = getPrefs(context)
        val lastDay = prefs.getInt(KEY_LAST_DAY_OF_YEAR, -1)
        val lastYear = prefs.getInt(KEY_LAST_YEAR, -1)
        return "Last update: Day $lastDay of $lastYear"
    }
}
