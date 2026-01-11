package com.example.tasksocial

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tasksocial.features.smart_task_entry.ui.SignupScreen
import com.example.tasksocial.features.smart_task_entry.ui.LoginScreen
import com.example.tasksocial.features.smart_task_entry.ui.OtpVerificationScreen
import com.example.tasksocial.features.smart_task_entry.ui.DashboardScreen
import com.example.tasksocial.features.smart_task_entry.ui.ProfileScreen
import com.example.tasksocial.features.smart_task_entry.ui.PomodoroScreen
import com.example.tasksocial.features.calendar.ui.CalendarScreen
import com.example.tasksocial.features.ai_panel.ui.AIPanelScreen
import com.example.tasksocial.features.task_panel.ui.TaskPanelScreen
import com.example.tasksocial.ui.theme.TaskSocialTheme
import com.example.tasksocial.core.auth.AuthManager
import com.example.tasksocial.core.theme.ThemeManager
import dagger.hilt.android.AndroidEntryPoint
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val REQUEST_CODE_PERMISSIONS = 10
    private val REQUIRED_PERMISSIONS = arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize configuration managers
        try {
            AuthManager.initialize(this)
            ThemeManager.initialize(this)
        } catch (e: Exception) {
            Log.e("MainActivity", "Initialization error: ${e.message}", e)
        }
        
        // Debug initialization
        Log.d("MainActivity", "=== APP STARTUP ===")
        Log.d("MainActivity", "AuthManager initialized, checking initial state...")
                AuthManager.debugAuthState()

        if (!allPermissionsGranted()) {
            ActivityCompat.requestPermissions(
                this,
                REQUIRED_PERMISSIONS,
                REQUEST_CODE_PERMISSIONS
            )
        }
        
        setContent {
            // Observe theme changes from ThemeManager
            val isDarkMode = ThemeManager.isDarkMode
            
            TaskSocialTheme(darkTheme = isDarkMode) {
                var currentScreen by remember { mutableStateOf("loading") }
                var navigationStack by remember { mutableStateOf(listOf<String>()) }
                var phoneNumber by remember { mutableStateOf("") }
                var isGuestMode by remember { mutableStateOf(false) }
                var currentUser by remember { mutableStateOf<com.example.tasksocial.core.data.model.User?>(null) }

                val activity = (LocalContext.current as? Activity)
                val onAuthChange: () -> Unit = {
                    activity?.let {
                        val intent = Intent(it, MainActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        it.startActivity(intent)
                        it.finish()
                    }
                }
                
                // Navigation helper functions
                fun navigateToScreen(screen: String) {
                    navigationStack = navigationStack + currentScreen
                    currentScreen = screen
                }
                
                fun navigateBack(): Boolean {
                    return if (navigationStack.isNotEmpty()) {
                        currentScreen = navigationStack.last()
                        navigationStack = navigationStack.dropLast(1)
                        true
                    } else {
                        false
                    }
                }
                
                // Handle system back button/gesture
                BackHandler(enabled = navigationStack.isNotEmpty()) {
                    navigateBack()
                }
                
                // Check authentication state on app startup
                LaunchedEffect(Unit) {
                    Log.d("MainActivity", "Checking authentication state...")
                    
                    if (AuthManager.isLoggedIn()) {
                        val user = AuthManager.getCurrentUser()
                        val guestMode = AuthManager.isGuestMode()
                        
                        Log.d("MainActivity", "User found: ${user?.name}, Guest mode: $guestMode")
                        
                        currentUser = user
                        isGuestMode = guestMode
                        currentScreen = "dashboard"
                    } else {
                        Log.d("MainActivity", "No authenticated user found, showing landing")
                        currentScreen = "landing"
                    }
                }
                
                // Re-sync user data whenever we navigate to dashboard
                LaunchedEffect(currentScreen) {
                    if (currentScreen == "dashboard" && AuthManager.isLoggedIn()) {
                        val user = AuthManager.getCurrentUser()
                        val guestMode = AuthManager.isGuestMode()
                        
                        Log.d("MainActivity", "Syncing user data for dashboard: ${user?.name}")
                        currentUser = user
                        isGuestMode = guestMode
                    }
                }
                
                when (currentScreen) {
                    "loading" -> {
                        // Loading screen while checking auth state
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    "landing" -> {
                        LandingScreen(
                            onSignUpClick = { navigateToScreen("signup") },
                            onLoginClick = { navigateToScreen("login") },
                            onGoogleSignInClick = { /* TODO: Implement Google Sign In */ },
                            onGuestAccess = { 
                                isGuestMode = true
                                AuthManager.saveGuestLogin()
                                navigateToScreen("dashboard")
                            }
                        )
                    }
                    "signup" -> {
                        SignupScreen(
                            onSignupSuccess = { user ->
                                if (user != null) {
                                    Log.d("MainActivity", "Signup success, restarting activity")
                                    onAuthChange()
                                } else {
                                    Log.d("MainActivity", "Signup cancelled, returning to landing")
                                    navigateBack()
                                }
                            }
                        )
                    }
                    "login" -> {
                        LoginScreen(
                            onLoginSuccess = { user ->
                                Log.d("MainActivity", "Login success, restarting activity")
                                onAuthChange()
                            },
                            onBackToLanding = {
                                navigateBack()
                            }
                        )
                    }
                    "otp" -> {
                        OtpVerificationScreen(
                            phoneNumber = phoneNumber,
                            onVerificationSuccess = {
                                navigateToScreen("dashboard")
                            },
                            onBackToLogin = {
                                navigateBack()
                            }
                        )
                    }
                    "dashboard" -> {
                        DashboardScreen(
                            onPomodoroClick = { navigateToScreen("pomodoro") },
                            onCalendarClick = { navigateToScreen("calendar") },
                            onTaskPanelClick = { navigateToScreen("task_panel") },
                            onProfileClick = { navigateToScreen("profile") },
                            onAIPanelClick = { 
                                navigateToScreen("ai_panel")
                            },
                            onLogout = {
                                AuthManager.logout()
                                onAuthChange()
                            },
                            onSignUpClick = { navigateToScreen("signup") },
                            isGuestMode = isGuestMode,
                            userName = currentUser?.name
                        )
                    }
                    "pomodoro" -> {
                        PomodoroScreen(
                            onBackClick = { navigateBack() }
                        )
                    }
                    "calendar" -> {
                        CalendarScreen(
                            onBackClick = { navigateBack() }
                        )
                    }
                    "profile" -> {
                        ProfileScreen(
                            onBackClick = { navigateBack() },
                            onLogout = {
                                AuthManager.logout()
                                onAuthChange()
                            },
                            onSignUpClick = {
                                navigationStack = navigationStack + currentScreen
                                currentScreen = "signup"
                            },
                            isGuestMode = isGuestMode
                        )
                    }
                    "task_panel" -> {
                        TaskPanelScreen(
                            onBackClick = { navigateBack() }
                        )
                    }
                    "ai_panel" -> {
                        AIPanelScreen(
                            onBackClick = { navigateBack() },
                            onAddToCalendar = { content ->
                                Log.d("MainActivity", "Adding to calendar: $content")
                                // TODO: Integrate with calendar system
                            },
                            onScheduleTask = { content ->
                                Log.d("MainActivity", "Scheduling task: $content")
                                // TODO: Integrate with task system
                            }
                        )
                    }
                }
            }
        }
    }

    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
        ContextCompat.checkSelfPermission(
            baseContext, it) == PackageManager.PERMISSION_GRANTED
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            if (allPermissionsGranted()) {
                // Permissions granted. You can now proceed with storage-related operations.
                Log.d("MainActivity", "All permissions granted.")
            } else {
                // Permissions not granted. Handle this case, e.g., show a message to the user.
                Log.d("MainActivity", "Permissions not granted.")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LandingScreen(
    onSignUpClick: () -> Unit,
    onLoginClick: () -> Unit,
    onGoogleSignInClick: () -> Unit,
    onGuestAccess: () -> Unit = {}
) {
    // Animation states
    val infiniteTransition = rememberInfiniteTransition(label = "landing")
    val logoScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo"
    )
    
    val fadeInAnimation by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(1000),
        label = "fadeIn"
    )
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo placeholder with animation
            Card(
                modifier = Modifier
                    .size(120.dp)
                    .padding(bottom = 24.dp)
                    .scale(logoScale),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "Logo",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
            
            // App name with fade-in animation
            Text(
                text = "TaskSocial",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            // Tagline
            Text(
                text = "Your AI-Powered Study Planner",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 48.dp)
            )
            
            // Buttons with animations
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Google Continue button
                AnimatedButton(
                    onClick = onGoogleSignInClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Google",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(24.dp)
                                .padding(end = 8.dp)
                        )
                        Text(
                            text = "Continue with Google",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                
                // Sign Up button
                AnimatedButton(
                    onClick = onSignUpClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "Sign Up",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                
                // Login button
                AnimatedButton(
                    onClick = onLoginClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "Login",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                
                // Continue as Guest button
                AnimatedButton(
                    onClick = onGuestAccess,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Guest",
                            tint = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier
                                .size(20.dp)
                                .padding(end = 8.dp)
                        )
                        Text(
                            text = "Continue as Guest",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                
            }
        }
        
    }
}

@Composable
fun AnimatedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(8.dp),
    content: @Composable RowScope.() -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = tween(100),
        label = "buttonScale"
    )
    
    Button(
        onClick = onClick,
        modifier = modifier.scale(scale),
        colors = colors,
        shape = shape,
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = if (isPressed) 2.dp else 4.dp
        )
    ) {
        content()
    }
}