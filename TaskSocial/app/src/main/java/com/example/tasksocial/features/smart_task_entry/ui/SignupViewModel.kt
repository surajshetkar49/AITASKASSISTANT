package com.example.tasksocial.features.smart_task_entry.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tasksocial.core.data.model.SignupResponse
import com.example.tasksocial.core.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.TimeoutCancellationException

data class SignupUiState(
    val isLoading: Boolean = false,
    val isPhoneVerificationSent: Boolean = false,
    val verificationId: String? = null,
    val error: String? = null,
    val success: Boolean = false,
    val user: SignupResponse? = null
)

class SignupViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(SignupUiState())
    val uiState: StateFlow<SignupUiState> = _uiState.asStateFlow()
    
    fun signupWithEmail(email: String, password: String, name: String, phone: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                withTimeout(30000) { // 30 second timeout
                    repository.signupWithEmail(email, password, name, phone)
                        .onSuccess { response ->
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                success = true,
                                user = response,
                                error = null
                            )
                        }
                        .onFailure { exception ->
                            val currentUser = repository.getCurrentUser()
                            if (currentUser != null) {
                                val successResponse = com.example.tasksocial.core.data.model.SignupResponse(
                                    success = true,
                                    message = "Account created successfully",
                                    user = com.example.tasksocial.core.data.model.User(
                                        id = currentUser.uid,
                                        name = name,
                                        email = email,
                                        phone = phone
                                    ),
                                    error = null
                                )
                                _uiState.value = _uiState.value.copy(
                                    isLoading = false,
                                    success = true,
                                    user = successResponse,
                                    error = null
                                )
                            } else {
                                val errorMessage = when {
                                    exception.message?.contains("network", ignoreCase = true) == true -> 
                                        "Network connection failed. Please check your internet and try again."
                                    exception.message?.contains("email-already-in-use", ignoreCase = true) == true -> 
                                        "This email is already registered. Please use a different email."
                                    exception.message?.contains("weak-password", ignoreCase = true) == true -> 
                                        "Password is too weak. Please use at least 6 characters."
                                    exception.message?.contains("invalid-email", ignoreCase = true) == true -> 
                                        "Please enter a valid email address."
                                    else -> exception.message ?: "Signup failed. Please try again."
                                }
                                _uiState.value = _uiState.value.copy(
                                    isLoading = false,
                                    error = errorMessage
                                )
                            }
                        }
                }
            } catch (e: TimeoutCancellationException) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Request timed out. Please check your connection and try again."
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "An unexpected error occurred. Please try again."
                )
            }
        }
    }
    
    fun signupWithPhone(name: String, email: String, phone: String, activity: android.app.Activity?) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            repository.signupWithPhone(
                phoneNumber = phone,
                name = name,
                email = email,
                activity = activity,
                onVerificationCodeSent = { verificationId ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isPhoneVerificationSent = true,
                        verificationId = verificationId
                    )
                },
                onVerificationFailed = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Phone verification failed"
                    )
                }
            ).onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = exception.message ?: "Failed to send verification code"
                )
            }
        }
    }
    
    fun verifyPhoneCode(code: String, name: String, email: String, phone: String) {
        val verificationId = _uiState.value.verificationId
        if (verificationId == null) {
            _uiState.value = _uiState.value.copy(error = "Verification ID not found")
            return
        }
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            repository.verifyPhoneCode(verificationId, code, name, email, phone)
                .onSuccess { response ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        success = response.success,
                        user = response,
                        error = if (!response.success) response.error ?: "Code verification failed" else null
                    )
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Code verification failed"
                    )
                }
        }
    }
    
    fun resetState() {
        _uiState.value = SignupUiState()
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
