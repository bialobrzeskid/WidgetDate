package com.example.widgetdate

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import androidx.core.app.NotificationCompat
import java.util.Calendar

class NotificationHelper(private val context: Context) {
    
    companion object {
        const val CHANNEL_ID = "daily_reflection"
        const val CHANNEL_NAME = "Daily Reminders"
        
        const val MORNING_NOTIFICATION_ID = 1001
        const val EVENING_NOTIFICATION_ID = 1002
        
        const val ACTION_MORNING = "com.example.widgetdate.MORNING_REMINDER"
        const val ACTION_EVENING = "com.example.widgetdate.EVENING_REMINDER"
        
        const val PREFS_NAME = "notification_prefs"
        const val KEY_MORNING_ENABLED = "morning_enabled"
        const val KEY_EVENING_ENABLED = "evening_enabled"
        const val KEY_MORNING_HOUR = "morning_hour"
        const val KEY_MORNING_MINUTE = "morning_minute"
        const val KEY_EVENING_HOUR = "evening_hour"
        const val KEY_EVENING_MINUTE = "evening_minute"
        
        private val morningQuotes = listOf(
            "Rise and shine! Make today count.",
            "A new day, a new opportunity.",
            "Good morning! You've got this.",
            "Today is full of possibilities.",
            "Start strong, finish stronger!",
            "Every morning brings new potential.",
            "Make today amazing!",
            "Your journey continues today."
        )
        
        private val eveningMessages = listOf(
            "How was your day? Take a moment to reflect.",
            "Time to log your daily reflection.",
            "Don't forget to record today's moments.",
            "A few minutes of reflection goes a long way.",
            "How did you show up today?"
        )
    }
    
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    
    init {
        createNotificationChannel()
    }
    
    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Daily motivation and reflection reminders"
        }
        
        val notificationManager = context.getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(channel)
    }
    
    fun isMorningEnabled(): Boolean = prefs.getBoolean(KEY_MORNING_ENABLED, true)
    fun isEveningEnabled(): Boolean = prefs.getBoolean(KEY_EVENING_ENABLED, true)
    fun getMorningHour(): Int = prefs.getInt(KEY_MORNING_HOUR, 8)
    fun getMorningMinute(): Int = prefs.getInt(KEY_MORNING_MINUTE, 0)
    fun getEveningHour(): Int = prefs.getInt(KEY_EVENING_HOUR, 21)
    fun getEveningMinute(): Int = prefs.getInt(KEY_EVENING_MINUTE, 0)
    
    fun setMorningEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_MORNING_ENABLED, enabled).apply()
        if (enabled) scheduleMorningNotification() else cancelMorningNotification()
    }
    
    fun setEveningEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_EVENING_ENABLED, enabled).apply()
        if (enabled) scheduleEveningNotification() else cancelEveningNotification()
    }
    
    fun setMorningTime(hour: Int, minute: Int) {
        prefs.edit()
            .putInt(KEY_MORNING_HOUR, hour)
            .putInt(KEY_MORNING_MINUTE, minute)
            .apply()
        if (isMorningEnabled()) scheduleMorningNotification()
    }
    
    fun setEveningTime(hour: Int, minute: Int) {
        prefs.edit()
            .putInt(KEY_EVENING_HOUR, hour)
            .putInt(KEY_EVENING_MINUTE, minute)
            .apply()
        if (isEveningEnabled()) scheduleEveningNotification()
    }
    
    fun scheduleMorningNotification() {
        scheduleNotification(
            hour = getMorningHour(),
            minute = getMorningMinute(),
            action = ACTION_MORNING,
            requestCode = MORNING_NOTIFICATION_ID
        )
    }
    
    fun scheduleEveningNotification() {
        scheduleNotification(
            hour = getEveningHour(),
            minute = getEveningMinute(),
            action = ACTION_EVENING,
            requestCode = EVENING_NOTIFICATION_ID
        )
    }
    
    private fun scheduleNotification(hour: Int, minute: Int, action: String, requestCode: Int) {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            
            // If time has passed today, schedule for tomorrow
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            this.action = action
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        try {
            alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pendingIntent
            )
        } catch (e: SecurityException) {
            e.printStackTrace()
            // In case of permission issues, we log it but don't crash
        }
    }
    
    fun cancelMorningNotification() {
        cancelNotification(ACTION_MORNING, MORNING_NOTIFICATION_ID)
    }
    
    fun cancelEveningNotification() {
        cancelNotification(ACTION_EVENING, EVENING_NOTIFICATION_ID)
    }
    
    private fun cancelNotification(action: String, requestCode: Int) {
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            this.action = action
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        alarmManager.cancel(pendingIntent)
    }
    
    fun scheduleAllNotifications() {
        if (isMorningEnabled()) scheduleMorningNotification()
        if (isEveningEnabled()) scheduleEveningNotification()
    }
    
    fun showMorningNotification() {
        val daysLeft = getDaysLeftInYear()
        val quote = morningQuotes.random()
        
        showNotification(
            id = MORNING_NOTIFICATION_ID,
            title = "Good Morning!",
            message = "$quote ($daysLeft days left in ${Calendar.getInstance().get(Calendar.YEAR)})"
        )
    }
    
    fun showEveningNotification() {
        val message = eveningMessages.random()
        
        showNotification(
            id = EVENING_NOTIFICATION_ID,
            title = "Daily Reflection",
            message = message
        )
    }
    
    private fun showNotification(id: Int, title: String, message: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        val notificationManager = context.getSystemService(NotificationManager::class.java)
        notificationManager.notify(id, notification)
    }
    
    private fun getDaysLeftInYear(): Int {
        val calendar = Calendar.getInstance()
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        val totalDays = calendar.getActualMaximum(Calendar.DAY_OF_YEAR)
        return totalDays - dayOfYear
    }
}

class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val helper = NotificationHelper(context)
        
        when (intent.action) {
            NotificationHelper.ACTION_MORNING -> helper.showMorningNotification()
            NotificationHelper.ACTION_EVENING -> helper.showEveningNotification()
            Intent.ACTION_BOOT_COMPLETED -> helper.scheduleAllNotifications()
        }
    }
}
