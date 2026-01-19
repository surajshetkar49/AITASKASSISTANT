package com.example.tasksocial.features.smart_task_entry.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tasksocial.ui.components.AnimatedButton
import com.example.tasksocial.core.auth.AuthManager
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import android.util.Log
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onPomodoroClick: () -> Unit = {},
    onCalendarClick: () -> Unit = {},
    onTaskPanelClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onAIPanelClick: () -> Unit = {},
    onLogout: () -> Unit = {},
    onSignUpClick: () -> Unit = {},
    isGuestMode: Boolean = false,
    userName: String? = null,
    viewModel: DashboardViewModel = viewModel()
) {
    var selectedTab by remember { mutableStateOf(0) }
    val uiState by viewModel.uiState.collectAsState()
    
    // Animation states
    val fadeInAnimation by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(500),
        label = "fadeIn"
    )
    
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAnimation by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    
    Scaffold(
        bottomBar = {
            NavigationBar(
                modifier = Modifier.background(MaterialTheme.colorScheme.surface),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                val tabs = listOf(
                    Triple(Icons.Default.Home, "Home", 0),
                    Triple(Icons.Default.Star, "Pomodoro", 1),
                    Triple(Icons.Default.List, "Tasks", 2),
                    Triple(Icons.Default.DateRange, "Calendar", 3),
                    Triple(Icons.Default.Person, "Profile", 4)
                )
                
                tabs.forEach { (icon, title, index) ->
                    NavigationBarItem(
                        icon = { Icon(icon, contentDescription = title) },
                        label = { 
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        selected = selectedTab == index,
                        onClick = { 
                            selectedTab = index
                            when (index) {
                                1 -> onPomodoroClick()
                                2 -> onTaskPanelClick()
                                3 -> onCalendarClick()
                                4 -> onProfileClick()
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAIPanelClick,
                modifier = Modifier
                    .padding(bottom = 80.dp), // Position above the bottom navigation
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 8.dp,
                    pressedElevation = 12.dp
                )
            ) {
                Icon(
                    imageVector = Icons.Default.SmartToy,
                    contentDescription = "Open AI Panel",
                    modifier = Modifier.size(24.dp)
                )
            }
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
                // Header / Greeting Section
                HeaderSection(fadeInAnimation, isGuestMode, userName, onLogout)
            }
            
            
            item {
                // Task Section
                TaskSection(
                    onTodayTasksClick = onTaskPanelClick,
                    onWeeklyOverviewClick = onTaskPanelClick,
                    todaysTasks = uiState.todaysTasks,
                    weeklyTasks = uiState.weeklyTasks
                )
            }
            
            
            item {
                // Stats & Insights Section
                StatsInsightsSection(
                    onViewMoreClick = onCalendarClick,
                    tasks = uiState.weeklyTasks
                )
            }
        }
    }
}

@Composable
private fun GuestModeIndicator(onSignUpClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Guest Mode",
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Guest Mode",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = "You're using the app in demo mode. Sign up to save your progress.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            TextButton(
                onClick = onSignUpClick
            ) {
                Text(
                    text = "Sign Up",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

@Composable
private fun HeaderSection(fadeInAnimation: Float, isGuestMode: Boolean = false, userName: String? = null, onLogout: () -> Unit = {}) {
    val currentTime = LocalTime.now()
    val greeting = when {
        currentTime.hour < 12 -> "Good Morning"
        currentTime.hour < 17 -> "Good Afternoon"
        else -> "Good Evening"
    }
    
    val emoji = when {
        currentTime.hour < 12 -> "🌅"
        currentTime.hour < 17 -> "☀️"
        else -> "🌙"
    }
    
    val displayName = if (isGuestMode) "Guest" else {
        // Extract first name from full name
        val firstName = userName?.split(" ")?.firstOrNull() ?: "User"
        firstName
    }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .scale(fadeInAnimation),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "$greeting, $displayName $emoji",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            
            Text(
                text = if (isGuestMode) 
                    "Welcome to TaskSocial! Explore the AI-powered task assistant features."
                else 
                    "Ready to tackle your day? Let's get productive!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        
        // Icons removed to keep greeting section clean
    }
}


@Composable
private fun TaskSection(
    onTodayTasksClick: () -> Unit,
    onWeeklyOverviewClick: () -> Unit,
    todaysTasks: List<com.example.tasksocial.features.calendar.data.CalendarTask>,
    weeklyTasks: List<com.example.tasksocial.features.calendar.data.CalendarTask>
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Tasks",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Today's Tasks Card
            val todaysCompleted = todaysTasks.count { it.status == com.example.tasksocial.features.calendar.data.TaskStatus.COMPLETED }
            val todaysTotal = todaysTasks.size
            val todaysProgress = if (todaysTotal > 0) todaysCompleted.toFloat() / todaysTotal.toFloat() else 0f
            TaskCard(
                title = "Today's Tasks",
                completed = todaysCompleted,
                total = todaysTotal,
                progress = todaysProgress,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
                onClick = onTodayTasksClick
            )
            
            // Weekly Overview Card
            val weeklyCompleted = weeklyTasks.count { it.status == com.example.tasksocial.features.calendar.data.TaskStatus.COMPLETED }
            val weeklyTotal = weeklyTasks.size
            val weeklyProgress = if (weeklyTotal > 0) weeklyCompleted.toFloat() / weeklyTotal.toFloat() else 0f
            TaskCard(
                title = "Weekly Overview",
                completed = weeklyCompleted,
                total = weeklyTotal,
                progress = weeklyProgress,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f),
                onClick = onWeeklyOverviewClick
            )
        }
        
        // Task Categories
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            TaskCategoryDot("Study", Color(0xFF3B82F6))
            TaskCategoryDot("Fitness", Color(0xFFFF6B35))
            TaskCategoryDot("Personal", Color(0xFF10B981))
        }
    }
}

@Composable
private fun TaskCard(
    title: String,
    completed: Int,
    total: Int,
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "$completed/$total completed",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(color)
                )
            }
        }
    }
}

@Composable
private fun TaskCategoryDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}


@Composable
private fun StatsInsightsSection(
    onViewMoreClick: () -> Unit,
    tasks: List<com.example.tasksocial.features.calendar.data.CalendarTask>
) {
    Card(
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
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Stats",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Stats & Insights",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Spacer(modifier = Modifier.weight(1f))
                
                TextButton(onClick = onViewMoreClick) {
                    Text(
                        text = "View More",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Stats Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val completedTasks = tasks.count { it.status == com.example.tasksocial.features.calendar.data.TaskStatus.COMPLETED }
                val totalTasks = tasks.size
                val productivityScore = if (totalTasks > 0) (completedTasks.toFloat() / totalTasks.toFloat() * 100).toInt() else 0
                StatCard(
                    title = "Productivity Score",
                    value = "$productivityScore%",
                    icon = Icons.Default.Star,
                    modifier = Modifier.weight(1f)
                )
                
                StatCard(
                    title = "Tasks Completed",
                    value = "$completedTasks/$totalTasks",
                    icon = Icons.Default.CheckCircle,
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Most Productive Time
            Card(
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
                        imageVector = Icons.Default.Star,
                        contentDescription = "Time",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Most Productive Time",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Not enough data yet",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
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
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
