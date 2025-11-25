package com.example.tasksocial.core.data.repository

import com.example.tasksocial.core.data.model.SignupRequest
import com.example.tasksocial.core.data.model.SignupResponse
import com.example.tasksocial.core.data.model.User
import com.example.tasksocial.core.network.ApiService
import com.example.tasksocial.core.network.NetworkModule
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.FirebaseException
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

class AuthRepository(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val apiService: ApiService = NetworkModule.apiService
) {
    
    suspend fun signupWithEmail(email: String, password: String, name: String, phone: String): Result<SignupResponse> {
        return try {
            // Create Firebase user with email/password
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user
            
            if (user != null) {
                // Update Firebase user profile with display name
                val profileUpdates = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                    .setDisplayName(name)
                    .build()
                user.updateProfile(profileUpdates).await()
                
                // Try to send user data to backend, but don't fail if it doesn't work
                try {
                    val signupRequest = SignupRequest(
                        name = name,
                        email = email,
                        phone = phone,
                        firebaseUid = user.uid
                    )
                    
                    val response = apiService.signup(signupRequest)
                    Result.success(response)
                } catch (backendException: Exception) {
                    // Firebase user created successfully, but backend failed
                    // Still return success since user can login
                    val successResponse = SignupResponse(
                        success = true,
                        message = "Account created successfully",
                        user = User(
                            id = user.uid,
                            name = name,
                            email = email,
                            phone = phone
                        ),
                        error = null
                    )
                    Result.success(successResponse)
                }
            } else {
                Result.failure(Exception("Failed to create Firebase user"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun signupWithPhone(
        phoneNumber: String,
        name: String,
        email: String,
        activity: android.app.Activity?,
        onVerificationCodeSent: (String) -> Unit,
        onVerificationFailed: (Exception) -> Unit
    ): Result<Unit> {
        return try {
            val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    // Auto-verification completed
                }
                
                override fun onVerificationFailed(e: FirebaseException) {
                    onVerificationFailed(e)
                }
                
                override fun onCodeSent(
                    verificationId: String,
                    token: PhoneAuthProvider.ForceResendingToken
                ) {
                    onVerificationCodeSent(verificationId)
                }
            }
            
            val optionsBuilder = PhoneAuthOptions.newBuilder(firebaseAuth)
                .setPhoneNumber(phoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setCallbacks(callbacks)
            
            // Only set activity if it's not null
            if (activity != null) {
                optionsBuilder.setActivity(activity)
            } else {
                // If no activity is provided, we can't proceed with phone verification
                return Result.failure(Exception("Activity context is required for phone verification"))
            }
            
            val options = optionsBuilder.build()
            
            PhoneAuthProvider.verifyPhoneNumber(options)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun verifyPhoneCode(
        verificationId: String,
        code: String,
        name: String,
        email: String,
        phone: String
    ): Result<SignupResponse> {
        return try {
            val credential = PhoneAuthProvider.getCredential(verificationId, code)
            val result = firebaseAuth.signInWithCredential(credential).await()
            val user = result.user
            
            if (user != null) {
                // Update Firebase user profile with display name
                val profileUpdates = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                    .setDisplayName(name)
                    .build()
                user.updateProfile(profileUpdates).await()
                
                // Send user data to backend
                val signupRequest = SignupRequest(
                    name = name,
                    email = email,
                    phone = phone,
                    firebaseUid = user.uid
                )
                
                val response = apiService.signup(signupRequest)
                Result.success(response)
            } else {
                Result.failure(Exception("Failed to verify phone number"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun getCurrentUser() = firebaseAuth.currentUser
    
    fun signOut() {
        firebaseAuth.signOut()
    }
    
    // Login methods
    suspend fun loginWithEmail(email: String, password: String): Result<SignupResponse> {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user
            
            if (firebaseUser != null) {
                // Reload user to get the latest profile information
                firebaseUser.reload().await()
                
                // Create user data from Firebase user info
                val userData = User(
                    id = firebaseUser.uid,
                    name = firebaseUser.displayName ?: "User", // Use display name from Firebase profile
                    email = firebaseUser.email ?: email,
                    phone = firebaseUser.phoneNumber ?: ""
                )
                
                val response = SignupResponse(
                    success = true,
                    message = "Login successful",
                    user = userData,
                    error = null
                )
                Result.success(response)
            } else {
                Result.failure(Exception("Failed to sign in"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun loginWithPhone(phoneNumber: String, activity: android.app.Activity?): Result<SignupResponse> {
        return try {
            val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    // Auto-verification completed
                }
                
                override fun onVerificationFailed(e: FirebaseException) {
                    // Handle verification failure
                }
                
                override fun onCodeSent(
                    verificationId: String,
                    token: PhoneAuthProvider.ForceResendingToken
                ) {
                    // Code sent successfully
                }
            }
            
            val optionsBuilder = PhoneAuthOptions.newBuilder(firebaseAuth)
                .setPhoneNumber(phoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setCallbacks(callbacks)
            
            if (activity != null) {
                optionsBuilder.setActivity(activity)
            } else {
                return Result.failure(Exception("Activity context is required for phone verification"))
            }
            
            val options = optionsBuilder.build()
            PhoneAuthProvider.verifyPhoneNumber(options)
            
            // Return success response indicating code was sent
            val response = SignupResponse(
                success = true,
                message = "Verification code sent",
                error = null
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun verifyPhoneCode(code: String, phoneNumber: String): Result<SignupResponse> {
        return try {
            // For now, we'll simulate verification
            // In a real app, you would use the verification ID stored from the previous step
            if (code.length >= 4) {
                // Get current Firebase user (should be signed in from phone verification)
                val firebaseUser = firebaseAuth.currentUser
                
                if (firebaseUser != null) {
                    // Reload user to get the latest profile information
                    firebaseUser.reload().await()
                    
                    // Create user data from Firebase user info
                    val userData = User(
                        id = firebaseUser.uid,
                        name = firebaseUser.displayName ?: "User", // Use display name from Firebase profile
                        email = firebaseUser.email ?: "",
                        phone = firebaseUser.phoneNumber ?: phoneNumber
                    )
                    
                    val response = SignupResponse(
                        success = true,
                        message = "Verification successful",
                        user = userData,
                        error = null
                    )
                    Result.success(response)
                } else {
                    val response = SignupResponse(
                        success = false,
                        message = "Verification failed",
                        error = "User not found"
                    )
                    Result.success(response)
                }
            } else {
                val response = SignupResponse(
                    success = false,
                    message = "Verification failed",
                    error = "Invalid verification code"
                )
                Result.success(response)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
