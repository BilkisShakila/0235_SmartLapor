package com.example.smartlapor.data.remote

import com.example.smartlapor.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    // 1. Autentikasi & Profil
    @POST("api/auth/register")
    suspend fun register(@Body body: Map<String, String>): Response<ApiResponse<User>>

    @POST("api/auth/login")
    suspend fun login(@Body body: Map<String, String>): Response<ApiResponse<LoginData>>

    @POST("api/auth/refresh-token")
    suspend fun refreshToken(@Body body: Map<String, String>): Response<ApiResponse<RefreshTokenData>>

    @POST("api/auth/logout")
    suspend fun logout(): Response<MessageResponse>

    @GET("api/auth/profile")
    suspend fun getProfile(): Response<ApiResponse<User>>

    // 2. Laporan Pengaduan - CRUDS
    @GET("api/reports")
    suspend fun getReports(
        @Query("search") search: String? = null,
        @Query("category") category: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<Report>>>

    @GET("api/reports/my")
    suspend fun getMyReports(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<Report>>>

    @GET("api/reports/{id}")
    suspend fun getReportDetail(@Path("id") reportId: Int): Response<ApiResponse<Report>>

    @POST("api/reports")
    suspend fun createReport(@Body body: ReportRequest): Response<ApiResponse<Report>>

    @PUT("api/reports/{id}")
    suspend fun updateReport(
        @Path("id") reportId: Int,
        @Body body: ReportRequest
    ): Response<ApiResponse<Report>>

    @DELETE("api/reports/{id}")
    suspend fun deleteReport(@Path("id") reportId: Int): Response<MessageResponse>

    // --- ADMIN: Ubah Status Laporan (SRS Bab 3.2) ---
    @PATCH("api/reports/{id}/status")
    suspend fun updateReportStatus(
        @Path("id") reportId: Int,
        @Body request: UpdateReportStatusRequest
    ): Response<ApiResponse<Report>>

    // 3. Pengumuman Lingkungan (User & Admin CRUDS - SRS Bab 3.6)
    @GET("api/announcements")
    suspend fun getAnnouncements(
        @Query("search") search: String? = null,
        @Query("is_active") isActive: Boolean? = true
    ): Response<ApiResponse<List<Announcement>>>

    @POST("api/announcements")
    suspend fun createAnnouncement(
        @Body request: AnnouncementRequest
    ): Response<ApiResponse<Announcement>>

    @PUT("api/announcements/{id}")
    suspend fun updateAnnouncement(
        @Path("id") announcementId: Int,
        @Body request: AnnouncementRequest
    ): Response<ApiResponse<Announcement>>

    @DELETE("api/announcements/{id}")
    suspend fun deleteAnnouncement(
        @Path("id") announcementId: Int
    ): Response<MessageResponse>

    // 4. ADMIN: CRUDS Tanggapan (SRS Bab 3.3)
    @GET("api/responses")
    suspend fun getResponses(
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<ReportResponse>>>

    @GET("api/responses/{id}")
    suspend fun getResponseDetail(
        @Path("id") responseId: Int
    ): Response<ApiResponse<ReportResponse>>

    @POST("api/responses")
    suspend fun createResponse(
        @Body request: ResponseRequest
    ): Response<ApiResponse<ReportResponse>>

    @PUT("api/responses/{id}")
    suspend fun updateResponse(
        @Path("id") responseId: Int,
        @Body request: ResponseRequest
    ): Response<ApiResponse<ReportResponse>>

    @DELETE("api/responses/{id}")
    suspend fun deleteResponse(
        @Path("id") responseId: Int
    ): Response<MessageResponse>

    // 5. ADMIN: CRUDS Kategori (SRS Bab 3.4)
    @GET("api/categories")
    suspend fun getCategories(
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<Category>>>

    @POST("api/categories")
    suspend fun createCategory(
        @Body request: CategoryRequest
    ): Response<ApiResponse<Category>>

    @PUT("api/categories/{id}")
    suspend fun updateCategory(
        @Path("id") categoryId: Int,
        @Body request: CategoryRequest
    ): Response<ApiResponse<Category>>

    @DELETE("api/categories/{id}")
    suspend fun deleteCategory(
        @Path("id") categoryId: Int
    ): Response<MessageResponse>

    // 6. ADMIN: CRUDS Pengguna (SRS Bab 3.5)
    @GET("api/users")
    suspend fun getUsers(
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<User>>>

    @POST("api/users")
    suspend fun createUser(
        @Body request: AdminUserRequest
    ): Response<ApiResponse<User>>

    @PUT("api/users/{id}")
    suspend fun updateUser(
        @Path("id") userId: Int,
        @Body request: AdminUserRequest
    ): Response<ApiResponse<User>>

    @DELETE("api/users/{id}")
    suspend fun deleteUser(
        @Path("id") userId: Int
    ): Response<MessageResponse>
}