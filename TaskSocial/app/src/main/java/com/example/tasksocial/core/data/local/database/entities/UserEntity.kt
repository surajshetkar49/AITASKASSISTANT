package com.example.tasksocial.core.data.local.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val email: String,
    val bio: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
