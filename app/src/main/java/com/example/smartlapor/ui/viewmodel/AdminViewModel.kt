package com.example.smartlapor.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.smartlapor.data.model.*
import com.example.smartlapor.data.repository.SmartLaporRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject

data class AdminUiState(
    val responses: List<ReportResponse> = emptyList(),
    val categories: List<Category> = emptyList(),
    val users: List<User> = emptyList(),
    val announcements: List<Announcement> = emptyList(),
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)

class AdminViewModel(
    private val repository: SmartLaporRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    // --- 1. UBAH STATUS LAPORAN (SRS Bab 3.2 - REQ-REP-04) ---
    fun updateReportStatus(
        reportId: Int,
        status: String,
        note: String? = null,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                val res = repository.updateReportStatus(
                    reportId,
                    UpdateReportStatusRequest(status = status, note = note)
                )
                if (res.isSuccessful) {
                    _uiState.update { it.copy(isSubmitting = false, successMessage = "Status laporan diperbarui") }
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = parseErrorMessage(res.errorBody()?.string()) ?: "Gagal memperbarui status"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, errorMessage = e.localizedMessage ?: "Terjadi kesalahan") }
            }
        }
    }

    // --- 2. CRUDS TANGGAPAN (SRS Bab 3.3 - REQ-RES-01 s/d 05) ---
    fun loadResponses(search: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val res = repository.getResponses(search)
                if (res.isSuccessful) {
                    _uiState.update { it.copy(responses = res.body()?.data.orEmpty(), isLoading = false) }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = parseErrorMessage(res.errorBody()?.string()) ?: "Gagal memuat tanggapan"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.localizedMessage ?: "Terjadi kesalahan") }
            }
        }
    }

    fun createResponse(
        reportId: Int,
        content: String,
        statusUpdate: String,
        onSuccess: () -> Unit = {}
    ) {
        if (content.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Tanggapan wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                val res = repository.createResponse(
                    ResponseRequest(
                        reportId = reportId,
                        content = content.trim(),
                        statusUpdate = statusUpdate
                    )
                )
                if (res.isSuccessful) {
                    _uiState.update { it.copy(isSubmitting = false, successMessage = "Tanggapan berhasil ditambahkan") }
                    loadResponses()
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = parseErrorMessage(res.errorBody()?.string()) ?: "Gagal menambah tanggapan"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, errorMessage = e.localizedMessage ?: "Terjadi kesalahan") }
            }
        }
    }

    fun updateResponse(responseId: Int, reportId: Int, content: String, onSuccess: () -> Unit = {}) {
        if (content.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Tanggapan wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                val res = repository.updateResponse(responseId, ResponseRequest(reportId = reportId, content = content.trim()))
                if (res.isSuccessful) {
                    _uiState.update { it.copy(isSubmitting = false, successMessage = "Tanggapan berhasil diperbarui") }
                    loadResponses()
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = parseErrorMessage(res.errorBody()?.string()) ?: "Gagal memperbarui tanggapan"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, errorMessage = e.localizedMessage ?: "Terjadi kesalahan") }
            }
        }
    }

    fun deleteResponse(responseId: Int, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                val res = repository.deleteResponse(responseId)
                if (res.isSuccessful) {
                    _uiState.update { it.copy(isSubmitting = false, successMessage = "Tanggapan berhasil dihapus") }
                    loadResponses()
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = parseErrorMessage(res.errorBody()?.string()) ?: "Gagal menghapus tanggapan"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, errorMessage = e.localizedMessage ?: "Terjadi kesalahan") }
            }
        }
    }

    // --- 3. CRUDS KATEGORI (SRS Bab 3.4 - REQ-CAT-01 s/d 05) ---
    fun loadCategories(search: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val res = repository.getCategories(search)
                if (res.isSuccessful) {
                    _uiState.update { it.copy(categories = res.body()?.data.orEmpty(), isLoading = false) }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = parseErrorMessage(res.errorBody()?.string()) ?: "Gagal memuat kategori"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.localizedMessage ?: "Terjadi kesalahan") }
            }
        }
    }

    fun createCategory(name: String, description: String?, onSuccess: () -> Unit = {}) {
        if (name.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama kategori wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                val res = repository.createCategory(
                    CategoryRequest(name = name.trim(), description = description?.trim()?.takeIf { it.isNotBlank() })
                )
                if (res.isSuccessful) {
                    _uiState.update { it.copy(isSubmitting = false, successMessage = "Kategori berhasil ditambahkan") }
                    loadCategories()
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = parseErrorMessage(res.errorBody()?.string()) ?: "Gagal menambah kategori"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, errorMessage = e.localizedMessage ?: "Terjadi kesalahan") }
            }
        }
    }

    fun updateCategory(categoryId: Int, name: String, description: String?, onSuccess: () -> Unit = {}) {
        if (name.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama kategori wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                val res = repository.updateCategory(
                    categoryId,
                    CategoryRequest(name = name.trim(), description = description?.trim()?.takeIf { it.isNotBlank() })
                )
                if (res.isSuccessful) {
                    _uiState.update { it.copy(isSubmitting = false, successMessage = "Kategori berhasil diperbarui") }
                    loadCategories()
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = parseErrorMessage(res.errorBody()?.string()) ?: "Gagal memperbarui kategori"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, errorMessage = e.localizedMessage ?: "Terjadi kesalahan") }
            }
        }
    }

    fun deleteCategory(categoryId: Int, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                val res = repository.deleteCategory(categoryId)
                if (res.isSuccessful) {
                    _uiState.update { it.copy(isSubmitting = false, successMessage = "Kategori berhasil dihapus") }
                    loadCategories()
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = parseErrorMessage(res.errorBody()?.string()) ?: "Gagal menghapus kategori"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, errorMessage = e.localizedMessage ?: "Terjadi kesalahan") }
            }
        }
    }

    // --- 4. CRUDS PENGGUNA (SRS Bab 3.5 - REQ-USR-01 s/d 05) ---
    fun loadUsers(search: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val res = repository.getUsers(search)
                if (res.isSuccessful) {
                    _uiState.update { it.copy(users = res.body()?.data.orEmpty(), isLoading = false) }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = parseErrorMessage(res.errorBody()?.string()) ?: "Gagal memuat pengguna"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.localizedMessage ?: "Terjadi kesalahan") }
            }
        }
    }

    fun createUser(request: AdminUserRequest, onSuccess: () -> Unit = {}) {
        if (request.name.isBlank() || request.email.isBlank() || request.password.isNullOrBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama, email, dan kata sandi wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                val res = repository.createUser(request)
                if (res.isSuccessful) {
                    _uiState.update { it.copy(isSubmitting = false, successMessage = "Pengguna berhasil ditambahkan") }
                    loadUsers()
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = parseErrorMessage(res.errorBody()?.string()) ?: "Gagal menambah pengguna"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, errorMessage = e.localizedMessage ?: "Terjadi kesalahan") }
            }
        }
    }

    fun updateUser(userId: Int, request: AdminUserRequest, onSuccess: () -> Unit = {}) {
        if (request.name.isBlank() || request.email.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama dan email wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                val res = repository.updateUser(userId, request)
                if (res.isSuccessful) {
                    _uiState.update { it.copy(isSubmitting = false, successMessage = "Pengguna berhasil diperbarui") }
                    loadUsers()
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = parseErrorMessage(res.errorBody()?.string()) ?: "Gagal memperbarui pengguna"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, errorMessage = e.localizedMessage ?: "Terjadi kesalahan") }
            }
        }
    }

    fun deleteUser(userId: Int, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                val res = repository.deleteUser(userId)
                if (res.isSuccessful) {
                    _uiState.update { it.copy(isSubmitting = false, successMessage = "Pengguna berhasil dihapus") }
                    loadUsers()
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = parseErrorMessage(res.errorBody()?.string()) ?: "Gagal menghapus pengguna"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, errorMessage = e.localizedMessage ?: "Terjadi kesalahan") }
            }
        }
    }

    // --- 5. CRUDS PENGUMUMAN (SRS Bab 3.6 - REQ-ANN-01 s/d 05) ---
    fun loadAnnouncements(search: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val res = repository.getAnnouncements(search)
                if (res.isSuccessful) {
                    _uiState.update { it.copy(announcements = res.body()?.data.orEmpty(), isLoading = false) }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = parseErrorMessage(res.errorBody()?.string()) ?: "Gagal memuat pengumuman"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.localizedMessage ?: "Terjadi kesalahan") }
            }
        }
    }

    fun createAnnouncement(request: AnnouncementRequest, onSuccess: () -> Unit = {}) {
        if (request.title.isBlank() || request.content.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Judul dan isi pengumuman wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                val res = repository.createAnnouncement(request)
                if (res.isSuccessful) {
                    _uiState.update { it.copy(isSubmitting = false, successMessage = "Pengumuman berhasil ditambahkan") }
                    loadAnnouncements()
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = parseErrorMessage(res.errorBody()?.string()) ?: "Gagal menambah pengumuman"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, errorMessage = e.localizedMessage ?: "Terjadi kesalahan") }
            }
        }
    }

    fun updateAnnouncement(announcementId: Int, request: AnnouncementRequest, onSuccess: () -> Unit = {}) {
        if (request.title.isBlank() || request.content.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Judul dan isi pengumuman wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                val res = repository.updateAnnouncement(announcementId, request)
                if (res.isSuccessful) {
                    _uiState.update { it.copy(isSubmitting = false, successMessage = "Pengumuman berhasil diperbarui") }
                    loadAnnouncements()
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = parseErrorMessage(res.errorBody()?.string()) ?: "Gagal memperbarui pengumuman"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, errorMessage = e.localizedMessage ?: "Terjadi kesalahan") }
            }
        }
    }

    fun deleteAnnouncement(announcementId: Int, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                val res = repository.deleteAnnouncement(announcementId)
                if (res.isSuccessful) {
                    _uiState.update { it.copy(isSubmitting = false, successMessage = "Pengumuman berhasil dihapus") }
                    loadAnnouncements()
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = parseErrorMessage(res.errorBody()?.string()) ?: "Gagal menghapus pengumuman"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, errorMessage = e.localizedMessage ?: "Terjadi kesalahan") }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    private fun parseErrorMessage(rawError: String?): String? {
        if (rawError.isNullOrBlank()) return null
        return try {
            val json = JSONObject(rawError)
            json.optString("message").takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }
}

class AdminViewModelFactory(
    private val repository: SmartLaporRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AdminViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AdminViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}