package com.example.widgetdate

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.GlanceAppWidgetManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Receiver that triggers when the device boots.
 * Checks if the date changed while the device was off and updates widgets if needed.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val manager = GlanceAppWidgetManager(context)
                    val glanceIds = manager.getGlanceIds(DateWidget::class.java)
                    
                    if (glanceIds.isNotEmpty()) {
                        // Check if date changed while device was off
                        if (WidgetUpdateHelper.needsUpdate(context)) {
                            // Update all widgets
                            glanceIds.forEach { glanceId ->
                                DateWidget().update(context, glanceId)
                            }
                            // Save update timestamp
                            WidgetUpdateHelper.saveLastUpdateDate(context)
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}
