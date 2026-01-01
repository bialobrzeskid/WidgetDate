# Compose
-dontwarn androidx.compose.**
-keep class androidx.compose.** { *; }
-keepclassmembers class androidx.compose.** { *; }

# Glance
-keep class androidx.glance.** { *; }
-keepclassmembers class androidx.glance.** { *; }

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Keep widget classes
-keep class com.example.widgetdate.DateWidget { *; }
-keep class com.example.widgetdate.DateWidgetReceiver { *; }
-keep class com.example.widgetdate.BootReceiver { *; }
-keep class com.example.widgetdate.WidgetUpdateHelper { *; }
-keep class com.example.widgetdate.WidgetConfigActivity { *; }
-keep class com.example.widgetdate.MainActivity { *; }
-keep class com.example.widgetdate.NotificationHelper { *; }
-keep class com.example.widgetdate.NotificationReceiver { *; }

# Keep data classes
-keep class com.example.widgetdate.data.** { *; }
-keep class com.example.widgetdate.ui.** { *; }

# DataStore preferences keys
-keepclassmembers class com.example.widgetdate.WidgetConfigActivity$Companion {
    public static ** *;
}

# Keep Kotlin metadata
-keepattributes RuntimeVisibleAnnotations
-keep class kotlin.Metadata { *; }

# R8 full mode
-allowaccessmodification
-repackageclasses
