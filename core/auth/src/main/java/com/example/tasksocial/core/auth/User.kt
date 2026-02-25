package com.example.tasksocial.core.auth

data class User(
    val id: String? = null,
    val name: String,
    val email: String,
    val phone: String,
    val createdAt: String? = null
)
