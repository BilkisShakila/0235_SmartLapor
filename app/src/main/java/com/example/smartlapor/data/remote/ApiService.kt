package com.example.smartlapor.data.remote

import com.example.smartlapor.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    // Autentikasi (Bab 3.1)
    @POST("api/auth/register")
    suspend fun register(@Body body: Map<String, String>): Response<AuthResponse>

    @POST("api/auth/login")
    suspend fun login(@Body body: Map<String, String>): Response<AuthResponse>

    // Laporan Pengaduan (Bab 3.2)
    @GET("api/reports")
    suspend fun getReports(@Query("search") search: String? = null): Response<List<Report>>

    // Tanggapan Petugas (Bab 3.3)
    @GET("api/reports/{id}/responses")
    suspend fun getReportResponses(@Path("id") reportId: Int): Response<List<ReportResponse>>

    // Pengumuman Lingkungan (Bab 3.6)
    @GET("api/announcements")
    suspend fun getAnnouncements(@Query("search") search: String? = null): Response<List<Announcement>>
}