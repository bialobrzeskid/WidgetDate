package com.example.widgetdate.ui

import android.media.MediaPlayer
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import com.example.widgetdate.R
import com.example.widgetdate.data.DailyEntry
import com.example.widgetdate.data.Habit
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MainScreen(viewModel: MainViewModel, onSettingsClick: () -> Unit) {
    val context = LocalContext.current
    val yearProgress by viewModel.yearProgress.collectAsState()
    val todayMood by viewModel.todayMood.collectAsState()
    val todayEffort by viewModel.todayEffort.collectAsState()
    val todayNote by viewModel.todayNote.collectAsState()
    val todayCompletedHabits by viewModel.todayCompletedHabits.collectAsState()
    val isSaved by viewModel.isSaved.collectAsState()
    val currentYearEntries by viewModel.currentYearEntries.collectAsState()
    val streakCount by viewModel.streakCount.collectAsState()
    val useColoredGrid by viewModel.useColoredGrid.collectAsState()
    val activeHabits by viewModel.activeHabits.collectAsState()
    val allHabitsMap by viewModel.allHabitsMap.collectAsState()
    
    // State for selected entry (popup)
    var selectedDate by remember { mutableStateOf<String?>(null) }
    
    val selectedEntry = remember(selectedDate, currentYearEntries) {
        if (selectedDate != null) {
            currentYearEntries.find { it.date == selectedDate }
        } else null
    }
    
    // Control visibility of the input form
    var showInputForm by remember { mutableStateOf(false) }
    
    // Auto-hide input form if today is saved
    LaunchedEffect(isSaved) {
        if (isSaved) {
            showInputForm = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.daily_reflection_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Serif
                        )
                        Text(
                            text = DailyEntry.today(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    if (streakCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$streakCount ${stringResource(R.string.streak_days_suffix)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.settings_desc)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Header Spacer
            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            // Month Mood Grid - Show this prominently at the TOP
            item {
                MoodYearGrid(
                    entries = currentYearEntries, 
                    daysLeft = yearProgress.daysLeft,
                    useColoredGrid = useColoredGrid,
                    onEntryClick = { entry -> selectedDate = entry.date }
                )
            }
            
            // Daily reflection section - Below grid
            item {
                AnimatedVisibility(
                    visible = !isSaved || showInputForm,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    DailyReflectionCard(
                        effort = todayEffort,
                        note = todayNote,
                        activeHabits = activeHabits,
                        completedHabitIds = todayCompletedHabits,
                        isSaved = isSaved,
                        onEffortChange = viewModel::updateEffort,
                        onNoteChange = viewModel::updateNote,
                        onToggleHabit = viewModel::toggleHabit,
                        onSave = {
                            viewModel.saveEntry()
                            showInputForm = false
                            // Play success sound
                            try {
                                MediaPlayer.create(context, R.raw.success)?.apply {
                                    setOnCompletionListener { release() }
                                    start()
                                }
                            } catch (e: Exception) {
                                // Ignore sound errors
                            }
                        }
                    )
                }
                
                AnimatedVisibility(
                    visible = isSaved && !showInputForm,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    TodaySummaryCard(
                        entry = DailyEntry(
                            date = DailyEntry.today(),
                            mood = todayMood,
                            effortPercent = todayEffort,
                            note = todayNote,
                            completedHabitIds = todayCompletedHabits.joinToString(",")
                        ),
                        allHabitsMap = allHabitsMap,
                        onEdit = { showInputForm = true }
                    )
                }
            }
            
            // Bottom spacing
            item {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
        
        // Detail Dialog
        if (selectedDate != null) {
            EntryDetailDialog(
                date = selectedDate!!,
                entry = selectedEntry,
                allHabitsMap = allHabitsMap,
                onDismiss = { selectedDate = null },
                onPrevious = {
                    try {
                        val prev = LocalDate.parse(selectedDate).minusDays(1)
                        selectedDate = prev.toString()
                    } catch (e: Exception) { /* ignore */ }
                },
                onNext = {
                    try {
                        val next = LocalDate.parse(selectedDate).plusDays(1)
                        selectedDate = next.toString()
                    } catch (e: Exception) { /* ignore */ }
                }
            )
        }
    }
}

@Composable
fun MoodYearGrid(
    entries: List<DailyEntry>, 
    daysLeft: Int,
    useColoredGrid: Boolean,
    onEntryClick: (DailyEntry) -> Unit
) {
    val today = LocalDate.now()
    val year = today.year
    val totalDays = today.lengthOfYear()
    val dayOfYear = today.dayOfYear
    
    // Map of dayOfYear (int) to entry
    val entryMap = remember(entries) {
        entries.associateBy { LocalDate.parse(it.date).dayOfYear }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$year ${stringResource(R.string.year_overview_suffix)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "$daysLeft ${stringResource(R.string.days_left_suffix)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Custom Canvas Grid with Touch Detection
            val columns = 20
            val rows = (totalDays + columns - 1) / columns
            val dotSpacing = 4.dp
            
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth()
            ) {
                val availableWidth = maxWidth
                // Calculate item size
                val itemSize = (availableWidth - (dotSpacing * (columns - 1))) / columns
                val gridHeight = (itemSize * rows) + (dotSpacing * (rows - 1))
                
                val baseColor = MaterialTheme.colorScheme.onSurface
                val emptyColor = MaterialTheme.colorScheme.surfaceVariant

                Canvas(
                    modifier = Modifier
                        .size(availableWidth, gridHeight)
                        .pointerInput(entries) {
                            detectTapGestures { offset ->
                                val itemSizePx = itemSize.toPx()
                                val spacingPx = dotSpacing.toPx()
                                val totalCellSize = itemSizePx + spacingPx
                                
                                val col = (offset.x / totalCellSize).toInt()
                                val row = (offset.y / totalCellSize).toInt()
                                
                                if (col in 0 until columns && row in 0 until rows) {
                                    val index = (row * columns) + col + 1
                                    if (index <= totalDays) {
                                        val entry = entryMap[index]
                                        if (entry != null) {
                                            onEntryClick(entry)
                                        }
                                    }
                                }
                            }
                        }
                ) {
                    val dotSizePx = itemSize.toPx()
                    val spacingPx = dotSpacing.toPx()
                    val cornerRadius = 4.dp.toPx()
                    
                    for (i in 1..totalDays) {
                        val row = (i - 1) / columns
                        val col = (i - 1) % columns
                        
                        val x = col * (dotSizePx + spacingPx)
                        val y = row * (dotSizePx + spacingPx)
                        
                        val entry = entryMap[i]
                        val isToday = i == dayOfYear
                        
                        // Color logic
                        val color = if (useColoredGrid) {
                            when (entry?.mood) {
                                1 -> Color(0xFFFF5252) // Red
                                2 -> Color(0xFFFF9800) // Orange
                                3 -> Color(0xFFFFEB3B) // Yellow
                                4 -> Color(0xFF8BC34A) // Light Green
                                5 -> Color(0xFF4CAF50) // Green
                                else -> emptyColor
                            }
                        } else {
                            when (entry?.mood) {
                                1 -> baseColor.copy(alpha = 0.2f)
                                2 -> baseColor.copy(alpha = 0.4f)
                                3 -> baseColor.copy(alpha = 0.6f)
                                4 -> baseColor.copy(alpha = 0.8f)
                                5 -> baseColor.copy(alpha = 1.0f)
                                else -> emptyColor
                            }
                        }
                        
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(x, y),
                            size = Size(dotSizePx, dotSizePx),
                            cornerRadius = CornerRadius(cornerRadius)
                        )
                        
                        // Highlight today
                        if (isToday && entry == null) {
                            drawRoundRect(
                                color = baseColor,
                                topLeft = Offset(x, y),
                                size = Size(dotSizePx, dotSizePx),
                                cornerRadius = CornerRadius(cornerRadius),
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(stringResource(R.string.tap_to_view_details), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EntryDetailDialog(
    date: String,
    entry: DailyEntry?,
    allHabitsMap: Map<Long, String>,
    onDismiss: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth()
            ) {
                // Header with navigation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onPrevious,
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Previous Day",
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = try {
                                LocalDate.parse(date).format(DateTimeFormatter.ofPattern("MMM d"))
                            } catch (e: Exception) { date },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = try {
                                LocalDate.parse(date).format(DateTimeFormatter.ofPattern("yyyy"))
                            } catch (e: Exception) { "" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    IconButton(
                        onClick = onNext,
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Next Day",
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                if (entry != null) {
                    // Productivity Score
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${entry.effortPercent}%",
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.productivity_label).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 1.sp
                        )
                    }

                     Spacer(modifier = Modifier.height(32.dp))
                     
                     // Habits
                    if (entry.completedHabitIds.isNotBlank()) {
                         val completedIds = entry.completedHabitIds.split(",").mapNotNull { it.toLongOrNull() }
                         
                         FlowRow(
                             modifier = Modifier.fillMaxWidth(),
                             horizontalArrangement = Arrangement.Center,
                             verticalArrangement = Arrangement.spacedBy(8.dp)
                         ) {
                             completedIds.forEach { id ->
                                 val name = allHabitsMap[id] ?: "Unknown Habit"
                                 Surface(
                                     shape = RoundedCornerShape(16.dp),
                                     color = MaterialTheme.colorScheme.secondaryContainer,
                                     modifier = Modifier.padding(horizontal = 4.dp)
                                 ) {
                                     Row(
                                         modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                         verticalAlignment = Alignment.CenterVertically
                                     ) {
                                         Icon(
                                             Icons.Default.Check, 
                                             contentDescription = null,
                                             modifier = Modifier.size(16.dp),
                                             tint = MaterialTheme.colorScheme.onSecondaryContainer
                                         )
                                         Spacer(modifier = Modifier.width(8.dp))
                                         Text(
                                             text = name,
                                             style = MaterialTheme.typography.labelLarge,
                                             color = MaterialTheme.colorScheme.onSecondaryContainer, maxLines = 1, overflow = TextOverflow.Ellipsis
                                         )
                                     }
                                 }
                             }
                         }
                    } else {
                         Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                             Text(
                                 text = "No habits completed",
                                 style = MaterialTheme.typography.bodyMedium,
                                 color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                 fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                             )
                         }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // Notes
                    if (entry.note.isNotBlank()) {
                         Column(modifier = Modifier.fillMaxWidth()) {
                             Text(
                                 text = stringResource(R.string.notes_label),
                                 style = MaterialTheme.typography.titleSmall,
                                 color = MaterialTheme.colorScheme.primary
                             )
                             Spacer(modifier = Modifier.height(8.dp))
                             Text(
                                 text = entry.note,
                                 style = MaterialTheme.typography.bodyLarge,
                                 color = MaterialTheme.colorScheme.onSurface
                             )
                         }
                    }
                } else {
                    // Empty State
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "No entry for this day",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(stringResource(R.string.close_button))
                }
            }
        }
    }
}

@Composable
fun HabitStatusItem(label: String, isCompleted: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (isCompleted) Icons.Default.Check else Icons.Default.Close,
            contentDescription = null,
            tint = if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isCompleted) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            textDecoration = if (!isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DailyReflectionCard(
    effort: Int,
    note: String,
    activeHabits: List<Habit>,
    completedHabitIds: Set<Long>,
    isSaved: Boolean,
    onEffortChange: (Int) -> Unit,
    onNoteChange: (String) -> Unit,
    onToggleHabit: (Long) -> Unit,
    onSave: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            // Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.daily_check_in_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Effort slider
            Text(
                text = stringResource(R.string.effort_question),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            EffortSlider(effort = effort, onEffortChange = onEffortChange)
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Habits Chips (Dynamic)
            if (activeHabits.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    activeHabits.forEach { habit ->
                        val selected = completedHabitIds.contains(habit.id)
                        FilterChip(
                            selected = selected,
                            onClick = { onToggleHabit(habit.id) },
                            label = { 
                                Text(
                                    habit.name,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                ) 
                            },
                            leadingIcon = if (selected) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
            
            // Note field
            Text(
                text = stringResource(R.string.notes_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            OutlinedTextField(
                value = note,
                onValueChange = onNoteChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp),
                placeholder = { 
                    Text(
                        stringResource(R.string.notes_placeholder),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    ) 
                },
                shape = RoundedCornerShape(16.dp),
                textStyle = MaterialTheme.typography.bodyMedium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Save button
            Button(
                onClick = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSaved) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    contentColor = if (isSaved) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = if (isSaved) stringResource(R.string.update_entry_button) else stringResource(R.string.save_entry_button),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
fun EffortSlider(effort: Int, onEffortChange: (Int) -> Unit) {
    val haptic = LocalHapticFeedback.current
    var lastHapticValue by remember { mutableIntStateOf(effort) }
    
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = "$effort%",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Slider(
            value = effort.toFloat(),
            onValueChange = { newValue ->
                val newIntValue = newValue.toInt()
                // Trigger haptic feedback every 5% change
                if ((newIntValue / 5) != (lastHapticValue / 5)) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    lastHapticValue = newIntValue
                }
                onEffortChange(newIntValue)
            },
            valueRange = 0f..100f,
            modifier = Modifier.fillMaxWidth(),
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.onSurface,
                activeTrackColor = MaterialTheme.colorScheme.onSurface,
                inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant,
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent
            )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TodaySummaryCard(entry: DailyEntry, allHabitsMap: Map<Long, String>, onEdit: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface)
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.entry_saved_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${entry.effortPercent}% ${stringResource(R.string.productivity_label)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                )
                
                // Show completed habits
                if (entry.completedHabitIds.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    val completedIds = entry.completedHabitIds.split(",").mapNotNull { it.toLongOrNull() }
                    
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        completedIds.forEach { id ->
                            val name = allHabitsMap[id] ?: return@forEach
                            Text(
                                text = "✓ $name",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
            
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.edit_entry_desc))
            }
        }
    }
}
