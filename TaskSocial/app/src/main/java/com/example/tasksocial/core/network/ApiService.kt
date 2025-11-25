package com.example.tasksocial.core.network

import com.example.tasksocial.core.data.model.SignupRequest
import com.example.tasksocial.core.data.model.SignupResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("api/auth/signup")
    suspend fun signup(@Body request: SignupRequest): SignupResponse
}
