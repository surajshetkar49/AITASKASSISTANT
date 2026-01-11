package com.example.tasksocial.features.smart_task_entry.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import android.app.Activity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.util.Patterns
import com.example.tasksocial.ui.components.ModernTextField
import com.example.tasksocial.ui.components.AnimatedButton
import com.example.tasksocial.core.data.model.User
import com.example.tasksocial.core.auth.AuthManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignupScreen(
    viewModel: SignupViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onSignupSuccess: (User?) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? Activity
    
    var selectedTab by remember { mutableStateOf(0) }
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var isEmailValid by remember { mutableStateOf(true) }
    
    // Login state variables
    var showLoginSection by remember { mutableStateOf(false) }
    var loginEmail by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    
    val tabs = listOf("Email", "Phone")
    
    // Animation states
    val fadeInAnimation by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(800),
        label = "fadeIn"
    )
    
    LaunchedEffect(uiState.success) {
        if (uiState.success) {
            showLoginSection = true
            // Pre-fill login email with signup email
            loginEmail = email
        }
    }
    
    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            // Reset login section if signup fails
            showLoginSection = false
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header with back button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { onSignupSuccess(null) },
                    modifier = Modifier
                        .size(48.dp)
                        .scale(fadeInAnimation)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                
                Spacer(modifier = Modifier.weight(1f))
                
                Text(
                    text = "Create Account",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.weight(1f))
            }
            
            // Tab Row with modern design
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = androidx.compose.ui.graphics.Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.primary,

                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { 
                                selectedTab = index
                                viewModel.resetState()
                            },
                            text = { 
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selectedTab == index) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        )
                    }
                }
            }
            
            // Content based on selected tab
            when (selectedTab) {
                0 -> EmailSignupContent(
                    firstName = firstName,
                    onFirstNameChange = { firstName = it },
                    lastName = lastName,
                    onLastNameChange = { lastName = it },
                    email = email,
                    onEmailChange = { email = it },
                    password = password,
                    onPasswordChange = { password = it },
                    phone = phone,
                    onPhoneChange = { phone = it },
                    isEmailValid = isEmailValid,
                    isLoading = uiState.isLoading,
                    onSignup = {
                        val fullName = "$firstName $lastName".trim()
                        val trimmedEmail = email.trim()
                        isEmailValid = Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()
                        if (isEmailValid) {
                            viewModel.signupWithEmail(trimmedEmail, password, fullName, phone)
                        }
                    }
                )
                1 -> PhoneSignupContent(
                    firstName = firstName,
                    onFirstNameChange = { firstName = it },
                    lastName = lastName,
                    onLastNameChange = { lastName = it },
                    email = email,
                    onEmailChange = {
                        email = it
                        isEmailValid = Patterns.EMAIL_ADDRESS.matcher(it.trim()).matches()
                    },
                    phone = phone,
                    onPhoneChange = { phone = it },
                    otpCode = otpCode,
                    onOtpChange = { otpCode = it },
                    isEmailValid = isEmailValid,
                    isLoading = uiState.isLoading,
                    isVerificationSent = uiState.isPhoneVerificationSent,
                    onSendCode = {
                        val fullName = "$firstName $lastName".trim()
                        val trimmedEmail = email.trim()
                        isEmailValid = Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()
                        if (isEmailValid) {
                           viewModel.signupWithPhone(fullName, trimmedEmail, phone, activity)
                        }
                    },
                    onVerifyCode = {
                        val fullName = "$firstName $lastName".trim()
                        val trimmedEmail = email.trim()
                        viewModel.verifyPhoneCode(otpCode, fullName, trimmedEmail, phone)
                    }
                )
            }
            
            // Error message with better handling
            uiState.error?.let { error ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Error",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = when {
                                error.contains("email-already-in-use") || error.contains("email already used") -> 
                                    "This email is already registered. Please use a different email or try logging in."
                                error.contains("network") || error.contains("connect") || error.contains("10.0.2.2") -> 
                                    "Network connection failed. Please check your internet connection and try again."
                                error.contains("weak-password") -> 
                                    "Password is too weak. Please use at least 6 characters."
                                error.contains("invalid-email") -> 
                                    "Please enter a valid email address."
                                else -> error
                            },
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            
            // Success message
            if (uiState.success) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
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
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Success",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Account created successfully! Now you can login.",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            
            // Login section (appears after successful signup)
            if (showLoginSection) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Login to Your Account",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        ModernTextField(
                            value = loginEmail,
                            onValueChange = { loginEmail = it },
                            label = "Email",
                            leadingIcon = Icons.Default.Email,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true
                        )
                        
                        ModernTextField(
                            value = loginPassword,
                            onValueChange = { loginPassword = it },
                            label = "Password",
                            leadingIcon = Icons.Default.Lock,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true
                        )
                        
                        AnimatedButton(
                            onClick = {
                                // Simple login simulation - redirect to dashboard
                                if (loginEmail.isNotEmpty() && loginPassword.isNotEmpty()) {
                                    val user = User(
                                        id = "login_user",
                                        name = "$firstName $lastName",
                                        email = loginEmail,
                                        phone = ""
                                    )
                                    AuthManager.saveUserLogin(user)
                                    onSignupSuccess(user)
                                }
                            },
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
                                text = "Login Now",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EmailSignupContent(
    firstName: String,
    onFirstNameChange: (String) -> Unit,
    lastName: String,
    onLastNameChange: (String) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    phone: String,
    onPhoneChange: (String) -> Unit,
    isEmailValid: Boolean,
    isLoading: Boolean,
    onSignup: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ModernTextField(
                value = firstName,
                onValueChange = onFirstNameChange,
                label = "First Name",
                leadingIcon = Icons.Default.Person,
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            
            ModernTextField(
                value = lastName,
                onValueChange = onLastNameChange,
                label = "Last Name",
                leadingIcon = Icons.Default.Person,
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        
        ModernTextField(
            value = email,
            onValueChange = onEmailChange,
            label = "Email",
            leadingIcon = Icons.Default.Email,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true
        )
        
        ModernTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = "Password",
            leadingIcon = Icons.Default.Lock,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true
        )
        
        ModernTextField(
            value = phone,
            onValueChange = onPhoneChange,
            label = "Phone Number",
            leadingIcon = Icons.Default.Phone,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true
        )
        
        AnimatedButton(
            onClick = {
                if (isEmailValid && firstName.isNotBlank() && lastName.isNotBlank() && email.isNotBlank() && password.isNotBlank()) {
                    onSignup()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isEmailValid && firstName.isNotBlank() && lastName.isNotBlank() && email.isNotBlank() && password.isNotBlank()) 
                    MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (isEmailValid && firstName.isNotBlank() && lastName.isNotBlank() && email.isNotBlank() && password.isNotBlank()) 
                    MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "Sign Up with Email",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PhoneSignupContent(
    firstName: String,
    onFirstNameChange: (String) -> Unit,
    lastName: String,
    onLastNameChange: (String) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit,
    phone: String,
    onPhoneChange: (String) -> Unit,
    otpCode: String,
    onOtpChange: (String) -> Unit,
    isEmailValid: Boolean,
    isLoading: Boolean,
    isVerificationSent: Boolean,
    onSendCode: () -> Unit,
    onVerifyCode: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ModernTextField(
                value = firstName,
                onValueChange = onFirstNameChange,
                label = "First Name",
                leadingIcon = Icons.Default.Person,
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            
            ModernTextField(
                value = lastName,
                onValueChange = onLastNameChange,
                label = "Last Name",
                leadingIcon = Icons.Default.Person,
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        
        ModernTextField(
            value = email,
            onValueChange = onEmailChange,
            label = "Email",
            leadingIcon = Icons.Default.Email,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true
        )
        
        ModernTextField(
            value = phone,
            onValueChange = onPhoneChange,
            label = "Phone Number",
            leadingIcon = Icons.Default.Phone,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true
        )
        
        if (!isVerificationSent) {
            AnimatedButton(
                onClick = {
                    if (isEmailValid && firstName.isNotBlank() && lastName.isNotBlank() && email.isNotBlank() && phone.isNotBlank()) {
                        onSendCode()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isEmailValid && firstName.isNotBlank() && lastName.isNotBlank() && email.isNotBlank() && phone.isNotBlank()) 
                        MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (isEmailValid && firstName.isNotBlank() && lastName.isNotBlank() && email.isNotBlank() && phone.isNotBlank()) 
                        MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Send Verification Code",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        } else {
            ModernTextField(
                value = otpCode,
                onValueChange = onOtpChange,
                label = "Verification Code",
                leadingIcon = Icons.Default.Lock,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            
            AnimatedButton(
                onClick = onVerifyCode,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (firstName.isNotBlank() && lastName.isNotBlank() && 
                                       email.isNotBlank() && otpCode.length == 6 && !isLoading) 
                                       MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (firstName.isNotBlank() && lastName.isNotBlank() && 
                                  email.isNotBlank() && otpCode.length == 6 && !isLoading) 
                                  MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (isLoading) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Creating Account...",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                } else {
                    Text(
                        text = "Create Account",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            
            TextButton(
                onClick = onSendCode,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Resend Code",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}


