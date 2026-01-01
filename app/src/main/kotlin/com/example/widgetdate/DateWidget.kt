package com.example.widgetdate

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.*
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.text.FontWeight
import java.util.*
import androidx.compose.ui.graphics.Color
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.currentState
import androidx.glance.LocalSize
import androidx.glance.LocalContext
import androidx.glance.appwidget.SizeMode
import kotlin.math.sqrt
import kotlin.math.min

class DateWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Exact

    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        // Self-healing check: if date changed since last update, mark as updated now
        // This catches cases where broadcasts were missed (phone off, etc.)
        if (WidgetUpdateHelper.needsUpdate(context)) {
            WidgetUpdateHelper.saveLastUpdateDate(context)
        }
        
        val calendar = Calendar.getInstance()
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        val totalDaysInYear = calendar.getActualMaximum(Calendar.DAY_OF_YEAR)
        val daysLeft = totalDaysInYear - dayOfYear
        val percent = (dayOfYear.toFloat() / totalDaysInYear.toFloat()) * 100
        val currentYear = calendar.get(Calendar.YEAR)

        provideContent {
            val prefs = currentState<androidx.datastore.preferences.core.Preferences>()
            
            // Read all preferences with defaults
            val backgroundColorInt = prefs[WidgetConfigActivity.BackgroundColorKey] ?: android.graphics.Color.BLACK
            val filledDotColorInt = prefs[WidgetConfigActivity.FilledDotColorKey] ?: android.graphics.Color.WHITE
            val emptyDotColorInt = prefs[WidgetConfigActivity.EmptyDotColorKey] ?: android.graphics.Color.parseColor("#3A3A3C")
            val textColorInt = prefs[WidgetConfigActivity.TextColorKey] ?: android.graphics.Color.WHITE
            val secondaryTextColorInt = prefs[WidgetConfigActivity.SecondaryTextColorKey] ?: android.graphics.Color.parseColor("#98989D")
            val isSquare = prefs[WidgetConfigActivity.ShapeKey] ?: true
            val showYear = prefs[WidgetConfigActivity.ShowYearKey] ?: true
            val showDaysLeft = prefs[WidgetConfigActivity.ShowDaysLeftKey] ?: true
            val showPercent = prefs[WidgetConfigActivity.ShowPercentKey] ?: true
            val customDaysLabel = prefs[WidgetConfigActivity.CustomDaysLabelKey] ?: "days left"
            
            val size = LocalSize.current
            val ctx = LocalContext.current
            val displayMetrics = ctx.resources.displayMetrics
            val widthPx = size.width.value * displayMetrics.density
            val heightPx = size.height.value * displayMetrics.density

            // Generate the bitmap for the dots
            val dotsBitmap = createYearProgressBitmap(
                context = ctx,
                dayOfYear = dayOfYear,
                totalDays = totalDaysInYear,
                isSquare = isSquare,
                availableWidthPx = widthPx,
                availableHeightPx = heightPx,
                filledColor = filledDotColorInt,
                emptyColor = emptyDotColorInt
            )
            
            DateWidgetContent(
                year = currentYear,
                daysLeft = daysLeft,
                percent = percent,
                dotsBitmap = dotsBitmap,
                backgroundColor = backgroundColorInt,
                textColor = textColorInt,
                secondaryTextColor = secondaryTextColorInt,
                showYear = showYear,
                showDaysLeft = showDaysLeft,
                showPercent = showPercent,
                customDaysLabel = customDaysLabel
            )
        }
    }

    private fun createYearProgressBitmap(
        context: Context, 
        dayOfYear: Int, 
        totalDays: Int, 
        isSquare: Boolean,
        availableWidthPx: Float,
        availableHeightPx: Float,
        filledColor: Int,
        emptyColor: Int
    ): Bitmap {
        val density = context.resources.displayMetrics.density
        
        // Minimal padding - the dots should extend close to the edges
        val contentPadding = 4 * density
        val headerSpace = 80 * density
        
        val safeWidth = (availableWidthPx - contentPadding).coerceAtLeast(100f)
        val safeHeight = (availableHeightPx - headerSpace).coerceAtLeast(100f)

        // Calculate columns based on aspect ratio
        val ratio = safeWidth / safeHeight
        val columns = sqrt(totalDays * ratio).toInt().coerceAtLeast(1)
        
        // Adjust rows
        val rows = (totalDays + columns - 1) / columns
        
        // Calculate dimensions
        val maxCellWidth = safeWidth / columns
        val maxCellHeight = safeHeight / rows
        
        // Choose the smaller dimension to keep dots square-ish and fit in bounds
        val cellSize = min(maxCellWidth, maxCellHeight)
        
        val dotSize = cellSize * 0.75f 
        val spacing = cellSize * 0.25f 
        // Corner radius: for rounded rect or circle
        val cornerRadius = if (isSquare) dotSize * 0.25f else dotSize / 2
        
        val width = (columns * cellSize).toInt()
        val height = (rows * cellSize).toInt()

        val bitmap = Bitmap.createBitmap(width.coerceAtLeast(1), height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        
        val paintFilled = Paint().apply {
            color = filledColor
            isAntiAlias = true
        }
        
        val paintEmpty = Paint().apply {
            color = emptyColor
            isAntiAlias = true
        }

        for (i in 0 until totalDays) {
            val r = i / columns
            val c = i % columns
            
            val left = c * cellSize + (spacing / 2)
            val top = r * cellSize + (spacing / 2)
            val right = left + dotSize
            val bottom = top + dotSize
            
            val isFilled = (i + 1) <= dayOfYear
            
            canvas.drawRoundRect(left, top, right, bottom, cornerRadius, cornerRadius, if (isFilled) paintFilled else paintEmpty)
        }

        return bitmap
    }

    @Composable
    private fun DateWidgetContent(
        year: Int,
        daysLeft: Int,
        percent: Float,
        dotsBitmap: Bitmap,
        backgroundColor: Int,
        textColor: Int,
        secondaryTextColor: Int,
        showYear: Boolean,
        showDaysLeft: Boolean,
        showPercent: Boolean,
        customDaysLabel: String
    ) {
        // Convert Android color int to Compose Color
        val bgColor = Color(backgroundColor)
        val mainTextColor = Color(textColor)
        val secondaryColor = Color(secondaryTextColor)
        
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(bgColor)
                .padding(16.dp)
                .clickable(actionStartActivity<MainActivity>()),
            verticalAlignment = Alignment.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Section - only show if at least one text element is visible
            if (showYear || showDaysLeft || showPercent) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Year (Left)
                    if (showYear) {
                        Text(
                            text = year.toString(),
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = ColorProvider(secondaryColor)
                            )
                        )
                    }
                    
                    Spacer(GlanceModifier.defaultWeight())
                    
                    // Days Left (Center)
                    if (showDaysLeft) {
                        Text(
                            text = "$daysLeft $customDaysLabel",
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = ColorProvider(mainTextColor)
                            )
                        )
                    }
                    
                    Spacer(GlanceModifier.defaultWeight())
                    
                    // Percent (Right)
                    if (showPercent) {
                        Text(
                            text = String.format("%.0f%%", percent),
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = ColorProvider(secondaryColor)
                            )
                        )
                    }
                }
                
                Spacer(GlanceModifier.height(16.dp))
            }

            // Display the generated bitmap
            Image(
                provider = ImageProvider(dotsBitmap),
                contentDescription = "Year Progress Dots",
                modifier = GlanceModifier.fillMaxWidth()
            )
        }
    }
}
