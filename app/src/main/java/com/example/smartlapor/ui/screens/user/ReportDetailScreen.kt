package com.example.smartlapor.ui.screens.user

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartlapor.R
import com.example.smartlapor.data.model.Report
import com.example.smartlapor.data.model.ReportResponse
import com.example.smartlapor.ui.theme.*
import com.example.smartlapor.ui.viewmodel.AdminViewModel
import com.example.smartlapor.ui.viewmodel.ReportViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportDetailScreen(
    reportId: Int,
    reportViewModel: ReportViewModel,
    onNavigateBack: () -> Unit,
    onEditClick: (Int) -> Unit,
    isAdmin: Boolean = false,
    adminViewModel: AdminViewModel? = null
) {
    val uiState by reportViewModel.uiState.collectAsState()
    val adminUiState = adminViewModel?.uiState?.collectAsState()?.value
    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val successMessageRes = uiState.successMessageRes
    val successArg = uiState.successArg
    val resolvedSuccessMessage = uiState.successMessage ?: if (successMessageRes != null) {
        if (successArg != null) {
            stringResource(successMessageRes, successArg)
        } else {
            stringResource(successMessageRes)
        }
    } else {
        null
    }

    val errorMessageRes = uiState.errorMessageRes
    val errorArg = uiState.errorArg
    val resolvedErrorMessage = uiState.errorMessage ?: if (errorMessageRes != null) {
        if (errorArg != null) {
            stringResource(errorMessageRes, errorArg)
        } else {
            stringResource(errorMessageRes)
        }
    } else {
        null
    }

    val adminSuccessMessage = adminUiState?.successMessage
    val adminErrorMessage = adminUiState?.errorMessage

    LaunchedEffect(reportId) {
        reportViewModel.loadReportDetail(reportId)
    }

    LaunchedEffect(resolvedSuccessMessage) {
        if (!resolvedSuccessMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(resolvedSuccessMessage)
            reportViewModel.clearMessages()
        }
    }

    LaunchedEffect(resolvedErrorMessage) {
        if (!resolvedErrorMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(resolvedErrorMessage)
            reportViewModel.clearMessages()
        }
    }

    LaunchedEffect(adminSuccessMessage, adminErrorMessage) {
        if (adminViewModel != null) {
            if (!adminSuccessMessage.isNullOrBlank()) {
                snackbarHostState.showSnackbar(adminSuccessMessage)
                adminViewModel.clearMessages()
            }
            if (!adminErrorMessage.isNullOrBlank()) {
                snackbarHostState.showSnackbar(adminErrorMessage)
                adminViewModel.clearMessages()
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.dialog_delete_title),
                    fontWeight = FontWeight.Bold,
                    color = ForestGreenDark
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.dialog_delete_msg),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        reportViewModel.deleteReport(reportId) {
                            onNavigateBack()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(text = stringResource(R.string.btn_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(
                        text = stringResource(R.string.btn_cancel),
                        color = ForestGreenDark
                    )
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    Scaffold(
        containerColor = CreamBackground,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = ForestGreenDark,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.title_report_detail),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreenDark
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = ForestGreenDark
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CreamBackground
                )
            )
        }
    ) { paddingValues ->
        val report = uiState.selectedReport

        when {
            uiState.isLoading && report == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ForestGreenPrimary)
                }
            }

            report == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    ) {
                        Text(
                            text = resolvedErrorMessage ?: stringResource(R.string.report_not_found),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { reportViewModel.loadReportDetail(reportId) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ForestGreenPrimary
                            )
                        ) {
                            Text(text = stringResource(R.string.history_retry))
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .consumeWindowInsets(paddingValues)
                        .imePadding()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp)
                ) {
                    // 1. Foto Bukti Laporan
                    item {
                        DetailEvidenceImage(photoPath = report.evidencePhoto)
                    }

                    // 2. Kartu Informasi Utama
                    item {
                        ReportMainInfoCard(report = report)
                    }

                    // 3. Panel Verifikasi & Ubah Status (Khusus Admin - SRS REQ-REP-04)
                    if (isAdmin && adminViewModel != null) {
                        item {
                            AdminStatusVerificationCard(
                                currentStatus = report.status,
                                isSubmitting = adminUiState?.isSubmitting == true,
                                onUpdateStatus = { newStatus, note, onSuccess ->
                                    adminViewModel.updateReportStatus(
                                        reportId = report.reportId,
                                        status = newStatus,
                                        note = note
                                    ) {
                                        onSuccess()
                                        reportViewModel.loadReportDetail(reportId)
                                        reportViewModel.loadFilteredReports()
                                    }
                                }
                            )
                        }
                    }

                    // 4. Tombol Aksi Masyarakat (Simpan Bukti, serta Ubah & Hapus jika status pending)
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { reportViewModel.saveManualReceipt(report) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ForestGreenPrimary),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = ForestGreenDark
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.btn_save_local_evidence),
                                    fontWeight = FontWeight.SemiBold
                                )
                                val isEditable = report.status.lowercase() in listOf("pending", "menunggu", "terkirim")
                                if (!isAdmin && isEditable) {

                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = { onEditClick(report.reportId) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ForestGreenPrimary
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.btn_edit),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }

                                    Button(
                                        onClick = { showDeleteDialog = true },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.error
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.btn_delete),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5. Judul Bagian Tanggapan Petugas
                    item {
                        Text(
                            text = stringResource(R.string.section_officer_response),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreenDark,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }

                    // 6. Daftar Tanggapan Petugas
                    if (uiState.selectedReportResponses.isEmpty()) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = stringResource(R.string.empty_officer_response),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(
                            items = uiState.selectedReportResponses,
                            key = { it.id }
                        ) { responseItem ->
                            OfficerResponseCard(item = responseItem)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStatusVerificationCard(
    currentStatus: String,
    isSubmitting: Boolean,
    onUpdateStatus: (status: String, note: String, onSuccess: () -> Unit) -> Unit
) {
    val normalizedCurrent = when (currentStatus.lowercase()) {
        "in_progress", "process", "diproses" -> "process"
        "resolved", "done", "selesai" -> "done"
        else -> ""
    }
    var selectedStatus by remember(currentStatus) { mutableStateOf(normalizedCurrent) }
    var noteText by remember { mutableStateOf("") }
    var showSelectionError by remember { mutableStateOf(false) }
    var noteErrorRes by remember { mutableStateOf<Int?>(null) }

    val currentNoteErrorRes = noteErrorRes

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.admin_status_section_title),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = ForestGreenDark
            )

            Text(
                text = stringResource(R.string.admin_status_label_select),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = selectedStatus == "process",
                    onClick = {
                        selectedStatus = "process"
                        showSelectionError = false
                    },
                    label = { Text(stringResource(R.string.status_in_progress)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StatusProgressBg,
                        selectedLabelColor = StatusProgressText
                    )
                )
                FilterChip(
                    selected = selectedStatus == "done",
                    onClick = {
                        selectedStatus = "done"
                        showSelectionError = false
                    },
                    label = { Text(stringResource(R.string.status_resolved)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StatusResolvedBg,
                        selectedLabelColor = StatusResolvedText
                    )
                )
            }

            if (showSelectionError) {
                Text(
                    text = stringResource(R.string.admin_status_err_select),
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp
                )
            }

            OutlinedTextField(
                value = noteText,
                onValueChange = { input ->
                    val limited = input.take(300)
                    noteText = limited
                    if (noteErrorRes != null) {
                        noteErrorRes = validateAdminNote(limited)
                    }
                },
                label = { Text(stringResource(R.string.admin_status_label_note)) },
                isError = currentNoteErrorRes != null,
                supportingText = {
                    if (currentNoteErrorRes != null) {
                        Text(
                            text = stringResource(currentNoteErrorRes),
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp
                        )
                    } else {
                        Text(
                            text = "${noteText.length}/300",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val isStatusValid = selectedStatus.isNotBlank()
                    val noteErr = validateAdminNote(noteText)
                    showSelectionError = !isStatusValid
                    noteErrorRes = noteErr

                    if (isStatusValid && noteErr == null) {
                        onUpdateStatus(
                            selectedStatus,
                            noteText.trim()
                        ) {
                            noteText = ""
                            showSelectionError = false
                            noteErrorRes = null
                        }
                    }
                },
                enabled = !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreenDark)
            ) {
                Text(
                    text = if (isSubmitting) {
                        stringResource(R.string.admin_status_btn_saving)
                    } else {
                        stringResource(R.string.admin_status_btn_save)
                    },
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private fun validateAdminNote(raw: String): Int? {
    val trimmed = raw.trim()
    return when {
        trimmed.isEmpty() -> R.string.admin_status_err_note_empty
        trimmed.length < 5 || trimmed.count { it.isLetter() } < 3 -> R.string.admin_status_err_note_invalid
        else -> null
    }
}

@Composable
private fun DetailEvidenceImage(photoPath: String?) {
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = photoPath) {
        value = withContext(Dispatchers.IO) {
            if (!photoPath.isNullOrBlank()) {
                try {
                    val file = File(photoPath)
                    if (file.exists()) {
                        BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                    } else null
                } catch (_: Exception) {
                    null
                }
            } else null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(SageSurface),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!,
                contentDescription = stringResource(R.string.cd_evidence_photo),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Outlined.ReportProblem,
                contentDescription = stringResource(R.string.cd_evidence_photo),
                tint = ForestGreenPrimary,
                modifier = Modifier.size(48.dp)
            )
        }
    }
}

@Composable
private fun ReportMainInfoCard(report: Report) {
    val (statusLabelRes, statusBg, statusText) = when (report.status.lowercase()) {
        "process", "in_progress", "diproses" -> Triple(
            R.string.status_in_progress,
            StatusProgressBg,
            StatusProgressText
        )
        "done", "resolved", "selesai" -> Triple(
            R.string.status_resolved,
            StatusResolvedBg,
            StatusResolvedText
        )
        "rejected", "ditolak" -> Triple(
            R.string.status_rejected,
            MaterialTheme.colorScheme.errorContainer,
            StatusRejectedText
        )
        else -> Triple(
            R.string.status_pending,
            StatusPendingBg,
            StatusPendingText
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SageSurface)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = report.category,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ForestGreenDark
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(statusBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = stringResource(statusLabelRes),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = statusText
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = report.title,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = ForestGreenDark
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = stringResource(R.string.cd_location),
                    tint = ForestGreenPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = report.location,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!report.createdAt.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = stringResource(R.string.label_report_date),
                        tint = ForestGreenPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = report.createdAt.take(10),
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.label_description_section),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = ForestGreenDark
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = report.description,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun OfficerResponseCard(item: ReportResponse) {
    Surface(
        color = PureWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = null,
                        tint = ForestGreenPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = item.admin?.name?.takeIf { it.isNotBlank() }
                            ?: stringResource(R.string.label_admin_fallback),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreenDark
                    )
                }

                if (!item.createdAt.isNullOrBlank()) {
                    Text(
                        text = item.createdAt.take(10),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = item.message,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 19.sp
            )
        }
    }
}