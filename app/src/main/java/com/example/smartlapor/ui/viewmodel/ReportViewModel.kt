package com.example.smartlapor.ui.viewmodel

import android.net.Uri
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.smartlapor.R
import com.example.smartlapor.data.local.ReceiptResponseItem
import com.example.smartlapor.data.model.Announcement
import com.example.smartlapor.data.model.Report
import com.example.smartlapor.data.model.ReportRequest
import com.example.smartlapor.data.model.ReportResponse
import com.example.smartlapor.data.model.User
import com.example.smartlapor.data.repository.SmartLaporRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
    val categories: List<String> = listOf("Semua"),
    val selectedReport: Report? = null,
    val selectedReportResponses: List<ReportResponse> = emptyList(),
    val savedLocalFiles: List<File> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String = "Semua",
    val selectedStatus: String = "Semua",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val successMessage: String? = null,
    @StringRes val successMessageRes: Int? = null,
    val successArg: String? = null,
    val errorMessage: String? = null,
    @StringRes val errorMessageRes: Int? = null,
    val errorArg: String? = null
)

class ReportViewModel(
    private val repository: SmartLaporRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    // Memuat data awal untuk Beranda Masyarakat
    fun loadHomeData() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, errorMessageRes = null, errorArg = null)
            }
            try {
                val profileRes = runCatching { repository.getProfile() }.getOrNull()
                val categoriesRes = runCatching { repository.getCategories() }.getOrNull()
                val reportsRes = repository.getReports(
                    search = _uiState.value.searchQuery,
                    category = _uiState.value.selectedCategory
                )
                val announcementsRes = runCatching { repository.getAnnouncements() }.getOrNull()

                val loadedCategories = if (categoriesRes?.isSuccessful == true) {
                    val names = categoriesRes.body()?.data
                        .orEmpty()
                        .mapNotNull { cat -> cat.name.trim().takeIf { it.isNotBlank() } }
                        .distinct()
                    listOf("Semua") + names
                } else {
                    _uiState.value.categories
                }

                val loadedReports = if (reportsRes.isSuccessful) {
                    reportsRes.body()?.data.orEmpty()
                } else {
                    _uiState.value.reports
                }

                val serverError = if (!reportsRes.isSuccessful) {
                    parseErrorMessage(reportsRes.errorBody()?.string())
                } else null

                _uiState.update { state ->
                    val validSelectedCategory = if (loadedCategories.contains(state.selectedCategory)) {
                        state.selectedCategory
                    } else {
                        "Semua"
                    }
                    state.copy(
                        currentUser = if (profileRes?.isSuccessful == true) {
                            profileRes.body()?.data
                        } else state.currentUser,
                        categories = loadedCategories,
                        selectedCategory = validSelectedCategory,
                        reports = loadedReports,
                        announcements = if (announcementsRes?.isSuccessful == true) {
                            announcementsRes.body()?.data.orEmpty()
                        } else state.announcements,
                        isLoading = false,
                        errorMessage = serverError,
                        errorMessageRes = if (!reportsRes.isSuccessful && serverError == null) {
                            R.string.error_load_reports
                        } else null
                    )
                }
            } catch (e: Exception) {
                val reason = e.localizedMessage?.takeIf { it.isNotBlank() }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessageRes = if (reason != null) {
                            R.string.error_connect_server
                        } else {
                            R.string.error_check_backend
                        },
                        errorArg = reason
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
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, errorMessageRes = null, errorArg = null)
            }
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
                    val serverError = parseErrorMessage(response.errorBody()?.string())
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = serverError,
                            errorMessageRes = if (serverError == null) R.string.error_search_reports else null
                        )
                    }
                }
            } catch (e: Exception) {
                val reason = e.localizedMessage?.takeIf { it.isNotBlank() }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessageRes = if (reason != null) R.string.error_connection_issue else R.string.error_unknown,
                        errorArg = reason
                    )
                }
            }
        }
    }

    // Memuat Riwayat Laporan Pribadi Masyarakat
    fun loadMyReports(search: String? = null, status: String? = null) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, errorMessageRes = null, errorArg = null)
            }
            try {
                val response = repository.getMyReports(search = search, status = status)
                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(myReports = response.body()?.data.orEmpty(), isLoading = false)
                    }
                } else {
                    val serverError = parseErrorMessage(response.errorBody()?.string())
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = serverError,
                            errorMessageRes = if (serverError == null) R.string.error_load_my_reports else null
                        )
                    }
                }
            } catch (e: Exception) {
                val reason = e.localizedMessage?.takeIf { it.isNotBlank() }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessageRes = if (reason != null) R.string.error_connection_issue else R.string.error_unknown,
                        errorArg = reason
                    )
                }
            }
        }
    }

    // Memuat Detail Laporan & Daftar Tanggapan Petugas (langsung dari GET /api/reports/:id)
    fun loadReportDetail(reportId: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, errorMessageRes = null, errorArg = null)
            }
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
                    val serverError = parseErrorMessage(detailRes.errorBody()?.string())
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = serverError,
                            errorMessageRes = if (serverError == null) R.string.error_load_report_detail else null
                        )
                    }
                }
            } catch (e: Exception) {
                val reason = e.localizedMessage?.takeIf { it.isNotBlank() }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessageRes = if (reason != null) R.string.error_connection_issue else R.string.error_unknown,
                        errorArg = reason
                    )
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
            _uiState.update { it.copy(errorMessageRes = R.string.error_create_report_empty) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    errorMessage = null,
                    errorMessageRes = null,
                    errorArg = null,
                    successMessage = null,
                    successMessageRes = null,
                    successArg = null
                )
            }
            try {
                val savedPhotoFile = withContext(Dispatchers.IO) {
                    photoUri?.let { repository.saveEvidenceImageLocally(it) }
                }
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
                    val localFiles = withContext(Dispatchers.IO) {
                        saveReceiptFile(
                            reportId = receiptId,
                            title = title.trim(),
                            category = category,
                            location = location.trim(),
                            status = created?.status ?: "pending",
                            description = description.trim(),
                            photoPath = savedPhotoFile?.absolutePath
                        )
                        repository.getSavedLocalEvidences()
                    }
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessageRes = R.string.success_report_created,
                            savedLocalFiles = localFiles
                        )
                    }
                    loadHomeData()
                    onSuccess()
                } else {
                    val serverError = parseErrorMessage(response.errorBody()?.string())
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = serverError,
                            errorMessageRes = if (serverError == null) R.string.error_create_report_failed else null
                        )
                    }
                }
            } catch (e: Exception) {
                val reason = e.localizedMessage?.takeIf { it.isNotBlank() }
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessageRes = if (reason != null) R.string.error_connection_issue else R.string.error_unknown,
                        errorArg = reason
                    )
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
            _uiState.update { it.copy(errorMessageRes = R.string.error_update_report_empty) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    errorMessage = null,
                    errorMessageRes = null,
                    errorArg = null,
                    successMessage = null,
                    successMessageRes = null,
                    successArg = null
                )
            }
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
                            successMessageRes = R.string.success_report_updated
                        )
                    }
                    loadReportDetail(reportId)
                    loadMyReports()
                    onSuccess()
                } else {
                    val serverError = parseErrorMessage(response.errorBody()?.string())
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = serverError,
                            errorMessageRes = if (serverError == null) R.string.error_update_report_failed else null
                        )
                    }
                }
            } catch (e: Exception) {
                val reason = e.localizedMessage?.takeIf { it.isNotBlank() }
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessageRes = if (reason != null) R.string.error_connection_issue else R.string.error_unknown,
                        errorArg = reason
                    )
                }
            }
        }
    }

    // Menghapus Laporan
    fun deleteReport(reportId: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    errorMessage = null,
                    errorMessageRes = null,
                    errorArg = null,
                    successMessage = null,
                    successMessageRes = null,
                    successArg = null
                )
            }
            try {
                val response = repository.deleteReport(reportId)
                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessageRes = R.string.success_report_deleted
                        )
                    }
                    loadMyReports()
                    loadHomeData()
                    onSuccess()
                } else {
                    val serverError = parseErrorMessage(response.errorBody()?.string())
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = serverError,
                            errorMessageRes = if (serverError == null) R.string.error_delete_report_failed else null
                        )
                    }
                }
            } catch (e: Exception) {
                val reason = e.localizedMessage?.takeIf { it.isNotBlank() }
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessageRes = if (reason != null) R.string.error_connection_issue else R.string.error_unknown,
                        errorArg = reason
                    )
                }
            }
        }
    }

    // Memuat Daftar Pengumuman Lingkungan
    fun loadAnnouncements(search: String? = null) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, errorMessageRes = null, errorArg = null)
            }
            try {
                val response = repository.getAnnouncements(search)
                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(announcements = response.body()?.data.orEmpty(), isLoading = false)
                    }
                } else {
                    val serverError = parseErrorMessage(response.errorBody()?.string())
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = serverError,
                            errorMessageRes = if (serverError == null) R.string.error_load_announcements else null
                        )
                    }
                }
            } catch (e: Exception) {
                val reason = e.localizedMessage?.takeIf { it.isNotBlank() }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessageRes = if (reason != null) R.string.error_connection_issue else R.string.error_unknown,
                        errorArg = reason
                    )
                }
            }
        }
    }

    // Menyimpan Tanda Terima Bukti Laporan Secara Manual dari Layar Detail (REQ-REP-07)
    fun saveManualReceipt(report: Report) {
        viewModelScope.launch {
            try {
                val stateSnapshot = _uiState.value
                val reportResponses = if (
                    stateSnapshot.selectedReport?.reportId == report.reportId &&
                    stateSnapshot.selectedReportResponses.isNotEmpty()
                ) {
                    stateSnapshot.selectedReportResponses
                } else {
                    report.responses.orEmpty()
                }
                val mappedResponses = reportResponses.map { item ->
                    ReceiptResponseItem(
                        senderName = item.admin?.name?.takeIf { it.isNotBlank() } ?: "Petugas",
                        message = item.message,
                        date = item.createdAt?.take(10)
                    )
                }

                val saved = withContext(Dispatchers.IO) {
                    saveReceiptFile(
                        reportId = report.reportId,
                        title = report.title,
                        category = report.category,
                        location = report.location,
                        status = report.status,
                        description = report.description,
                        photoPath = report.evidencePhoto,
                        responses = mappedResponses
                    )
                }
                val files = withContext(Dispatchers.IO) {
                    repository.getSavedLocalEvidences()
                }
                _uiState.update {
                    it.copy(
                        savedLocalFiles = files,
                        successMessageRes = R.string.success_receipt_saved,
                        successArg = saved.name
                    )
                }
            } catch (e: Exception) {
                val reason = e.localizedMessage?.takeIf { it.isNotBlank() }
                _uiState.update {
                    it.copy(
                        errorMessage = reason,
                        errorMessageRes = if (reason == null) R.string.error_unknown else null
                    )
                }
            }
        }
    }

    fun loadLocalEvidences() {
        _uiState.update { it.copy(savedLocalFiles = repository.getSavedLocalEvidences()) }
    }

    fun clearMessages() {
        _uiState.update {
            it.copy(
                errorMessage = null,
                errorMessageRes = null,
                errorArg = null,
                successMessage = null,
                successMessageRes = null,
                successArg = null
            )
        }
    }

    private fun saveReceiptFile(
        reportId: Int,
        title: String,
        category: String,
        location: String,
        status: String,
        description: String,
        photoPath: String? = null,
        responses: List<ReceiptResponseItem> = emptyList()
    ): File {
        val timestamp = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date())
        val responseBlock = if (responses.isEmpty()) {
            "Belum ada tanggapan petugas."
        } else {
            responses.joinToString("\n") { item ->
                val dateSuffix = item.date?.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""
                "- ${item.senderName}$dateSuffix: ${item.message}"
            }
        }
        val content = """
            === BUKTI LAPORAN SMART LAPOR ===
            ID Laporan : #$reportId
            Judul      : $title
            Kategori   : $category
            Lokasi     : $location
            Status     : $status
            Disimpan   : $timestamp
            Deskripsi  : $description

            --- Tanggapan Petugas ---
            $responseBlock
        """.trimIndent()

        return repository.saveReportReceiptLocally(
            reportId = reportId,
            content = content,
            photoPath = photoPath,
            title = title,
            category = category,
            location = location,
            status = status,
            description = description,
            savedAt = timestamp,
            responses = responses
        )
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