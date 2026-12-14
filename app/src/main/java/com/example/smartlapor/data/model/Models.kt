package com.example.smartlapor.data.model

import com.google.gson.annotations.SerializedName

// Wrapper standar respons backend Express: { "success": true, "message": "...", "data": ... }
data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null
)

// 1. Entitas User
data class User(
    @SerializedName(value = "id", alternate = ["user_id"]) val userId: Int = 0,
    val name: String = "",
    val email: String = "",
    val phone: String? = null,
    val role: String = "user",
    @SerializedName(value = "createdAt", alternate = ["created_at"]) val createdAt: String? = null
)

// Ringkasan data Admin yang ikut di dalam daftar tanggapan
data class AdminSummary(
    @SerializedName(value = "id", alternate = ["user_id"]) val id: Int = 0,
    val name: String = "Petugas"
)

// 2. Entitas Report
data class Report(
    @SerializedName(value = "id", alternate = ["report_id"]) val reportId: Int = 0,
    @SerializedName(value = "user_id", alternate = ["userId"]) val userId: Int = 0,
    val category: String = "",
    val title: String = "",
    val description: String = "",
    val location: String = "",
    @SerializedName(value = "image_url", alternate = ["evidence_photo", "evidencePhoto", "photo_url"])
    val evidencePhoto: String? = null,
    val status: String = "pending", // "pending", "in_progress", "resolved", "rejected"
    @SerializedName(value = "createdAt", alternate = ["created_at"]) val createdAt: String? = null,
    val user: User? = null,
    val responses: List<ReportResponse>? = null
)

// 3. Entitas Response (Tanggapan Petugas)
data class ReportResponse(
    @SerializedName(value = "id", alternate = ["response_id"]) val responseId: Int = 0,
    @SerializedName(value = "report_id", alternate = ["reportId"]) val reportId: Int = 0,
    @SerializedName(value = "admin_id", alternate = ["user_id", "adminId", "userId"]) val userId: Int = 0,
    @SerializedName(value = "message", alternate = ["content", "response_text"]) val content: String = "",
    @SerializedName(value = "createdAt", alternate = ["created_at"]) val createdAt: String? = null,
    val admin: AdminSummary? = null
)

// 4. Entitas Announcement
data class Announcement(
    @SerializedName(value = "id", alternate = ["announcement_id"]) val announcementId: Int = 0,
    val title: String = "",
    val content: String = "",
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("is_active") val isActive: Boolean = true,
    @SerializedName(value = "createdAt", alternate = ["publish_date", "created_at"]) val publishDate: String? = null
)

// Wrapper Response untuk Login & Register (JWT)
data class AuthResponse(
    val message: String,
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    val user: User
)

// Request Body untuk Buat & Edit Laporan (sesuai req.body reportController.js)
data class ReportRequest(
    val title: String,
    val category: String,
    val description: String,
    val location: String,
    @SerializedName("image_url") val imageUrl: String? = null
)

data class MessageResponse(
    val success: Boolean = false,
    val message: String? = null
)