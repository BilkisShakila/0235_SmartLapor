package com.example.smartlapor.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.smartlapor.data.model.Announcement
import com.example.smartlapor.data.model.Report
import com.example.smartlapor.data.model.ReportRequest
import com.example.smartlapor.data.model.ReportResponse
import com.example.smartlapor.data.model.User
import com.example.smartlapor.data.repository.SmartLaporRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ReportUiState(
    val currentUser: User? = null,
    val reports: List<Report> = emptyList(),
    val myReports: List<Report> = emptyList(),
    val announcements: List<Announcement> = emptyList(),
    val selectedReport: Report? = null,
    val selectedReportResponses: List<ReportResponse> = emptyList(),
    val savedLocalFiles: List<File> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String = "Semua",
    val selectedStatus: String = "Semua",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)

class ReportViewModel(
    private val repository: SmartLaporRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    val reportCategories = listOf(
        "Semua",
        "Sampah",
        "Jalan Rusak",
        "Drainase",
        "Pencemaran",
        "Fasilitas Umum"
    )

    // Memuat data awal untuk Beranda Masyarakat
    fun loadHomeData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val profileRes = runCatching { repository.getProfile() }.getOrNull()
                val reportsRes = repository.getReports(
                    search = _uiState.value.searchQuery,
                    category = _uiState.value.selectedCategory
                )
                val announcementsRes = runCatching { repository.getAnnouncements() }.getOrNull()

                val loadedReports = if (reportsRes.isSuccessful) {
                    reportsRes.body()?.data.orEmpty()
                } else {
                    _uiState.value.reports
                }

                val errorMsg = if (!reportsRes.isSuccessful) {
                    parseErrorMessage(reportsRes.errorBody()?.string(), "Gagal memuat daftar laporan")
                } else null

                _uiState.update { state ->
                    state.copy(
                        currentUser = if (profileRes?.isSuccessful == true) {
                            profileRes.body()?.data
                        } else state.currentUser,
                        reports = loadedReports,
                        announcements = if (announcementsRes?.isSuccessful == true) {
                            announcementsRes.body()?.data.orEmpty()
                        } else state.announcements,
                        isLoading = false,
                        errorMessage = errorMsg
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Cek koneksi backend"}"
                    )
                }
            }
        }
    }

    // Pencarian & Filter Laporan di Beranda
    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadFilteredReports()
    }

    fun updateSelectedCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
        loadFilteredReports()
    }

    fun loadFilteredReports() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val response = repository.getReports(
                    search = _uiState.value.searchQuery,
                    category = _uiState.value.selectedCategory
                )
                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(reports = response.body()?.data.orEmpty(), isLoading = false)
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = parseErrorMessage(response.errorBody()?.string(), "Gagal mencari laporan")
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Koneksi bermasalah: ${e.localizedMessage}")
                }
            }
        }
    }

    // Memuat Riwayat Laporan Pribadi Masyarakat
    fun loadMyReports(search: String? = null, status: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val response = repository.getMyReports(search = search, status = status)
                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(myReports = response.body()?.data.orEmpty(), isLoading = false)
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = parseErrorMessage(response.errorBody()?.string(), "Gagal memuat riwayat laporan")
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Koneksi bermasalah: ${e.localizedMessage}")
                }
            }
        }
    }

    // Memuat Detail Laporan & Daftar Tanggapan Petugas (langsung dari GET /api/reports/:id)
    fun loadReportDetail(reportId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val detailRes = repository.getReportDetail(reportId)
                if (detailRes.isSuccessful) {
                    val report = detailRes.body()?.data
                    _uiState.update {
                        it.copy(
                            selectedReport = report,
                            selectedReportResponses = report?.responses.orEmpty(),
                            isLoading = false
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = parseErrorMessage(detailRes.errorBody()?.string(), "Gagal memuat detail laporan")
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Koneksi bermasalah: ${e.localizedMessage}")
                }
            }
        }
    }

    // Membuat Laporan Baru + Simpan Salinan Foto & Tanda Terima di Local Storage
    fun createReport(
        title: String,
        category: String,
        location: String,
        description: String,
        photoUri: Uri?,
        onSuccess: () -> Unit
    ) {
        if (title.isBlank() || category.isBlank() || location.isBlank() || description.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Semua kolom wajib diisi sebelum mengirim laporan.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                val savedPhotoFile = photoUri?.let { repository.saveEvidenceImageLocally(it) }
                val request = ReportRequest(
                    title = title.trim(),
                    category = category,
                    description = description.trim(),
                    location = location.trim(),
                    imageUrl = savedPhotoFile?.absolutePath
                )

                val response = repository.createReport(request)
                if (response.isSuccessful) {
                    val created = response.body()?.data
                    val receiptId = created?.reportId ?: (System.currentTimeMillis() % 100000).toInt()
                    saveReceiptFile(
                        reportId = receiptId,
                        title = title.trim(),
                        category = category,
                        location = location.trim(),
                        status = created?.status ?: "pending"
                    )
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = "Laporan berhasil dikirim dan bukti tersimpan di perangkat.",
                            savedLocalFiles = repository.getSavedLocalEvidences()
                        )
                    }
                    loadHomeData()
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = parseErrorMessage(response.errorBody()?.string(), "Gagal mengirim laporan")
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = "Koneksi bermasalah: ${e.localizedMessage}")
                }
            }
        }
    }

    // Mengubah Laporan (khusus status pending)
    fun updateReport(
        reportId: Int,
        title: String,
        category: String,
        location: String,
        description: String,
        newPhotoUri: Uri?,
        existingPhotoPath: String?,
        onSuccess: () -> Unit
    ) {
        if (title.isBlank() || category.isBlank() || location.isBlank() || description.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Semua kolom laporan tidak boleh kosong.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                val photoPath = newPhotoUri?.let {
                    repository.saveEvidenceImageLocally(it)?.absolutePath
                } ?: existingPhotoPath

                val request = ReportRequest(
                    title = title.trim(),
                    category = category,
                    description = description.trim(),
                    location = location.trim(),
                    imageUrl = photoPath
                )

                val response = repository.updateReport(reportId, request)
                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = "Perubahan laporan berhasil disimpan."
                        )
                    }
                    loadReportDetail(reportId)
                    loadMyReports()
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = parseErrorMessage(response.errorBody()?.string(), "Gagal memperbarui laporan")
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = "Koneksi bermasalah: ${e.localizedMessage}")
                }
            }
        }
    }

    // Menghapus Laporan
    fun deleteReport(reportId: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                val response = repository.deleteReport(reportId)
                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = "Laporan berhasil dihapus."
                        )
                    }
                    loadMyReports()
                    loadHomeData()
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = parseErrorMessage(response.errorBody()?.string(), "Gagal menghapus laporan")
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = "Koneksi bermasalah: ${e.localizedMessage}")
                }
            }
        }
    }

    // Memuat Daftar Pengumuman Lingkungan
    fun loadAnnouncements(search: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val response = repository.getAnnouncements(search)
                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(announcements = response.body()?.data.orEmpty(), isLoading = false)
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = parseErrorMessage(response.errorBody()?.string(), "Gagal memuat pengumuman")
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Koneksi bermasalah: ${e.localizedMessage}")
                }
            }
        }
    }

    // Menyimpan Tanda Terima Bukti Laporan Secara Manual dari Layar Detail (REQ-REP-07)
    fun saveManualReceipt(report: Report) {
        val saved = saveReceiptFile(
            reportId = report.reportId,
            title = report.title,
            category = report.category,
            location = report.location,
            status = report.status
        )
        _uiState.update {
            it.copy(
                savedLocalFiles = repository.getSavedLocalEvidences(),
                successMessage = "Bukti laporan disimpan di: ${saved.name}"
            )
        }
    }

    fun loadLocalEvidences() {
        _uiState.update { it.copy(savedLocalFiles = repository.getSavedLocalEvidences()) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    private fun saveReceiptFile(
        reportId: Int,
        title: String,
        category: String,
        location: String,
        status: String
    ): File {
        val timestamp = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date())
        val content = """
            === BUKTI LAPORAN SMART LAPOR ===
            ID Laporan : #$reportId
            Judul      : $title
            Kategori   : $category
            Lokasi     : $location
            Status     : $status
            Disimpan   : $timestamp
        """.trimIndent()
        return repository.saveReportReceiptLocally(reportId, content)
    }

    private fun parseErrorMessage(rawError: String?, fallback: String): String {
        if (rawError.isNullOrBlank()) return fallback
        return try {
            val json = JSONObject(rawError)
            json.optString("message").takeIf { it.isNotBlank() } ?: fallback
        } catch (_: Exception) {
            fallback
        }
    }
}

class ReportViewModelFactory(
    private val repository: SmartLaporRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ReportViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ReportViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}