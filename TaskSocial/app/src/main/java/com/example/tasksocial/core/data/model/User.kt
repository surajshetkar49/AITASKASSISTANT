package com.example.tasksocial.core.data.model

import com.google.gson.annotations.SerializedName

data class User(
    val id: String? = null,
    val name: String,
    val email: String,
    val phone: String,
    val createdAt: String? = null
)

data class SignupRequest(
    val name: String,
    val email: String,
    val phone: String,
    val firebaseUid: String
)

data class SignupResponse(
    val success: Boolean,
    val message: String,
    val user: User? = null,
    val error: String? = null
)
