package com.example.tasksocial.core.data.local.repository

import com.example.tasksocial.core.data.local.database.AppDatabase
import com.example.tasksocial.core.data.local.database.entities.UserEntity
import com.example.tasksocial.core.data.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LocalUserRepository(private val database: AppDatabase) {
    
    private val userDao = database.userDao()
    
    fun getUser(userId: String): Flow<User?> {
        return userDao.getUserById(userId).map { it?.toUser() }
    }
    
    suspend fun getUserSync(userId: String): User? {
        return userDao.getUserByIdSync(userId)?.toUser()
    }
    
    suspend fun getBio(userId: String): String {
        return userDao.getUserByIdSync(userId)?.bio ?: ""
    }
    
    suspend fun saveUser(user: User) {
        userDao.insertUser(user.toEntity())
    }
    
    suspend fun updateBio(userId: String, bio: String) {
        userDao.updateBio(userId, bio)
    }
    
    suspend fun updateName(userId: String, name: String) {
        userDao.updateName(userId, name)
    }
    
    suspend fun deleteUser(userId: String) {
        userDao.deleteUser(userId)
    }
    
    private fun UserEntity.toUser(): User {
        return User(
            id = this.id,
            name = this.name,
            email = this.email,
            phone = "", // Not stored in UserEntity
            createdAt = this.createdAt.toString()
        )
    }
    
    private fun User.toEntity(): UserEntity {
        return UserEntity(
            id = this.id ?: "",
            name = this.name,
            email = this.email,
            bio = "", // Bio stored separately
            createdAt = this.createdAt?.toLongOrNull() ?: System.currentTimeMillis()
        )
    }
}
