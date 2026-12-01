package com.example.smartlapor.data.repository

import com.example.smartlapor.data.local.LocalEvidenceStorage
import com.example.smartlapor.data.local.TokenManager
import com.example.smartlapor.data.model.AuthResponse
import com.example.smartlapor.data.remote.ApiService
import kotlinx.coroutines.flow.firstOrNull
import retrofit2.Response

class SmartLaporRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager,
    val localEvidenceStorage: LocalEvidenceStorage
) {
    suspend fun login(email: String, password: String): Response<AuthResponse> {
        val response = apiService.login(mapOf("email" to email, "password" to password))
        if (response.isSuccessful) {
            response.body()?.let { auth ->
                tokenManager.saveSession(auth.accessToken, auth.refreshToken, auth.user.role)
            }
        }
        return response
    }

    suspend fun register(name: String, email: String, password: String): Response<AuthResponse> {
        val response = apiService.register(
            mapOf("name" to name, "email" to email, "password" to password)
        )
        if (response.isSuccessful) {
            response.body()?.let { auth ->
                tokenManager.saveSession(auth.accessToken, auth.refreshToken, auth.user.role)
            }
        }
        return response
    }

    suspend fun getSavedRole(): String? = tokenManager.userRole.firstOrNull()

    suspend fun logout() {
        tokenManager.clearSession()
    }
}