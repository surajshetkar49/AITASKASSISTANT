package com.example.tasksocial.core.data.model

data class SignupResponse(
    val success: Boolean,
    val message: String,
    val user: User?, // Assuming you have a User model
    val error: String? = null
)
