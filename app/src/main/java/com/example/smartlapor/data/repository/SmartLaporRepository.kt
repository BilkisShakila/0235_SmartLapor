package com.example.smartlapor.data.repository

import android.net.Uri
import com.example.smartlapor.data.local.LocalEvidenceStorage
import com.example.smartlapor.data.local.TokenManager
import com.example.smartlapor.data.model.*
import com.example.smartlapor.data.remote.ApiService
import kotlinx.coroutines.flow.firstOrNull
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response
import java.io.File

class SmartLaporRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager,
    val localEvidenceStorage: LocalEvidenceStorage
) {
    // --- Autentikasi & Profil ---
    suspend fun login(email: String, password: String): Response<AuthResponse> {
        val response = apiService.login(
            mapOf(
                "email" to email.trim(),
                "password" to password
            )
        )

        return if (response.isSuccessful) {
            val apiBody = response.body()
            val loginData = apiBody?.data
            val user = loginData?.user
            val access = loginData?.accessToken
            val refresh = loginData?.refreshToken ?: ""

            if (apiBody?.success == true && user != null && !access.isNullOrBlank()) {
                tokenManager.saveSession(access, refresh, user.role)
                Response.success(
                    AuthResponse(
                        message = apiBody.message ?: "Login berhasil.",
                        accessToken = access,
                        refreshToken = refresh,
                        user = user
                    )
                )
            } else {
                val errJson = """{"message":"${apiBody?.message ?: "Data sesi tidak valid."}"}"""
                Response.error(
                    400,
                    errJson.toResponseBody("application/json".toMediaTypeOrNull())
                )
            }
        } else {
            val rawError = response.errorBody()?.string()
                ?: """{"message":"Email atau password salah."}"""
            Response.error(
                response.code(),
                rawError.toResponseBody("application/json".toMediaTypeOrNull())
            )
        }
    }

    suspend fun register(name: String, email: String, password: String): Response<AuthResponse> {
        val response = apiService.register(
            mapOf(
                "name" to name.trim(),
                "email" to email.trim(),
                "password" to password
            )
        )

        return if (response.isSuccessful && response.body()?.success == true) {
            // Backend /register hanya mengembalikan data user tanpa token,
            // jadi langsung lanjutkan auto-login agar sesi JWT tersimpan
            login(email, password)
        } else {
            val rawError = response.errorBody()?.string()
                ?: """{"message":"Registrasi gagal. Email mungkin sudah terdaftar."}"""
            Response.error(
                if (response.code() >= 400) response.code() else 400,
                rawError.toResponseBody("application/json".toMediaTypeOrNull())
            )
        }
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