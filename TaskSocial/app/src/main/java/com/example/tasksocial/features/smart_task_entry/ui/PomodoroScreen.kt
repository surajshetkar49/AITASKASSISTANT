package com.example.tasksocial.features.smart_task_entry.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tasksocial.ui.components.AnimatedButton
import kotlinx.coroutines.delay
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PomodoroScreen(
    onBackClick: () -> Unit = {},
    viewModel: PomodoroViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    // Animation states
    val pulseAnimation by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    
    val fadeInAnimation by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(500),
        label = "fadeIn"
    )
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Pomodoro Timer",
                        fontWeight = FontWeight.Bold
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Theme toggle
                    IconButton(onClick = { viewModel.togglePresetSelector() }) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Timer Presets"
                        )
                    }
                    IconButton(onClick = { viewModel.toggleSettings() }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(vertical = 20.dp)
        ) {
            item {
                // Mode Selection
                ModeSelectionCard(
                    currentMode = uiState.currentMode,
                    onModeChange = viewModel::setMode,
                    modifier = Modifier.scale(fadeInAnimation)
                )
            }
            
            item {
                // Main Timer Display
                TimerDisplayCard(
                    timeRemaining = uiState.timeRemaining,
                    totalTime = uiState.totalTime,
                    isRunning = uiState.isRunning,
                    currentMode = uiState.currentMode,
                    pulseScale = if (uiState.isRunning) pulseAnimation else 1f,
                    onStartPause = viewModel::toggleTimer,
                    onReset = viewModel::resetTimer,
                    modifier = Modifier.scale(fadeInAnimation)
                )
            }
            
            item {
                // Progress and Stats
                ProgressStatsCard(
                    currentCycle = uiState.currentCycle,
                    totalCycles = uiState.totalCycles,
                    completedToday = uiState.completedToday,
                    totalFocusTime = uiState.totalFocusTime,
                    currentStreak = uiState.currentStreak,
                    modifier = Modifier.scale(fadeInAnimation)
                )
            }
            
            item {
                // Current Preset Indicator
                CurrentPresetCard(uiState, viewModel)
            }
            
            item { 
                AchievementsCard(uiState.achievements) 
            }
            
            if (uiState.showSettings) item { 
                SettingsCard(uiState.settings, viewModel::updateSettings) 
            }
            
            if (uiState.showHistory) {
                item {
                    SessionHistoryCard(uiState.sessionHistory, { viewModel.toggleHistory() })
                }
            }
        }
        
        // Preset Selector Modal
        if (uiState.showPresetSelector) {
            PresetSelectorModal(
                currentPreset = uiState.settings.currentPreset,
                savedPresets = uiState.settings.savedPresets,
                onSelectPreset = viewModel::selectPreset,
                onSavePreset = viewModel::savePreset,
                onDeletePreset = viewModel::deletePreset,
                onDismiss = { viewModel.togglePresetSelector() }
            )
        }
        
        // Custom Timer Modal
        if (uiState.showCustomTimer) {
            CustomTimerModal(
                settings = uiState.settings,
                onUpdateDuration = viewModel::updateDuration,
                onSavePreset = viewModel::savePreset,
                onDismiss = { viewModel.toggleCustomTimer() }
            )
        }
    }
}

