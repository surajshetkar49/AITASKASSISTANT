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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.tasksocial.features.task_panel.data.TaskPanelViewType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskPanelScreen(
    onBackClick: () -> Unit = {},
    initialViewType: String? = null,
    viewModel: TaskPanelViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showAddTaskBottomSheet by remember { mutableStateOf(false) }
    
    // Set initial view type if provided
    LaunchedEffect(initialViewType) {
        initialViewType?.let { viewType ->
            when (viewType) {
                "day" -> viewModel.changeViewType(TaskPanelViewType.DAY)
                "week" -> viewModel.changeViewType(TaskPanelViewType.WEEK)
                "year" -> viewModel.changeViewType(TaskPanelViewType.YEAR)
            }
        }
    }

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
                    IconButton(onClick = { /* TODO: Implement search */ }) {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Search")
                    }
                    IconButton(onClick = { viewModel.toggleFilterDialog() }) {
                        Icon(imageVector = Icons.Default.FilterList, contentDescription = "Filter")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddTaskBottomSheet = true }) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Task")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            ViewTypeSelector(
                currentViewType = uiState.currentViewType,
                onViewTypeChange = { viewModel.changeViewType(it) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            DateNavigationHeader(
                currentDate = uiState.selectedDate,
                viewType = uiState.currentViewType,
                onPreviousClick = { viewModel.navigateToPrevious() },
                onNextClick = { viewModel.navigateToNext() },
                onDateClick = { viewModel.toggleDatePicker() },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            uiState.dayTaskData?.let {
                TaskSummaryCard(
                    summary = it.summary,
                    period = "Today's"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.filteredTasks) { task ->
                    TaskListItem(
                        task = task,
                        onTaskClick = { task -> viewModel.selectTask(task) },
                        onToggleCompletion = { taskId -> viewModel.toggleTaskCompletion(taskId) }
                    )
                }
            }
        }

        if (showAddTaskBottomSheet) {
            AddTaskBottomSheet(
                isVisible = true,
                onDismiss = { showAddTaskBottomSheet = false },
                onSaveTask = {
                    title, description, category, priority, dueDate, duration ->
                        viewModel.addNewTask(title, description, category, priority, dueDate, duration)
                }
            )
        }

        if (uiState.showFilterDialog) {
            FilterDialog(
                filter = uiState.filter,
                onDismiss = { viewModel.toggleFilterDialog() },
                onFilterChange = { viewModel.updateFilter(it) }
            )
        }

        uiState.selectedTask?.let { task ->
            TaskDetailsDialog(
                task = task,
                onDismiss = { viewModel.closeTaskDetails() },
                onToggleCompletion = { viewModel.toggleTaskCompletion(task.id) }
            )
        }

        if (uiState.showDatePicker) {
            DatePickerDialog(
                currentDate = uiState.selectedDate,
                onDateSelected = { 
                    viewModel.setSelectedDate(it)
                    viewModel.toggleDatePicker() 
                },
                onDismiss = { viewModel.toggleDatePicker() }
            )
        }
    }
}
