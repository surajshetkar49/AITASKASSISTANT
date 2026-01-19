package com.example.tasksocial.features.task_panel.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tasksocial.features.task_panel.data.TaskPanelViewType
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskPanelScreen(
    onBackClick: () -> Unit = {},
    viewModel: TaskPanelViewModel = viewModel()
) {
    val uiState = viewModel.uiState.collectAsState()
    val state = uiState.value
    
    var showAddTaskBottomSheet by remember { mutableStateOf(false) }
    
    // Animation states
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
                        text = "Task Panel",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleFilterDialog() }) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Filter"
                        )
                    }
                    IconButton(onClick = { viewModel.toggleStatsDialog() }) {
                        Icon(
                            imageVector = Icons.Default.Analytics,
                            contentDescription = "Statistics"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        if (state.isLoading) {
            LoadingScreen(paddingValues)
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(paddingValues)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    // View Type Selector
                    ViewTypeSelector(
                        currentViewType = state.currentViewType,
                        onViewTypeChange = { viewModel.changeViewType(it) }
                    )
                }
                
                item {
                    // Date Navigation Header
                    DateNavigationHeader(
                        currentDate = state.selectedDate,
                        viewType = state.currentViewType,
                        onPreviousClick = {
                            when (state.currentViewType) {
                                TaskPanelViewType.DAY -> viewModel.setSelectedDate(state.selectedDate.minusDays(1))
                                TaskPanelViewType.WEEK -> viewModel.setSelectedWeek(state.selectedWeekStart.minusWeeks(1))
                                TaskPanelViewType.YEAR -> viewModel.setSelectedYear(state.selectedYear - 1)
                            }
                        },
                        onNextClick = {
                            when (state.currentViewType) {
                                TaskPanelViewType.DAY -> viewModel.setSelectedDate(state.selectedDate.plusDays(1))
                                TaskPanelViewType.WEEK -> viewModel.setSelectedWeek(state.selectedWeekStart.plusWeeks(1))
                                TaskPanelViewType.YEAR -> viewModel.setSelectedYear(state.selectedYear + 1)
                            }
                        },
                        onDateClick = { viewModel.toggleDatePicker() }
                    )
                }
                
                item {
                    // Task Summary
                    TaskSummaryCard(
                        summary = state.currentSummary,
                        period = state.currentViewType.displayName
                    )
                }
                
                item {
                    // Category Breakdown
                    if (state.currentSummary.categoryBreakdown.isNotEmpty()) {
                        CategoryBreakdownCard(
                            categoryBreakdown = state.currentSummary.categoryBreakdown
                        )
                    }
                }
                
                
                // View-specific content
                when (state.currentViewType) {
                    TaskPanelViewType.DAY -> {
                        item {
                            DayViewContent(
                                state = state,
                                onTaskClick = { viewModel.selectTask(it) },
                                onToggleCompletion = { viewModel.toggleTaskCompletion(it) },
                                onAddTaskClick = { showAddTaskBottomSheet = true }
                            )
                        }
                    }
                    TaskPanelViewType.WEEK -> {
                        item {
                            WeekViewContent(
                                state = state,
                                onTaskClick = { viewModel.selectTask(it) },
                                onToggleCompletion = { viewModel.toggleTaskCompletion(it) },
                                onAddTaskClick = { showAddTaskBottomSheet = true }
                            )
                        }
                    }
                    TaskPanelViewType.YEAR -> {
                        item {
                            YearViewContent(
                                state = state,
                                onTaskClick = { viewModel.selectTask(it) },
                                onToggleCompletion = { viewModel.toggleTaskCompletion(it) },
                                onAddTaskClick = { showAddTaskBottomSheet = true }
                            )
                        }
                    }
                }
            }
        }
        
        // Dialogs and overlays
        if (state.showFilterDialog) {
            FilterDialog(
                filter = state.filter,
                onDismiss = { viewModel.toggleFilterDialog() },
                onFilterChange = { viewModel.updateFilter(it) }
            )
        }
        
        if (state.showStatsDialog && state.analytics != null) {
            StatsDialog(
                analytics = state.analytics,
                onDismiss = { viewModel.toggleStatsDialog() }
            )
        }
        
        if (state.showTaskDetails && state.selectedTask != null) {
            TaskDetailsDialog(
                task = state.selectedTask,
                onDismiss = { viewModel.closeTaskDetails() },
                onToggleCompletion = { viewModel.toggleTaskCompletion(it) }
            )
        }
        
        if (state.showDatePicker) {
            DatePickerDialog(
                currentDate = state.selectedDate,
                onDateSelected = { 
                    viewModel.setSelectedDate(it)
                    viewModel.toggleDatePicker()
                },
                onDismiss = { viewModel.toggleDatePicker() }
            )
        }
        
        if (showAddTaskBottomSheet) {
            AddTaskBottomSheet(
                isVisible = true,
                onDismiss = { showAddTaskBottomSheet = false },
                onSaveTask = { title, description, category, priority, dueDate, duration ->
                    viewModel.addNewTask(
                        title = title,
                        description = description,
                        category = category,
                        priority = priority,
                        dueDate = dueDate,
                        estimatedDuration = duration
                    )
                    showAddTaskBottomSheet = false // Close the bottom sheet after saving
                }
            )
        }
    }
}