@Composable
private fun CurrentPresetCard(
    uiState: PomodoroUiState,
    viewModel: PomodoroViewModel
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Current Preset",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
                Text(
                    text = uiState.settings.currentPreset,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "${uiState.settings.focusDuration}m / ${uiState.settings.shortBreakDuration}m / ${uiState.settings.longBreakDuration}m",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }
            
            Row {
                IconButton(
                    onClick = { viewModel.toggleCustomTimer() }
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Times",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                IconButton(
                    onClick = { viewModel.togglePresetSelector() }
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = "Switch Preset",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun PresetSelectorModal(
    currentPreset: String,
    savedPresets: List<TimerPreset>,
    onSelectPreset: (TimerPreset) -> Unit,
    onSavePreset: (String, Int, Int, Int) -> Unit,
    onDeletePreset: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var showNewPresetDialog by remember { mutableStateOf(false) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Timer Presets",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(savedPresets) { preset ->
                    PresetItem(
                        preset = preset,
                        isSelected = preset.name == currentPreset,
                        onSelect = { onSelectPreset(preset) },
                        onDelete = if (preset.name != "Default") {
                            { onDeletePreset(preset.name) }
                        } else null
                    )
                }
                
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { showNewPresetDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Create New Preset")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
    
    if (showNewPresetDialog) {
        NewPresetDialog(
            onSave = { name, focus, shortBreak, longBreak ->
                onSavePreset(name, focus, shortBreak, longBreak)
                showNewPresetDialog = false
            },
            onDismiss = { showNewPresetDialog = false }
        )
    }
}

@Composable
private fun PresetItem(
    preset: TimerPreset,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDelete: (() -> Unit)?
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) 
                MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            else 
                MaterialTheme.colorScheme.surface
        ),
        border = if (isSelected) 
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = preset.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = if (isSelected) 
                        MaterialTheme.colorScheme.primary
                    else 
                        MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Focus: ${preset.focusDuration}m • Short: ${preset.shortBreakDuration}m • Long: ${preset.longBreakDuration}m",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Row {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Selected",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                
                onDelete?.let {
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = it,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomTimerModal(
    settings: PomodoroSettings,
    onUpdateDuration: (PomodoroMode, Int) -> Unit,
    onSavePreset: (String, Int, Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var focusDuration by remember { mutableStateOf(settings.focusDuration.toString()) }
    var shortBreakDuration by remember { mutableStateOf(settings.shortBreakDuration.toString()) }
    var longBreakDuration by remember { mutableStateOf(settings.longBreakDuration.toString()) }
    var showSaveDialog by remember { mutableStateOf(false) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Customize Timer",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Focus Duration
                DurationInputField(
                    label = "Focus Duration",
                    value = focusDuration,
                    onValueChange = { 
                        focusDuration = it
                        it.toIntOrNull()?.let { duration ->
                            if (duration in 1..180) {
                                onUpdateDuration(PomodoroMode.FOCUS, duration)
                            }
                        }
                    },
                    icon = Icons.Default.Psychology,
                    color = PomodoroMode.FOCUS.color
                )
                
                // Short Break Duration
                DurationInputField(
                    label = "Short Break Duration",
                    value = shortBreakDuration,
                    onValueChange = { 
                        shortBreakDuration = it
                        it.toIntOrNull()?.let { duration ->
                            if (duration in 1..60) {
                                onUpdateDuration(PomodoroMode.SHORT_BREAK, duration)
                            }
                        }
                    },
                    icon = Icons.Default.Coffee,
                    color = PomodoroMode.SHORT_BREAK.color
                )
                
                // Long Break Duration
                DurationInputField(
                    label = "Long Break Duration",
                    value = longBreakDuration,
                    onValueChange = { 
                        longBreakDuration = it
                        it.toIntOrNull()?.let { duration ->
                            if (duration in 1..120) {
                                onUpdateDuration(PomodoroMode.LONG_BREAK, duration)
                            }
                        }
                    },
                    icon = Icons.Default.Weekend,
                    color = PomodoroMode.LONG_BREAK.color
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Button(
                    onClick = { showSaveDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save as New Preset")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
    
    if (showSaveDialog) {
        NewPresetDialog(
            initialFocus = focusDuration.toIntOrNull() ?: settings.focusDuration,
            initialShortBreak = shortBreakDuration.toIntOrNull() ?: settings.shortBreakDuration,
            initialLongBreak = longBreakDuration.toIntOrNull() ?: settings.longBreakDuration,
            onSave = { name, focus, shortBreak, longBreak ->
                onSavePreset(name, focus, shortBreak, longBreak)
                showSaveDialog = false
            },
            onDismiss = { showSaveDialog = false }
        )
    }
}

@Composable
private fun DurationInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: androidx.compose.ui.graphics.Color
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color
            )
        },
        trailingIcon = {
            Text(
                text = "min",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = color,
            focusedLabelColor = color
        )
    )
}

@Composable
private fun NewPresetDialog(
    initialFocus: Int = 25,
    initialShortBreak: Int = 5,
    initialLongBreak: Int = 15,
    onSave: (String, Int, Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var presetName by remember { mutableStateOf("") }
    var focusDuration by remember { mutableStateOf(initialFocus.toString()) }
    var shortBreakDuration by remember { mutableStateOf(initialShortBreak.toString()) }
    var longBreakDuration by remember { mutableStateOf(initialLongBreak.toString()) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create New Preset") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = presetName,
                    onValueChange = { presetName = it },
                    label = { Text("Preset Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = focusDuration,
                    onValueChange = { focusDuration = it },
                    label = { Text("Focus Duration (min)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = shortBreakDuration,
                    onValueChange = { shortBreakDuration = it },
                    label = { Text("Short Break (min)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = longBreakDuration,
                    onValueChange = { longBreakDuration = it },
                    label = { Text("Long Break (min)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val focus = focusDuration.toIntOrNull() ?: initialFocus
                    val shortBreak = shortBreakDuration.toIntOrNull() ?: initialShortBreak
                    val longBreak = longBreakDuration.toIntOrNull() ?: initialLongBreak
                    
                    if (presetName.isNotBlank()) {
                        onSave(presetName, focus, shortBreak, longBreak)
                    }
                },
                enabled = presetName.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ModeSelectionCard(
    currentMode: PomodoroMode,
    onModeChange: (PomodoroMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Timer Mode",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PomodoroMode.values().forEach { mode ->
                    ModeButton(
                        mode = mode,
                        isSelected = currentMode == mode,
                        onClick = { onModeChange(mode) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeButton(
    mode: PomodoroMode,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    
    val contentColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    
    AnimatedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = contentColor
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = when (mode) {
                    PomodoroMode.FOCUS -> Icons.Default.Psychology
                    PomodoroMode.SHORT_BREAK -> Icons.Default.Coffee
                    PomodoroMode.LONG_BREAK -> Icons.Default.SelfImprovement
                },
                contentDescription = mode.displayName,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = mode.displayName,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun TimerDisplayCard(
    timeRemaining: Long,
    totalTime: Long,
    isRunning: Boolean,
    currentMode: PomodoroMode,
    pulseScale: Float,
    onStartPause: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Current mode indicator
            Text(
                text = currentMode.displayName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 24.dp)
            )
            
            // Circular progress timer
            Box(
                modifier = Modifier
                    .size(280.dp)
                    .scale(pulseScale),
                contentAlignment = Alignment.Center
            ) {
                val progress = if (totalTime > 0) {
                    (totalTime - timeRemaining).toFloat() / totalTime.toFloat()
                } else 0f
                
                CircularProgressIndicator(
                    progress = progress,
                    modifier = Modifier.size(280.dp),
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 8.dp,
                    strokeCap = StrokeCap.Round
                )
                
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = formatTime(timeRemaining),
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 48.sp
                    )
                    
                    Text(
                        text = if (isRunning) "Focus Time" else "Paused",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Control buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AnimatedButton(
                    onClick = onStartPause,
                    modifier = Modifier
                        .weight(2f)
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isRunning) "Pause" else "Start",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isRunning) "Pause" else "Start",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                
                AnimatedButton(
                    onClick = onReset,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Reset",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Reset",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgressStatsCard(
    currentCycle: Int,
    totalCycles: Int,
    completedToday: Int,
    totalFocusTime: Long,
    currentStreak: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Today's Progress",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Text(
                    text = "Cycle $currentCycle/$totalCycles",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Progress bar
            LinearProgressIndicator(
                progress = if (totalCycles > 0) currentCycle.toFloat() / totalCycles.toFloat() else 0f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Stats grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StatItem(
                    title = "Completed",
                    value = "$completedToday",
                    icon = Icons.Default.CheckCircle,
                    modifier = Modifier.weight(1f)
                )
                
                StatItem(
                    title = "Focus Time",
                    value = formatFocusTime(totalFocusTime),
                    icon = Icons.Default.Timer,
                    modifier = Modifier.weight(1f)
                )
                
                StatItem(
                    title = "Streak",
                    value = "$currentStreak days",
                    icon = Icons.Default.Whatshot,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StatItem(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AchievementsCard(
    achievements: List<Achievement>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Achievements",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(achievements) { achievement ->
                    AchievementBadge(achievement = achievement)
                }
            }
        }
    }
}

@Composable
private fun AchievementBadge(
    achievement: Achievement,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.size(80.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (achievement.isUnlocked) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = achievement.icon,
                contentDescription = achievement.title,
                tint = if (achievement.isUnlocked) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                },
                modifier = Modifier.size(24.dp)
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = achievement.title,
                style = MaterialTheme.typography.labelSmall,
                color = if (achievement.isUnlocked) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                },
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun SettingsCard(
    settings: PomodoroSettings,
    onSettingsChange: (PomodoroSettings) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            // Duration settings
            Text(
                text = "Timer Durations",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            DurationSetting(
                label = "Focus Time",
                value = settings.focusDuration,
                onValueChange = { onSettingsChange(settings.copy(focusDuration = it)) }
            )
            
            DurationSetting(
                label = "Short Break",
                value = settings.shortBreakDuration,
                onValueChange = { onSettingsChange(settings.copy(shortBreakDuration = it)) }
            )
            
            DurationSetting(
                label = "Long Break",
                value = settings.longBreakDuration,
                onValueChange = { onSettingsChange(settings.copy(longBreakDuration = it)) }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Notification settings
            Text(
                text = "Notifications",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            SettingSwitch(
                label = "Sound Notifications",
                checked = settings.soundEnabled,
                onCheckedChange = { onSettingsChange(settings.copy(soundEnabled = it)) }
            )
            
            SettingSwitch(
                label = "Desktop Notifications",
                checked = settings.notificationsEnabled,
                onCheckedChange = { onSettingsChange(settings.copy(notificationsEnabled = it)) }
            )
            
            SettingSwitch(
                label = "Auto-start Next Session",
                checked = settings.autoStartNext,
                onCheckedChange = { onSettingsChange(settings.copy(autoStartNext = it)) }
            )
        }
    }
}

@Composable
private fun DurationSetting(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = { if (value > 5) onValueChange(value - 5) },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    Icons.Default.Remove,
                    contentDescription = "Decrease",
                    modifier = Modifier.size(16.dp)
                )
            }
            
            Text(
                text = "${value}m",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.width(40.dp),
                textAlign = TextAlign.Center
            )
            
            IconButton(
                onClick = { if (value < 60) onValueChange(value + 5) },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Increase",
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun SettingSwitch(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun SessionHistoryCard(
    sessions: List<PomodoroSession>,
    onToggleHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Session History",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                TextButton(onClick = onToggleHistory) {
                    Text("Hide")
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            sessions.take(5).forEach { session ->
                SessionHistoryItem(session = session)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun SessionHistoryItem(
    session: PomodoroSession,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = when (session.mode) {
                    PomodoroMode.FOCUS -> Icons.Default.Psychology
                    PomodoroMode.SHORT_BREAK -> Icons.Default.Coffee
                    PomodoroMode.LONG_BREAK -> Icons.Default.SelfImprovement
                },
                contentDescription = session.mode.displayName,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Text(
                text = session.mode.displayName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        
        Text(
            text = session.completedAt.format(DateTimeFormatter.ofPattern("HH:mm")),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// Helper functions removed - using formatTime from PomodoroTimerScreen.kt

private fun formatFocusTime(timeInMillis: Long): String {
    val totalMinutes = timeInMillis / (1000 * 60)
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
}

