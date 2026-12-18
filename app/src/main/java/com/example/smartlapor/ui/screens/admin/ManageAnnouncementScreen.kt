package com.example.smartlapor.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Campaign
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
import com.example.smartlapor.data.model.Announcement
import com.example.smartlapor.data.model.AnnouncementRequest
import com.example.smartlapor.ui.theme.*
import com.example.smartlapor.ui.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageAnnouncementScreen(
    adminViewModel: AdminViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by adminViewModel.uiState.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    var showFormDialog by remember { mutableStateOf(false) }
    var editingAnnouncement by remember { mutableStateOf<Announcement?>(null) }
    var deletingAnnouncement by remember { mutableStateOf<Announcement?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        adminViewModel.loadAnnouncements()
    }

    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            adminViewModel.clearMessages()
        }
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            adminViewModel.clearMessages()
        }
    }

    Scaffold(
        containerColor = CreamBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.admin_ann_title),
                        color = ForestGreenDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.admin_ann_back),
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
                    editingAnnouncement = null
                    showFormDialog = true
                },
                containerColor = ForestGreenDark,
                contentColor = PureWhite
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.admin_ann_add))
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
        ) {
            // Search Bar (REQ-ANN-05)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    adminViewModel.loadAnnouncements(it)
                },
                placeholder = { Text(stringResource(R.string.admin_ann_search_hint)) },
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

            Spacer(modifier = Modifier.height(6.dp))

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ForestGreenDark)
                }
            } else if (uiState.announcements.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isBlank()) {
                            stringResource(R.string.admin_ann_empty)
                        } else {
                            stringResource(R.string.admin_ann_not_found)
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
                    items(uiState.announcements, key = { it.id }) { announcement ->
                        AnnouncementItemCard(
                            announcement = announcement,
                            onEditClick = {
                                editingAnnouncement = announcement
                                showFormDialog = true
                            },
                            onDeleteClick = {
                                deletingAnnouncement = announcement
                            }
                        )
                    }
                }
            }
        }
    }

    // Dialog Tambah / Ubah Pengumuman (REQ-ANN-01 & REQ-ANN-03)
    if (showFormDialog) {
        AnnouncementFormDialog(
            initialAnnouncement = editingAnnouncement,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showFormDialog = false },
            onSubmit = { request ->
                val target = editingAnnouncement
                if (target == null) {
                    adminViewModel.createAnnouncement(request) {
                        showFormDialog = false
                    }
                } else {
                    adminViewModel.updateAnnouncement(target.id, request) {
                        showFormDialog = false
                    }
                }
            }
        )
    }

    // Dialog Konfirmasi Hapus (REQ-ANN-04)
    deletingAnnouncement?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingAnnouncement = null },
            title = { Text(stringResource(R.string.admin_ann_delete), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.admin_ann_delete_confirm, target.title)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        adminViewModel.deleteAnnouncement(target.id) {
                            deletingAnnouncement = null
                        }
                    }
                ) {
                    Text(
                        text = stringResource(R.string.admin_ann_btn_confirm_delete),
                        color = StatusRejectedText,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingAnnouncement = null }) {
                    Text(stringResource(R.string.admin_ann_btn_cancel), color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun AnnouncementItemCard(
    announcement: Announcement,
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
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = SageSurface,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Campaign,
                                contentDescription = null,
                                tint = ForestGreenDark,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = announcement.title,
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row {
                    IconButton(onClick = onEditClick, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.admin_ann_edit),
                            tint = ForestGreenPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDeleteClick, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = stringResource(R.string.admin_ann_delete),
                            tint = StatusRejectedText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = announcement.content,
                color = TextPrimary,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
            announcement.publishDate?.takeIf { it.isNotBlank() }?.let { date ->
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
private fun AnnouncementFormDialog(
    initialAnnouncement: Announcement?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (AnnouncementRequest) -> Unit
) {
    var title by remember { mutableStateOf(initialAnnouncement?.title ?: "") }
    var content by remember { mutableStateOf(initialAnnouncement?.content ?: "") }
    var publishDate by remember { mutableStateOf(initialAnnouncement?.publishDate ?: "") }
    var showValidationError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialAnnouncement == null) {
                    stringResource(R.string.admin_ann_add)
                } else {
                    stringResource(R.string.admin_ann_edit)
                },
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        showValidationError = false
                    },
                    label = { Text(stringResource(R.string.admin_ann_label_title)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = {
                        content = it
                        showValidationError = false
                    },
                    label = { Text(stringResource(R.string.admin_ann_label_content)) },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = publishDate,
                    onValueChange = { publishDate = it },
                    label = { Text(stringResource(R.string.admin_ann_label_date)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (showValidationError) {
                    Text(
                        text = stringResource(R.string.admin_ann_err_empty),
                        color = StatusRejectedText,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank() || content.isBlank()) {
                        showValidationError = true
                    } else {
                        onSubmit(
                            AnnouncementRequest(
                                title = title.trim(),
                                content = content.trim(),
                                publishDate = publishDate.trim().takeIf { it.isNotBlank() }
                            )
                        )
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreenDark)
            ) {
                Text(
                    if (isSubmitting) {
                        stringResource(R.string.admin_ann_btn_saving)
                    } else {
                        stringResource(R.string.admin_ann_btn_save)
                    }
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.admin_ann_btn_cancel), color = TextSecondary)
            }
        }
    )
}