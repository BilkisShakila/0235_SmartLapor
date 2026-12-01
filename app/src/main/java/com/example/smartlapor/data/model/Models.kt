package com.example.smartlapor.data.model

import com.google.gson.annotations.SerializedName

// 1. Entitas User
data class User(
    @SerializedName("user_id") val userId: Int,
    val name: String,
    val email: String,
    val phone: String?,
    val role: String, // "masyarakat" atau "admin"
    @SerializedName("created_at") val createdAt: String? = null
)

// 2. Entitas Report (mencakup atribut category)
data class Report(
    @SerializedName("report_id") val reportId: Int,
    @SerializedName("user_id") val userId: Int,
    val category: String,
    val title: String,
    val description: String,
    val location: String,
    @SerializedName("evidence_photo") val evidencePhoto: String?,
    val status: String, // "Terkirim", "Diproses", "Selesai"
    @SerializedName("created_at") val createdAt: String? = null
)

// 3. Entitas Response (Tanggapan Petugas)
data class ReportResponse(
    @SerializedName("response_id") val responseId: Int,
    @SerializedName("report_id") val reportId: Int,
    @SerializedName("user_id") val userId: Int,
    val content: String,
    @SerializedName("created_at") val createdAt: String? = null
)

// 4. Entitas Announcement (Berdiri sendiri)
data class Announcement(
    @SerializedName("announcement_id") val announcementId: Int,
    val title: String,
    val content: String,
    @SerializedName("publish_date") val publishDate: String
)

// Wrapper Response untuk Login & Register (JWT)
data class AuthResponse(
    val message: String,
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    val user: User
)