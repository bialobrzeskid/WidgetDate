package com.example.widgetdate

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.example.widgetdate.ui.theme.WidgetDateTheme
import kotlinx.coroutines.launch

class WidgetConfigActivity : ComponentActivity() {

    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    // Popular color presets with names
    data class ColorPreset(val name: String, val color: Color)
    
    private val backgroundColors = listOf(
        ColorPreset("Black", Color(0xFF000000)),
        ColorPreset("Dark Gray", Color(0xFF1C1C1E)),
        ColorPreset("Charcoal", Color(0xFF2C2C2E)),
        ColorPreset("Navy", Color(0xFF1A1A2E)),
        ColorPreset("Deep Blue", Color(0xFF0A192F)),
        ColorPreset("Midnight", Color(0xFF121212)),
        ColorPreset("Slate", Color(0xFF3A3A3C)),
        ColorPreset("White", Color(0xFFFFFFFF)),
        ColorPreset("Light Gray", Color(0xFFF2F2F7)),
        ColorPreset("Cream", Color(0xFFFAF9F6)),
        ColorPreset("Transparent", Color(0x00000000))
    )
    
    private val accentColors = listOf(
        ColorPreset("White", Color(0xFFFFFFFF)),
        ColorPreset("Green", Color(0xFF30D158)),
        ColorPreset("Blue", Color(0xFF0A84FF)),
        ColorPreset("Cyan", Color(0xFF64D2FF)),
        ColorPreset("Yellow", Color(0xFFFFD60A)),
        ColorPreset("Orange", Color(0xFFFF9F0A)),
        ColorPreset("Pink", Color(0xFFFF375F)),
        ColorPreset("Purple", Color(0xFFBF5AF2)),
        ColorPreset("Red", Color(0xFFFF453A)),
        ColorPreset("Mint", Color(0xFF63E6BE)),
        ColorPreset("Black", Color(0xFF000000)),
        ColorPreset("Dark Gray", Color(0xFF8E8E93))
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val extras = intent.extras
        if (extras != null) {
            appWidgetId = extras.getInt(
                AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID
            )
        }

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }
        
        val resultValue = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        setResult(Activity.RESULT_CANCELED, resultValue)

