package com.example.smartlapor.data.repository

import android.net.Uri
import com.example.smartlapor.data.local.LocalEvidenceStorage
import com.example.smartlapor.data.local.ReceiptResponseItem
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
                        message = apiBody.message.orEmpty(),
                        accessToken = access,
                        refreshToken = refresh,
                        user = user
                    )
                )
            } else {
                val errJson = """{"message":"${apiBody?.message.orEmpty()}"}"""
                Response.error(
                    400,
                    errJson.toResponseBody("application/json".toMediaTypeOrNull())
                )
            }
        } else {
            val rawError = response.errorBody()?.string() ?: """{"message":""}"""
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
            val rawError = response.errorBody()?.string() ?: """{"message":""}"""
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

    // --- ADMIN: Ubah Status Laporan (SRS Bab 3.2) ---
    suspend fun updateReportStatus(
        reportId: Int,
        request: UpdateReportStatusRequest
    ): Response<ApiResponse<Report>> = apiService.updateReportStatus(reportId, request)

    // --- Pengumuman (User & Admin CRUDS - SRS Bab 3.6) ---
    suspend fun getAnnouncements(search: String? = null): Response<ApiResponse<List<Announcement>>> =
        apiService.getAnnouncements(search = search?.takeIf { it.isNotBlank() })

    suspend fun createAnnouncement(request: AnnouncementRequest): Response<ApiResponse<Announcement>> =
        apiService.createAnnouncement(request)

    suspend fun updateAnnouncement(
        announcementId: Int,
        request: AnnouncementRequest
    ): Response<ApiResponse<Announcement>> = apiService.updateAnnouncement(announcementId, request)

    suspend fun deleteAnnouncement(announcementId: Int): Response<MessageResponse> =
        apiService.deleteAnnouncement(announcementId)

    // --- ADMIN: CRUDS Tanggapan (SRS Bab 3.3) ---
    suspend fun getResponses(search: String? = null): Response<ApiResponse<List<ReportResponse>>> =
        apiService.getResponses(search = search?.takeIf { it.isNotBlank() })

    suspend fun getResponseDetail(responseId: Int): Response<ApiResponse<ReportResponse>> =
        apiService.getResponseDetail(responseId)

    suspend fun createResponse(request: ResponseRequest): Response<ApiResponse<ReportResponse>> =
        apiService.createResponse(request)

    suspend fun updateResponse(
        responseId: Int,
        request: ResponseRequest
    ): Response<ApiResponse<ReportResponse>> = apiService.updateResponse(responseId, request)

    suspend fun deleteResponse(responseId: Int): Response<MessageResponse> =
        apiService.deleteResponse(responseId)

    // --- ADMIN: CRUDS Kategori (SRS Bab 3.4) ---
    suspend fun getCategories(search: String? = null): Response<ApiResponse<List<Category>>> =
        apiService.getCategories(search = search?.takeIf { it.isNotBlank() })

    suspend fun createCategory(request: CategoryRequest): Response<ApiResponse<Category>> =
        apiService.createCategory(request)

    suspend fun updateCategory(
        categoryId: Int,
        request: CategoryRequest
    ): Response<ApiResponse<Category>> = apiService.updateCategory(categoryId, request)

    suspend fun deleteCategory(categoryId: Int): Response<MessageResponse> =
        apiService.deleteCategory(categoryId)

    // --- ADMIN: CRUDS Pengguna (SRS Bab 3.5) ---
    suspend fun getUsers(search: String? = null): Response<ApiResponse<List<User>>> =
        apiService.getUsers(search = search?.takeIf { it.isNotBlank() })

    suspend fun createUser(request: AdminUserRequest): Response<ApiResponse<User>> =
        apiService.createUser(request)

    suspend fun updateUser(
        userId: Int,
        request: AdminUserRequest
    ): Response<ApiResponse<User>> = apiService.updateUser(userId, request)

    suspend fun deleteUser(userId: Int): Response<MessageResponse> =
        apiService.deleteUser(userId)

    // --- Local File Storage (SRS REQ-REP-07) ---
    fun saveEvidenceImageLocally(uri: Uri): File? =
        localEvidenceStorage.saveImageFromUri(uri)

    fun saveReportReceiptLocally(
        reportId: Int,
        content: String,
        photoPath: String? = null,
        title: String? = null,
        category: String? = null,
        location: String? = null,
        status: String? = null,
        description: String? = null,
        savedAt: String? = null,
        responses: List<ReceiptResponseItem> = emptyList()
    ): File =
        localEvidenceStorage.saveReportReceipt(
            reportId = reportId,
            content = content,
            photoPath = photoPath,
            title = title,
            category = category,
            location = location,
            status = status,
            description = description,
            savedAt = savedAt,
            responses = responses
        )

    fun getSavedLocalEvidences(): List<File> =
        localEvidenceStorage.getSavedEvidences()
}