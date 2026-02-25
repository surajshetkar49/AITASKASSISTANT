package com.example.tasksocial.features.smart_task_entry.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tasksocial.core.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.app.Activity

data class OtpVerificationUiState(
    val isLoading: Boolean = false,
    val success: Boolean = false,
    val error: String? = null,
    val isPhoneVerificationSent: Boolean = true // Default to true since we're on OTP screen
)

class OtpVerificationViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(OtpVerificationUiState())
    val uiState: StateFlow<OtpVerificationUiState> = _uiState.asStateFlow()
    
    fun verifyOtpCode(otpCode: String, phoneNumber: String) {
        if (otpCode.isBlank()) {
            _uiState.value = _uiState.value.copy(
                error = "Please enter the verification code"
            )
            return
        }
        
        if (otpCode.length < 4) {
            _uiState.value = _uiState.value.copy(
                error = "Please enter a valid verification code"
            )
            return
        }
        
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        
        viewModelScope.launch {
            try {
                val result = repository.verifyPhoneCode(otpCode, phoneNumber)
                result.fold(
                    onSuccess = { response ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            success = response.success,
                            error = if (!response.success) response.error ?: "Verification failed" else null
                        )
                    },
                    onFailure = { exception ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = exception.message ?: "Verification failed"
                        )
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Verification failed"
                )
            }
        }
    }
    
    fun resendOtpCode(phoneNumber: String, activity: Activity?) {
        if (phoneNumber.isBlank()) {
            _uiState.value = _uiState.value.copy(
                error = "Phone number is required"
            )
            return
        }
        
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        
        viewModelScope.launch {
            try {
                val result = repository.loginWithPhone(phoneNumber, activity)
                result.fold(
                    onSuccess = { response ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isPhoneVerificationSent = response.success,
                            error = if (!response.success) response.error ?: "Failed to resend verification code" else null
                        )
                    },
                    onFailure = { exception ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = exception.message ?: "Failed to resend verification code"
                        )
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to resend verification code"
                )
            }
        }
    }
    
    fun resetState() {
        _uiState.value = OtpVerificationUiState()
    }
}
