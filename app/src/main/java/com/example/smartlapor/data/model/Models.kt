package com.example.smartlapor.data.model

import com.google.gson.annotations.SerializedName

// Pembungkus standar respons JSON dari backend Express
data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null
)

data class BaseResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null
)

data class MessageResponse(
    val success: Boolean = false,
    val message: String = ""
)

// Request Auth
data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val role: String = "user"
)

data class RefreshTokenRequest(
    @SerializedName("refresh_token")
    val refreshToken: String
)

// Response Auth & Pembungkus "data"
data class AuthResponse(
    val message: String? = null,
    @SerializedName(value = "access_token", alternate = ["accessToken"])
    val accessToken: String = "",
    @SerializedName(value = "refresh_token", alternate = ["refreshToken"])
    val refreshToken: String = "",
    val user: User = User()
)

data class LoginData(
    @SerializedName(value = "accessToken", alternate = ["access_token"])
    val accessToken: String? = null,
    @SerializedName(value = "refreshToken", alternate = ["refresh_token"])
    val refreshToken: String? = null,
    val user: User? = null
)

data class RefreshTokenData(
    @SerializedName(value = "accessToken", alternate = ["access_token"])
    val accessToken: String? = null
)

data class User(
    val id: Int = 0,
    val name: String = "",
    val email: String = "",
    val role: String = "user",
    @SerializedName("photo_url")
    val photoUrl: String? = null
)

// Model Laporan Pengaduan (SRS Bab 3.2 & 3.3)
data class Report(
    @SerializedName(value = "id", alternate = ["report_id"])
    val reportId: Int = 0,
    @SerializedName("user_id")
    val userId: Int = 0,
    val title: String = "",
    val category: String = "",
    val location: String = "",
    val description: String = "",
    @SerializedName(value = "evidence_photo", alternate = ["photo_url", "image_url"])
    val evidencePhoto: String? = null,
    val status: String = "pending",
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null,
    val user: User? = null,
    val responses: List<ReportResponse>? = null
)

data class ReportRequest(
    val title: String,
    val category: String,
    val location: String,
    val description: String,
    @SerializedName("image_url")
    val imageUrl: String? = null
)

data class ReportResponse(
    val id: Int = 0,
    @SerializedName("report_id")
    val reportId: Int = 0,
    @SerializedName("admin_id")
    val adminId: Int = 0,
    val message: String = "",
    @SerializedName("created_at")
    val createdAt: String? = null,
    val admin: User? = null
)

// Model Pengumuman Lingkungan (SRS Bab 3.6)
data class Announcement(
    val id: Int = 0,
    val title: String = "",
    val content: String = "",
    val category: String? = null,
    @SerializedName(value = "publish_date", alternate = ["created_at"])
    val publishDate: String? = null,
    @SerializedName("is_active")
    val isActive: Boolean = true
)

// Model Kategori Masalah Lingkungan (SRS Bab 3.4)
data class Category(
    @SerializedName(value = "category_id", alternate = ["id"])
    val id: Int = 0,
    val name: String = "",
    val description: String? = null
)

data class CategoryRequest(
    val name: String,
    val description: String? = null
)

// Request Ubah Status Laporan Admin (SRS Bab 3.2)
data class UpdateReportStatusRequest(
    val status: String,
    val note: String? = null
)

// Request CRUD Pengguna Admin (SRS Bab 3.5)
data class AdminUserRequest(
    val name: String,
    val email: String,
    val password: String? = null,
    val phone: String? = null,
    val role: String = "user"
)

// Request CRUD Pengumuman Admin (SRS Bab 3.6)
data class AnnouncementRequest(
    val title: String,
    val content: String,
    @SerializedName("publish_date")
    val publishDate: String? = null
)

// Request Tanggapan Admin (SRS Bab 3.3)
data class ResponseRequest(
    @SerializedName("report_id")
    val reportId: Int,
    @SerializedName("message")
    val content: String,
    @SerializedName("status_update")
    val statusUpdate: String? = null
)