@Composable
private fun LoadingScreen(paddingValues: PaddingValues) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(paddingValues),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Loading tasks...",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(placeholder) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search"
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Clear"
                    )
                }
            }
        },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        singleLine = true
    )
}

@Composable
private fun DayViewContent(
    state: TaskPanelUiState,
    onTaskClick: (com.example.tasksocial.features.calendar.data.CalendarTask) -> Unit,
    onToggleCompletion: (String) -> Unit,
    onAddTaskClick: () -> Unit
) {
    if (state.filteredTasks.isEmpty()) {
        EmptyTasksMessage(
            viewType = TaskPanelViewType.DAY,
            onAddTaskClick = onAddTaskClick
        )
    } else {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Tasks (${state.filteredTasks.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            
            state.filteredTasks.forEach { task ->
                TaskListItem(
                    task = task,
                    onTaskClick = onTaskClick,
                    onToggleCompletion = onToggleCompletion
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            AddTaskButton(
                onAddTaskClick = onAddTaskClick,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun WeekViewContent(
    state: TaskPanelUiState,
    onTaskClick: (com.example.tasksocial.features.calendar.data.CalendarTask) -> Unit,
    onToggleCompletion: (String) -> Unit,
    onAddTaskClick: () -> Unit
) {
    val weekData = state.weekTaskData
    
    if (weekData != null) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Weekly Tasks",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            
            weekData.dailyData.forEach { dayData ->
                if (dayData.tasks.isNotEmpty()) {
                    WeekDayCard(
                        dayData = dayData,
                        onTaskClick = onTaskClick,
                        onToggleCompletion = onToggleCompletion
                    )
                }
            }
            
            if (state.filteredTasks.isEmpty()) {
                EmptyTasksMessage(
                    viewType = TaskPanelViewType.WEEK,
                    onAddTaskClick = onAddTaskClick
                )
            } else {
                Spacer(modifier = Modifier.height(16.dp))
                
                AddTaskButton(
                    onAddTaskClick = onAddTaskClick,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun YearViewContent(
    state: TaskPanelUiState,
    onTaskClick: (com.example.tasksocial.features.calendar.data.CalendarTask) -> Unit,
    onToggleCompletion: (String) -> Unit,
    onAddTaskClick: () -> Unit
) {
    val yearData = state.yearTaskData
    
    if (yearData != null) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Yearly Overview",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            
            yearData.monthlyData.forEach { monthData ->
                if (monthData.tasks.isNotEmpty()) {
                    YearMonthCard(
                        monthData = monthData,
                        onTaskClick = onTaskClick,
                        onToggleCompletion = onToggleCompletion
                    )
                }
            }
            
            if (state.filteredTasks.isEmpty()) {
                EmptyTasksMessage(
                    viewType = TaskPanelViewType.YEAR,
                    onAddTaskClick = onAddTaskClick
                )
            } else {
                Spacer(modifier = Modifier.height(16.dp))
                
                AddTaskButton(
                    onAddTaskClick = onAddTaskClick,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun WeekDayCard(
    dayData: com.example.tasksocial.features.task_panel.data.DayTaskData,
    onTaskClick: (com.example.tasksocial.features.calendar.data.CalendarTask) -> Unit,
    onToggleCompletion: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dayData.date.format(java.time.format.DateTimeFormatter.ofPattern("EEEE, MMM dd")),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Text(
                    text = "${dayData.summary.completedTasks}/${dayData.summary.totalTasks}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            dayData.tasks.take(3).forEach { task ->
                TaskListItem(
                    task = task,
                    onTaskClick = onTaskClick,
                    onToggleCompletion = onToggleCompletion,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
            
            if (dayData.tasks.size > 3) {
                Text(
                    text = "... and ${dayData.tasks.size - 3} more tasks",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun YearMonthCard(
    monthData: com.example.tasksocial.features.task_panel.data.MonthTaskData,
    onTaskClick: (com.example.tasksocial.features.calendar.data.CalendarTask) -> Unit,
    onToggleCompletion: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = monthData.monthName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Text(
                    text = "${monthData.summary.completedTasks}/${monthData.summary.totalTasks}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Progress bar for the month
            LinearProgressIndicator(
                progress = monthData.summary.completionRate,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Category breakdown for the month
            if (monthData.summary.categoryBreakdown.isNotEmpty()) {
                CategoryBreakdownCard(
                    categoryBreakdown = monthData.summary.categoryBreakdown
                )
            }
        }
    }
}
