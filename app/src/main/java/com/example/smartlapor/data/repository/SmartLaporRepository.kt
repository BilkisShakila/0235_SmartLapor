package com.example.smartlapor.data.repository

import android.net.Uri
import com.example.smartlapor.data.local.LocalEvidenceStorage
import com.example.smartlapor.data.local.TokenManager
import com.example.smartlapor.data.model.*
import com.example.smartlapor.data.remote.ApiService
import kotlinx.coroutines.flow.firstOrNull
import retrofit2.Response
import java.io.File

class SmartLaporRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager,
    val localEvidenceStorage: LocalEvidenceStorage
) {
    // --- Autentikasi & Profil ---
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

    suspend fun getProfile(): Response<ApiResponse<User>> = apiService.getProfile()

    suspend fun getSavedRole(): String? = tokenManager.userRole.firstOrNull()

    suspend fun logout() {
        try {
            apiService.logout()
        } catch (_: Exception) {
            // Tetap hapus sesi lokal meski server tidak terjangkau
        }
        tokenManager.clearSession()
    }

    // --- CRUDS Laporan ---
    suspend fun getReports(
        search: String? = null,
        category: String? = null,
        status: String? = null
    ): Response<ApiResponse<List<Report>>> = apiService.getReports(
        search = search?.takeIf { it.isNotBlank() },
        category = category?.takeIf { it.isNotBlank() && it != "Semua" },
        status = status?.takeIf { it.isNotBlank() && it != "Semua" }
    )

    suspend fun getMyReports(
        search: String? = null,
        status: String? = null
    ): Response<ApiResponse<List<Report>>> = apiService.getMyReports(
        search = search?.takeIf { it.isNotBlank() },
        status = status?.takeIf { it.isNotBlank() && it != "Semua" }
    )

    suspend fun getReportDetail(reportId: Int): Response<ApiResponse<Report>> =
        apiService.getReportDetail(reportId)

    suspend fun createReport(request: ReportRequest): Response<ApiResponse<Report>> =
        apiService.createReport(request)

    suspend fun updateReport(reportId: Int, request: ReportRequest): Response<ApiResponse<Report>> =
        apiService.updateReport(reportId, request)

    suspend fun deleteReport(reportId: Int): Response<MessageResponse> =
        apiService.deleteReport(reportId)

    // --- Pengumuman ---
    suspend fun getAnnouncements(search: String? = null): Response<ApiResponse<List<Announcement>>> =
        apiService.getAnnouncements(search = search?.takeIf { it.isNotBlank() })

    // --- Local File Storage (SRS REQ-REP-07) ---
    fun saveEvidenceImageLocally(uri: Uri): File? =
        localEvidenceStorage.saveImageFromUri(uri)

    fun saveReportReceiptLocally(reportId: Int, content: String): File =
        localEvidenceStorage.saveReportReceipt(reportId, content)

    fun getSavedLocalEvidences(): List<File> =
        localEvidenceStorage.getSavedEvidences()
}