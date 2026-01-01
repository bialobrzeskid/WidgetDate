package com.example.widgetdate.ui

import android.app.TimePickerDialog
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import com.example.widgetdate.NotificationHelper
import com.example.widgetdate.R
import com.example.widgetdate.data.Habit
import com.example.widgetdate.data.ThemeMode
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val context = LocalContext.current
    val notificationHelper = remember { NotificationHelper(context) }
    val useColoredGrid by viewModel.useColoredGrid.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val activeHabits by viewModel.activeHabits.collectAsState()
    
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showHabitsDialog by remember { mutableStateOf(false) }

    // Get current language from AppCompatDelegate
    val currentLocale = AppCompatDelegate.getApplicationLocales().get(0)
    val currentLanguage = when (currentLocale?.language) {
        "pl" -> stringResource(R.string.language_polish)
        "en" -> stringResource(R.string.language_english)
        else -> stringResource(R.string.language_system)
    }
    
    var morningEnabled by remember { mutableStateOf(notificationHelper.isMorningEnabled()) }
    var eveningEnabled by remember { mutableStateOf(notificationHelper.isEveningEnabled()) }
    
    var morningHour by remember { mutableStateOf(notificationHelper.getMorningHour()) }
    var morningMinute by remember { mutableStateOf(notificationHelper.getMorningMinute()) }
    
    var eveningHour by remember { mutableStateOf(notificationHelper.getEveningHour()) }
    var eveningMinute by remember { mutableStateOf(notificationHelper.getEveningMinute()) }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(stringResource(R.string.language_section_title)) },
            text = {
                Column {
                    LanguageOption(
                        text = stringResource(R.string.language_system),
                        onClick = {
                            AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
                            showLanguageDialog = false
                        }
                    )
                    LanguageOption(
                        text = stringResource(R.string.language_english),
                        onClick = {
                            AppCompatDelegate.setApplicationLocales(LocaleListCompat.create(Locale("en")))
                            showLanguageDialog = false
                        }
                    )
                    LanguageOption(
                        text = stringResource(R.string.language_polish),
                        onClick = {
                            AppCompatDelegate.setApplicationLocales(LocaleListCompat.create(Locale("pl")))
                            showLanguageDialog = false
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text(stringResource(R.string.close_button))
                }
            }
        )
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text(stringResource(R.string.theme_title)) },
            text = {
                Column {
                    ThemeOption(
                        text = stringResource(R.string.theme_system),
                        selected = themeMode == ThemeMode.SYSTEM,
                        onClick = {
                            viewModel.setThemeMode(ThemeMode.SYSTEM)
                            showThemeDialog = false
                        }
                    )
                    ThemeOption(
                        text = stringResource(R.string.theme_light),
                        selected = themeMode == ThemeMode.LIGHT,
                        onClick = {
                            viewModel.setThemeMode(ThemeMode.LIGHT)
                            showThemeDialog = false
                        }
                    )
                    ThemeOption(
                        text = stringResource(R.string.theme_dark),
                        selected = themeMode == ThemeMode.DARK,
                        onClick = {
                            viewModel.setThemeMode(ThemeMode.DARK)
                            showThemeDialog = false
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) {
                    Text(stringResource(R.string.close_button))
                }
            }
        )
    }

    if (showHabitsDialog) {
        ManageHabitsDialog(
            habits = activeHabits,
            onAddHabit = { viewModel.addHabit(it) },
            onDeleteHabit = { viewModel.deleteHabit(it) },
            onDismiss = { showHabitsDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.settings_back_desc))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // ============ GENERAL SECTION ============
            SettingsSectionHeader(stringResource(R.string.general_section_title))
            
            SettingsItem(
                title = stringResource(R.string.language_section_title),
                subtitle = currentLanguage,
                onClick = { showLanguageDialog = true },
                icon = { Icon(Icons.Default.Language, contentDescription = null) }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // ============ APPEARANCE SECTION ============
            SettingsSectionHeader(stringResource(R.string.appearance_section_title))

            SettingsItem(
                title = stringResource(R.string.theme_title),
                subtitle = when (themeMode) {
                    ThemeMode.SYSTEM -> stringResource(R.string.theme_system)
                    ThemeMode.LIGHT -> stringResource(R.string.theme_light)
                    ThemeMode.DARK -> stringResource(R.string.theme_dark)
                },
                onClick = { showThemeDialog = true },
                icon = { Icon(Icons.Default.BrightnessMedium, contentDescription = null) }
            )

            SettingsSwitchItem(
                title = stringResource(R.string.colored_grid_title),
                subtitle = stringResource(R.string.colored_grid_subtitle),
                checked = useColoredGrid,
                onCheckedChange = { viewModel.setUseColoredGrid(it) },
                icon = { Icon(Icons.Default.ColorLens, contentDescription = null) }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // ============ HABITS SECTION ============
            SettingsSectionHeader(stringResource(R.string.habits_section_title))

            SettingsItem(
                title = stringResource(R.string.manage_habits_title),
                subtitle = stringResource(R.string.manage_habits_subtitle),
                onClick = { showHabitsDialog = true },
                icon = { Icon(Icons.Default.List, contentDescription = null) }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // ============ NOTIFICATIONS SECTION ============
            SettingsSectionHeader(stringResource(R.string.notifications_section_title))

            NotificationSettingItem(
                title = stringResource(R.string.morning_motivation_title),
                subtitle = stringResource(R.string.morning_motivation_subtitle),
                enabled = morningEnabled,
                hour = morningHour,
                minute = morningMinute,
                onEnabledChange = {
                    morningEnabled = it
                    notificationHelper.setMorningEnabled(it)
                },
                onTimeChange = { h, m ->
                    morningHour = h
                    morningMinute = m
                    notificationHelper.setMorningTime(h, m)
                },
                context = context,
                icon = { Icon(Icons.Default.Notifications, contentDescription = null) }
            )

            NotificationSettingItem(
                title = stringResource(R.string.evening_reflection_title),
                subtitle = stringResource(R.string.evening_reflection_subtitle),
                enabled = eveningEnabled,
                hour = eveningHour,
                minute = eveningMinute,
                onEnabledChange = {
                    eveningEnabled = it
                    notificationHelper.setEveningEnabled(it)
                },
                onTimeChange = { h, m ->
                    eveningHour = h
                    eveningMinute = m
                    notificationHelper.setEveningTime(h, m)
                },
                context = context,
                icon = { Icon(Icons.Default.Notifications, contentDescription = null) }
            )
            
            // Bottom spacing for better scroll experience
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(vertical = 8.dp)
    )
    Divider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
fun SettingsSwitchItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.padding(end = 16.dp)) {
            icon()
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun SettingsItem(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.padding(end = 16.dp)) {
            icon()
        }
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ManageHabitsDialog(
    habits: List<Habit>,
    onAddHabit: (String) -> Unit,
    onDeleteHabit: (Habit) -> Unit,
    onDismiss: () -> Unit
) {
    var newHabitName by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.manage_habits_dialog_title)) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Add new habit
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = newHabitName,
                        onValueChange = { newHabitName = it },
                        label = { Text(stringResource(R.string.new_habit_label)) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    IconButton(
                        onClick = { 
                            if (newHabitName.isNotBlank()) {
                                onAddHabit(newHabitName)
                                newHabitName = ""
                            }
                        },
                        enabled = newHabitName.isNotBlank()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_habit_desc))
                    }
                }
                
                Divider()
                
                // List existing habits
                androidx.compose.foundation.lazy.LazyColumn(
                    modifier = Modifier.heightIn(max = 300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(habits.size) { index ->
                        val habit = habits[index]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(habit.name, style = MaterialTheme.typography.bodyLarge)
                            IconButton(onClick = { onDeleteHabit(habit) }) {
                                Icon(
                                    Icons.Default.Delete, 
                                    contentDescription = stringResource(R.string.delete_habit_desc),
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.close_button))
            }
        }
    )
}

@Composable
fun ThemeOption(text: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
fun LanguageOption(text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
fun NotificationSettingItem(
    title: String,
    subtitle: String,
    enabled: Boolean,
    hour: Int,
    minute: Int,
    onEnabledChange: (Boolean) -> Unit,
    onTimeChange: (Int, Int) -> Unit,
    context: Context,
    icon: @Composable () -> Unit = {}
) {
    val timeString = String.format("%02d:%02d", hour, minute)
    
    val timePickerDialog = TimePickerDialog(
        context,
        { _, h, m -> onTimeChange(h, m) },
        hour,
        minute,
        true // is24HourView
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.padding(end = 16.dp)) {
                icon()
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Switch(
                checked = enabled,
                onCheckedChange = onEnabledChange
            )
        }
        
        if (enabled) {
            Spacer(modifier = Modifier.height(12.dp))
            
            OutlinedButton(
                onClick = { timePickerDialog.show() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 40.dp)
            ) {
                Text(stringResource(R.string.time_format_label, timeString))
            }
        }
    }
}
