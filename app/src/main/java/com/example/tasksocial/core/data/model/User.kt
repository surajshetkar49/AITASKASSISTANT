package com.example.tasksocial.core.data.model

import com.google.gson.annotations.SerializedName

data class User(
    val id: String? = null,
    val name: String,
    val email: String,
    val phone: String,
    val createdAt: String? = null
)


