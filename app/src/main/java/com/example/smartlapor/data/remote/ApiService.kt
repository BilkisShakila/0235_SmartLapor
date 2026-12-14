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

    // 3. Pengumuman Lingkungan
    @GET("api/announcements")
    suspend fun getAnnouncements(
        @Query("search") search: String? = null,
        @Query("is_active") isActive: Boolean? = true
    ): Response<ApiResponse<List<Announcement>>>
}