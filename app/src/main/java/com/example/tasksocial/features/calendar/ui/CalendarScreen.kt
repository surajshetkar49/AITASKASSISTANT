package com.example.tasksocial.features.calendar.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.tasksocial.features.calendar.data.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onBackClick: () -> Unit = {},
    viewModel: CalendarViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            // Top bar with back button and Calendar header aligned
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Calendar",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Compact View selector right below header
            CalendarViewSelector(
                uiState = uiState,
                onViewTypeChange = { viewModel.onEvent(CalendarUiEvent.ChangeViewType(it)) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
            
            
            // AI Task Management Banner
            AITaskManagementBanner(
                modifier = Modifier.padding(16.dp)
            )
            
            // Calendar Navigation - moved down with spacing
            Spacer(modifier = Modifier.height(8.dp))
            CalendarNavigation(
                uiState = uiState,
                onPreviousClick = { viewModel.onEvent(CalendarUiEvent.NavigateToPrevious) },
                onNextClick = { viewModel.onEvent(CalendarUiEvent.NavigateToNext) }
            )
            
            // Calendar Content
            when (uiState.currentViewType) {
                CalendarViewType.MONTHLY -> MonthlyCalendarView(
                    uiState = uiState,
                    onDateClick = { viewModel.onEvent(CalendarUiEvent.ShowDateDetailsDialog(it)) }
                )
                CalendarViewType.WEEKLY -> WeeklyCalendarView(
                    uiState = uiState,
                    onDateClick = { viewModel.onEvent(CalendarUiEvent.ShowDateDetailsDialog(it)) }
                )
                CalendarViewType.DAILY -> DailyCalendarView(
                    uiState = uiState,
                    onTaskClick = { viewModel.onEvent(CalendarUiEvent.ShowTaskDetails(it)) },
                    onCompleteTask = { viewModel.onEvent(CalendarUiEvent.CompleteTask(it)) }
                )
            }
            
            // Productivity Stats
            if (uiState.showProductivityHeatmap) {
                ProductivityHeatmap(
                    productivityData = uiState.productivityData,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
        
        // Dialogs and Modals
        if (uiState.showDateDetailsDialog) {
            DateDetailsDialog(
                selectedDate = uiState.selectedDate,
                tasks = uiState.tasksForSelectedDate,
                events = uiState.eventsForSelectedDate,
                onCompleteTask = { viewModel.onEvent(CalendarUiEvent.CompleteTask(it)) },
                onDismiss = { viewModel.onEvent(CalendarUiEvent.HideDateDetailsDialog) }
            )
        }
        
        if (uiState.showTaskDetailsDialog && uiState.selectedTask != null) {
            AITaskDetailsDialog(
                task = uiState.selectedTask!!,
                onDismiss = { viewModel.onEvent(CalendarUiEvent.HideTaskDetailsDialog) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalendarViewSelector(
    uiState: CalendarUiState,
    onViewTypeChange: (CalendarViewType) -> Unit,
    modifier: Modifier = Modifier
) {
    // Compact view selector with minimal width
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "View:",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 8.dp)
        )
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CalendarViewType.values().forEach { viewType ->
                FilterChip(
                    onClick = { onViewTypeChange(viewType) },
                    label = { 
                        Text(
                            text = when(viewType) {
                                CalendarViewType.MONTHLY -> "Month"
                                CalendarViewType.WEEKLY -> "Week"
                                CalendarViewType.DAILY -> "Day"
                            },
                            fontSize = 11.sp
                        )
                    },
                    selected = uiState.currentViewType == viewType
                )
            }
        }
    }
}

@Composable
private fun CalendarActionButtons(
    uiState: CalendarUiState,
    onTodayClick: () -> Unit,
    onFiltersClick: () -> Unit,
    onInsightsClick: () -> Unit,
    onAIAgendaClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Action Buttons Row with responsive layout
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    OutlinedButton(
                        onClick = onTodayClick,
                        modifier = Modifier.widthIn(min = 80.dp)
                    ) {
                        Icon(
                            Icons.Default.Today, 
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Today", fontSize = 11.sp)
                    }
                }
                
                item {
                    OutlinedButton(
                        onClick = onFiltersClick,
                        modifier = Modifier.widthIn(min = 80.dp)
                    ) {
                        Icon(
                            Icons.Default.FilterList, 
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Filter", fontSize = 11.sp)
                    }
                }
                
                item {
                    OutlinedButton(
                        onClick = onInsightsClick,
                        modifier = Modifier.widthIn(min = 90.dp)
                    ) {
                        Icon(
                            Icons.Default.Analytics, 
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Insights", fontSize = 11.sp)
                    }
                }
                
                item {
                    Button(
                        onClick = onAIAgendaClick,
                        modifier = Modifier.widthIn(min = 70.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome, 
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("AI", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun AITaskManagementBanner(
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = "AI Assistant",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "AI Task Assistant",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Tasks are automatically managed by AI. You can only create events and appointments.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun CalendarNavigation(
    uiState: CalendarUiState,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPreviousClick) {
            Icon(Icons.Default.ChevronLeft, contentDescription = "Previous")
        }
        
        Text(
            text = when (uiState.currentViewType) {
                CalendarViewType.MONTHLY -> uiState.currentMonth.format(
                    DateTimeFormatter.ofPattern("MMMM yyyy")
                )
                CalendarViewType.WEEKLY -> "Week of ${uiState.currentWeekStart.format(
                    DateTimeFormatter.ofPattern("MMM dd")
                )}"
                CalendarViewType.DAILY -> uiState.selectedDate.format(
                    DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy")
                )
            },
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        
        IconButton(onClick = onNextClick) {
            Icon(Icons.Default.ChevronRight, contentDescription = "Next")
        }
    }
}

@Composable
private fun MonthlyCalendarView(
    uiState: CalendarUiState,
    onDateClick: (LocalDate) -> Unit
) {
    LazyColumn {
        // Days of week header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { day ->
                    Text(
                        text = day,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        
        // Calendar grid
        val monthStart = uiState.currentMonth.atDay(1)
        val monthEnd = uiState.currentMonth.atEndOfMonth()
        val startDate = monthStart.minusDays(monthStart.dayOfWeek.value % 7L)
        
        items((0..5).toList()) { week ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                repeat(7) { dayOfWeek ->
                    val date = startDate.plusDays((week * 7 + dayOfWeek).toLong())
                    CalendarDayCell(
                        date = date,
                        isCurrentMonth = date.month == uiState.currentMonth.month,
                        isToday = date == LocalDate.now(),
                        isSelected = date == uiState.selectedDate,
                        taskCount = uiState.tasks.count { it.dueDate == date },
                        productivityScore = uiState.productivityData[date]?.productivityScore ?: 0f,
                        hasOverdueTasks = uiState.tasks.any { 
                            it.dueDate == date && it.status == TaskStatus.OVERDUE 
                        },
                        onClick = { onDateClick(date) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    date: LocalDate,
    isCurrentMonth: Boolean,
    isToday: Boolean,
    isSelected: Boolean,
    taskCount: Int,
    productivityScore: Float,
    hasOverdueTasks: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(
                when {
                    isSelected -> MaterialTheme.colorScheme.primary
                    isToday -> MaterialTheme.colorScheme.primaryContainer
                    else -> Color.Transparent
                }
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                color = when {
                    !isCurrentMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    isSelected -> MaterialTheme.colorScheme.onPrimary
                    isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                    else -> MaterialTheme.colorScheme.onSurface
                },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
            )
            
            // Task indicators
            Row {
                if (taskCount > 0) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(
                                if (hasOverdueTasks) Color.Red 
                                else MaterialTheme.colorScheme.secondary
                            )
                    )
                }
                
                if (productivityScore > 0.7f) {
                    Spacer(modifier = Modifier.width(2.dp))
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(Color.Green)
                    )
                }
            }
        }
    }
}
