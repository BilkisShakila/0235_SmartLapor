package com.example.smartlapor.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartlapor.R
import com.example.smartlapor.data.model.ReportResponse
import com.example.smartlapor.ui.theme.*
import com.example.smartlapor.ui.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageResponseScreen(
    adminViewModel: AdminViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by adminViewModel.uiState.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    var showFormDialog by remember { mutableStateOf(false) }
    var editingResponse by remember { mutableStateOf<ReportResponse?>(null) }
    var deletingResponse by remember { mutableStateOf<ReportResponse?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        adminViewModel.loadResponses()
    }

    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            adminViewModel.clearMessages()
        }
        if (!showFormDialog) {
            uiState.errorMessage?.let {
                snackbarHostState.showSnackbar(it)
                adminViewModel.clearMessages()
            }
        }
    }

    Scaffold(
        containerColor = CreamBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.admin_res_title),
                        color = ForestGreenDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.admin_res_back),
                            tint = ForestGreenDark
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CreamBackground)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingResponse = null
                    showFormDialog = true
                },
                containerColor = ForestGreenDark,
                contentColor = PureWhite
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.admin_res_add))
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
        ) {
            // Search Bar (REQ-RES-05)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    adminViewModel.loadResponses(it)
                },
                placeholder = { Text(stringResource(R.string.admin_res_search_hint)) },
                leadingIcon = {
                    Icon(Icons.Outlined.Search, contentDescription = null, tint = TextSecondary)
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = PureWhite,
                    unfocusedContainerColor = PureWhite,
                    focusedBorderColor = ForestGreenPrimary,
                    unfocusedBorderColor = SageSurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            if (!uiState.isLoading && uiState.responses.isNotEmpty()) {
                Text(
                    text = "${uiState.responses.size} ${stringResource(R.string.admin_res_title)}",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ForestGreenDark)
                }
            } else if (uiState.responses.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isBlank()) {
                            stringResource(R.string.admin_res_empty)
                        } else {
                            stringResource(R.string.admin_res_not_found)
                        },
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 88.dp)
                ) {
                    items(uiState.responses, key = { it.id }) { response ->
                        ResponseItemCard(
                            response = response,
                            onEditClick = {
                                editingResponse = response
                                showFormDialog = true
                            },
                            onDeleteClick = {
                                deletingResponse = response
                            }
                        )
                    }
                }
            }
        }
    }

    // Dialog Tambah / Ubah Tanggapan (REQ-RES-01 & REQ-RES-03)
    if (showFormDialog) {
        ResponseFormDialog(
            initialResponse = editingResponse,
            isSubmitting = uiState.isSubmitting,
            externalError = uiState.errorMessage,
            onClearError = { adminViewModel.clearMessages() },
            onDismiss = {
                adminViewModel.clearMessages()
                showFormDialog = false
            },
            onSubmit = { reportId, content, statusUpdate ->
                val target = editingResponse
                if (target == null) {
                    adminViewModel.createResponse(reportId, content, statusUpdate) {
                        showFormDialog = false
                    }
                } else {
                    adminViewModel.updateResponse(target.id, reportId, content) {
                        showFormDialog = false
                    }
                }
            }
        )
    }

    // Dialog Konfirmasi Hapus (REQ-RES-04)
    deletingResponse?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingResponse = null },
            title = { Text(stringResource(R.string.admin_res_delete), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.admin_res_delete_confirm, target.reportId)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        adminViewModel.deleteResponse(target.id) {
                            deletingResponse = null
                        }
                    }
                ) {
                    Text(
                        text = stringResource(R.string.admin_res_btn_confirm_delete),
                        color = StatusRejectedText,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingResponse = null }) {
                    Text(stringResource(R.string.admin_res_btn_cancel), color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun ResponseItemCard(
    response: ReportResponse,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Surface(
        color = PureWhite,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = SageSurface,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.admin_res_report_badge, response.reportId),
                        color = ForestGreenDark,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Row {
                    IconButton(onClick = onEditClick, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.admin_res_edit),
                            tint = ForestGreenPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDeleteClick, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = stringResource(R.string.admin_res_delete),
                            tint = StatusRejectedText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = response.message,
                color = TextPrimary,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
            response.createdAt?.let { date ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = date,
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun ResponseFormDialog(
    initialResponse: ReportResponse?,
    isSubmitting: Boolean,
    externalError: String? = null,
    onClearError: () -> Unit = {},
    onDismiss: () -> Unit,
    onSubmit: (reportId: Int, content: String, statusUpdate: String) -> Unit
) {
    val errReportIdText = stringResource(R.string.admin_res_err_report_id)
    val errContentEmptyText = stringResource(R.string.admin_res_err_content_empty)
    val labelContentText = stringResource(R.string.admin_res_label_content)
    val btnCancelText = stringResource(R.string.admin_res_btn_cancel)
    val btnSavingText = stringResource(R.string.admin_res_btn_saving)
    val btnSaveText = stringResource(R.string.admin_res_btn_save)

    var reportIdText by remember { mutableStateOf(initialResponse?.reportId?.toString() ?: "") }
    var content by remember { mutableStateOf(initialResponse?.message ?: "") }
    var selectedStatus by remember { mutableStateOf("in_progress") }
    var localError by remember { mutableStateOf<String?>(null) }

    val multiSpaceRegex = remember { Regex("\\s+") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialResponse == null) {
                    stringResource(R.string.admin_res_add)
                } else {
                    stringResource(R.string.admin_res_edit)
                },
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = reportIdText,
                    onValueChange = {
                        reportIdText = it.filter { ch -> ch.isDigit() }.take(9)
                        localError = null
                        onClearError()
                    },
                    label = { Text(stringResource(R.string.admin_res_label_report_id)) },
                    singleLine = true,
                    enabled = initialResponse == null,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { input ->
                        content = input.take(500)
                        localError = null
                        onClearError()
                    },
                    label = { Text(labelContentText) },
                    supportingText = { Text("${content.length}/500 (min. 5)") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )

                // Pilihan status hanya saat Tambah Tanggapan (sesuai backend createResponse)
                if (initialResponse == null) {
                    Text(
                        text = stringResource(R.string.admin_status_label_select),
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedStatus == "in_progress",
                            onClick = {
                                selectedStatus = "in_progress"
                                localError = null
                                onClearError()
                            },
                            label = { Text(stringResource(R.string.status_in_progress)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = StatusProgressBg,
                                selectedLabelColor = StatusProgressText
                            )
                        )
                        FilterChip(
                            selected = selectedStatus == "resolved",
                            onClick = {
                                selectedStatus = "resolved"
                                localError = null
                                onClearError()
                            },
                            label = { Text(stringResource(R.string.status_resolved)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = StatusResolvedBg,
                                selectedLabelColor = StatusResolvedText
                            )
                        )
                    }
                }

                val errMsg = localError ?: externalError
                if (!errMsg.isNullOrBlank()) {
                    Text(
                        text = errMsg,
                        color = StatusRejectedText,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedId = reportIdText.toIntOrNull()
                    val cleanedContent = content.trim().replace(multiSpaceRegex, " ")
                    val unchanged = initialResponse != null &&
                            cleanedContent == initialResponse.message.trim().replace(multiSpaceRegex, " ")

                    when {
                        parsedId == null || parsedId <= 0 -> {
                            localError = errReportIdText
                        }
                        cleanedContent.isBlank() -> {
                            localError = errContentEmptyText
                        }
                        cleanedContent.length < 5 -> {
                            localError = "$labelContentText (min. 5)"
                        }
                        unchanged -> {
                            localError = btnCancelText
                        }
                        else -> {
                            onClearError()
                            onSubmit(parsedId, cleanedContent, selectedStatus)
                        }
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreenDark)
            ) {
                Text(if (isSubmitting) btnSavingText else btnSaveText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(btnCancelText, color = TextSecondary)
            }
        }
    )
}