        setContent {
            WidgetDateTheme(
                darkTheme = false // Force light theme for configuration to match design system request unless specified otherwise
            ) {
                // Apply background manually as WidgetDateTheme handles Scaffolds usually
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ConfigurationScreen()
                }
            }
        }
    }
    
    private fun intToColor(colorInt: Int): Color {
        return Color(colorInt)
    }
    
    // Helper to determine if a color is light or dark
    private fun isColorLight(color: Color): Boolean {
        val luminance = 0.299 * color.red + 0.587 * color.green + 0.114 * color.blue
        return luminance > 0.5
    }
    
    // Get smart default colors based on background
    private fun getSmartTextColor(backgroundColor: Color): Color {
        return if (isColorLight(backgroundColor) || backgroundColor.alpha < 0.5f) {
            Color(0xFF000000)
        } else {
            Color(0xFFFFFFFF)
        }
    }
    
    private fun getSmartSecondaryColor(backgroundColor: Color): Color {
        return if (isColorLight(backgroundColor) || backgroundColor.alpha < 0.5f) {
            Color(0xFF8E8E93)
        } else {
            Color(0xFF98989D)
        }
    }
    
    private fun getSmartEmptyDotColor(backgroundColor: Color): Color {
        return if (isColorLight(backgroundColor) || backgroundColor.alpha < 0.5f) {
            Color(0xFFD1D1D6)
        } else {
            Color(0xFF3A3A3C)
        }
    }

    @Composable
    fun ConfigurationScreen() {
        val scope = rememberCoroutineScope()
        val context = this
        
        // State for loading existing settings
        var isLoading by remember { mutableStateOf(true) }
        
        // Settings state with defaults
        var backgroundColor by remember { mutableStateOf(backgroundColors[0].color) }
        var filledDotColor by remember { mutableStateOf(accentColors[0].color) }
        var textColor by remember { mutableStateOf(Color.White) }
        var secondaryTextColor by remember { mutableStateOf(Color(0xFF98989D)) }
        var emptyDotColor by remember { mutableStateOf(Color(0xFF3A3A3C)) }
        var isSquare by remember { mutableStateOf(true) }
        var showYear by remember { mutableStateOf(true) }
        var showDaysLeft by remember { mutableStateOf(true) }
        var showPercent by remember { mutableStateOf(true) }
        var customDaysLabel by remember { mutableStateOf(context.getString(R.string.widget_custom_label_placeholder)) }
        
        // Track if this is first background change (to avoid overriding loaded colors)
        var hasUserChangedBackground by remember { mutableStateOf(false) }
        
        // Load existing settings when reconfiguring
        LaunchedEffect(Unit) {
            try {
                val glanceId = GlanceAppWidgetManager(context).getGlanceIdBy(appWidgetId)
                val prefs = getAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId)
                
                // Load saved values if they exist
                prefs[BackgroundColorKey]?.let { backgroundColor = intToColor(it) }
                prefs[FilledDotColorKey]?.let { filledDotColor = intToColor(it) }
                prefs[EmptyDotColorKey]?.let { emptyDotColor = intToColor(it) }
                prefs[TextColorKey]?.let { textColor = intToColor(it) }
                prefs[SecondaryTextColorKey]?.let { secondaryTextColor = intToColor(it) }
                prefs[ShapeKey]?.let { isSquare = it }
                prefs[ShowYearKey]?.let { showYear = it }
                prefs[ShowDaysLeftKey]?.let { showDaysLeft = it }
                prefs[ShowPercentKey]?.let { showPercent = it }
                prefs[CustomDaysLabelKey]?.let { customDaysLabel = it }
            } catch (e: Exception) {
                // Widget is new, use defaults
            }
            isLoading = false
        }
        
        // Auto-adapt colors when background changes (only if user changed it)
        LaunchedEffect(backgroundColor) {
            if (hasUserChangedBackground) {
                textColor = getSmartTextColor(backgroundColor)
                secondaryTextColor = getSmartSecondaryColor(backgroundColor)
                emptyDotColor = getSmartEmptyDotColor(backgroundColor)
                // Also adapt filled dot color if it would be invisible
                if (filledDotColor == backgroundColor) {
                    filledDotColor = if (isColorLight(backgroundColor)) Color.Black else Color.White
                }
            }
        }
        
        val scrollState = rememberScrollState()

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.Black)
            }
            return
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(scrollState)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.widget_config_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(20.dp))

            // === LIVE PREVIEW ===
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Checkerboard pattern for transparent backgrounds
                    if (backgroundColor.alpha < 1f) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.6f)
                                .clip(RoundedCornerShape(20.dp))
                        ) {
                            val tileSize = 12.dp.toPx()
                            val cols = (size.width / tileSize).toInt() + 1
                            val rows = (size.height / tileSize).toInt() + 1
                            for (row in 0..rows) {
                                for (col in 0..cols) {
                                    val isLight = (row + col) % 2 == 0
                                    drawRect(
                                        color = if (isLight) Color(0xFFE0E0E0) else Color(0xFFBDBDBD),
                                        topLeft = Offset(col * tileSize, row * tileSize),
                                        size = Size(tileSize, tileSize)
                                    )
                                }
                            }
                        }
                    }
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.6f)
                            .background(backgroundColor, RoundedCornerShape(20.dp))
                            .padding(16.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (showYear) {
                                    Text("2026", color = secondaryTextColor, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                                Spacer(Modifier.weight(1f))
                                if (showDaysLeft) {
                                    Text("364 $customDaysLabel", color = textColor, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                                Spacer(Modifier.weight(1f))
                                if (showPercent) {
                                    Text("0%", color = secondaryTextColor, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                            
                            Spacer(Modifier.height(12.dp))
                            
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceEvenly
                            ) {
                                repeat(5) { rowIndex ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        repeat(14) { colIndex ->
                                            val isFilled = (rowIndex == 0 && colIndex == 0)
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .background(
                                                        color = if (isFilled) filledDotColor else emptyDotColor,
                                                        shape = if (isSquare) RoundedCornerShape(3.dp) else CircleShape
                                                    )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
            
            // === BACKGROUND ===
            SectionHeader(stringResource(R.string.widget_background_title))
            SettingsCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.widget_background_subtitle), fontSize = 14.sp, color = Color.Gray)
                    Spacer(Modifier.height(12.dp))
                    ColorGrid(
                        colors = backgroundColors,
                        selectedColor = backgroundColor,
                        onColorSelected = { 
                            hasUserChangedBackground = true
                            backgroundColor = it 
                        }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // === ACCENT COLOR ===
            SectionHeader(stringResource(R.string.widget_accent_title))
            SettingsCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.widget_accent_subtitle), fontSize = 14.sp, color = Color.Gray)
                    Spacer(Modifier.height(12.dp))
                    ColorGrid(
                        colors = accentColors,
                        selectedColor = filledDotColor,
                        onColorSelected = { filledDotColor = it }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // === TEXT COLOR ===
            SectionHeader(stringResource(R.string.widget_text_color_title))
            SettingsCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.widget_text_color_subtitle), fontSize = 14.sp, color = Color.Gray)
                    Spacer(Modifier.height(12.dp))
                    ColorGrid(
                        colors = accentColors,
                        selectedColor = textColor,
                        onColorSelected = { textColor = it }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // === DOT STYLE ===
            SectionHeader(stringResource(R.string.widget_style_title))
            SettingsCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.widget_dot_shape_label), fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Square option
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSquare) Color.Black else Color(0xFFE5E5EA))
                                .clickable { isSquare = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(
                                        if (isSquare) Color.White else Color.Gray,
                                        RoundedCornerShape(3.dp)
                                    )
                            )
                        }
                        // Circle option
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (!isSquare) Color.Black else Color(0xFFE5E5EA))
                                .clickable { isSquare = false },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(
                                        if (!isSquare) Color.White else Color.Gray,
                                        CircleShape
                                    )
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // === DISPLAY OPTIONS ===
            SectionHeader(stringResource(R.string.widget_display_title))
            SettingsCard {
                ToggleRow(stringResource(R.string.widget_show_year), showYear) { showYear = it }
                Divider(color = Color(0xFFE5E5EA), thickness = 0.5.dp)
                ToggleRow(stringResource(R.string.widget_show_days_left), showDaysLeft) { showDaysLeft = it }
                Divider(color = Color(0xFFE5E5EA), thickness = 0.5.dp)
                ToggleRow(stringResource(R.string.widget_show_percentage), showPercent) { showPercent = it }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // === CUSTOM LABEL ===
            SectionHeader(stringResource(R.string.widget_custom_label_title))
            SettingsCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.widget_custom_label_subtitle), fontSize = 14.sp, color = Color.Gray)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customDaysLabel,
                        onValueChange = { customDaysLabel = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(stringResource(R.string.widget_custom_label_placeholder)) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            cursorColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = {
                    scope.launch {
                        saveSettings(
                            backgroundColor = backgroundColor,
                            filledDotColor = filledDotColor,
                            emptyDotColor = emptyDotColor,
                            textColor = textColor,
                            secondaryTextColor = secondaryTextColor,
                            isSquare = isSquare,
                            showYear = showYear,
                            showDaysLeft = showDaysLeft,
                            showPercent = showPercent,
                            customDaysLabel = customDaysLabel
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(stringResource(R.string.widget_save_button), style = MaterialTheme.typography.titleMedium)
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
    
    @Composable
    fun SectionHeader(title: String) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, bottom = 8.dp)
        )
    }
    
    @Composable
    fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(content = content)
        }
    }
    
    @Composable
    fun ToggleRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCheckedChange(!checked) }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                    uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                    uncheckedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
        }
    }
    
    @Composable
    fun ColorGrid(
        colors: List<ColorPreset>,
        selectedColor: Color,
        onColorSelected: (Color) -> Unit
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            colors.chunked(6).forEach { rowColors ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowColors.forEach { preset ->
                        val isSelected = preset.color == selectedColor
                        val isTransparent = preset.color.alpha < 1f
                        
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .then(
                                    if (isTransparent) {
                                        Modifier.background(Color(0xFFE0E0E0))
                                    } else {
                                        Modifier
                                    }
                                )
                                .background(preset.color, CircleShape)
                                .then(
                                    if (isSelected) {
                                        Modifier.border(3.dp, Color(0xFF007AFF), CircleShape)
                                    } else if (preset.color == Color.White || isTransparent) {
                                        Modifier.border(1.dp, Color(0xFFD1D1D6), CircleShape)
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable { onColorSelected(preset.color) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isTransparent) {
                                // Show diagonal line for transparent
                                Canvas(modifier = Modifier.size(20.dp)) {
                                    drawLine(
                                        color = Color.Red,
                                        start = Offset(0f, size.height),
                                        end = Offset(size.width, 0f),
                                        strokeWidth = 2.dp.toPx()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private suspend fun saveSettings(
        backgroundColor: Color,
        filledDotColor: Color,
        emptyDotColor: Color,
        textColor: Color,
        secondaryTextColor: Color,
        isSquare: Boolean,
        showYear: Boolean,
        showDaysLeft: Boolean,
        showPercent: Boolean,
        customDaysLabel: String
    ) {
        val context = this
        val glanceId = GlanceAppWidgetManager(context).getGlanceIdBy(appWidgetId)
        
        updateAppWidgetState(context, glanceId) { prefs ->
            prefs[BackgroundColorKey] = colorToInt(backgroundColor)
            prefs[FilledDotColorKey] = colorToInt(filledDotColor)
            prefs[EmptyDotColorKey] = colorToInt(emptyDotColor)
            prefs[TextColorKey] = colorToInt(textColor)
            prefs[SecondaryTextColorKey] = colorToInt(secondaryTextColor)
            prefs[ShapeKey] = isSquare
            prefs[ShowYearKey] = showYear
            prefs[ShowDaysLeftKey] = showDaysLeft
            prefs[ShowPercentKey] = showPercent
            prefs[CustomDaysLabelKey] = customDaysLabel
        }
        
        DateWidget().update(context, glanceId)
        
        val resultValue = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        setResult(Activity.RESULT_OK, resultValue)
        finish()
    }
    
    private fun colorToInt(color: Color): Int {
        return android.graphics.Color.argb(
            (color.alpha * 255).toInt(),
            (color.red * 255).toInt(),
            (color.green * 255).toInt(),
            (color.blue * 255).toInt()
        )
    }

    companion object {
        val BackgroundColorKey = intPreferencesKey("background_color")
        val FilledDotColorKey = intPreferencesKey("filled_dot_color")
        val EmptyDotColorKey = intPreferencesKey("empty_dot_color")
        val TextColorKey = intPreferencesKey("text_color")
        val SecondaryTextColorKey = intPreferencesKey("secondary_text_color")
        val ShapeKey = booleanPreferencesKey("is_square")
        val ShowYearKey = booleanPreferencesKey("show_year")
        val ShowDaysLeftKey = booleanPreferencesKey("show_days_left")
        val ShowPercentKey = booleanPreferencesKey("show_percent")
        val CustomDaysLabelKey = stringPreferencesKey("custom_days_label")
    }
}
