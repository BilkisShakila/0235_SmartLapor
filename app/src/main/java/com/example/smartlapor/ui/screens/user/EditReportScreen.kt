package com.example.smartlapor.ui.screens.user

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Title
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.smartlapor.R
import com.example.smartlapor.ui.components.EcoPrimaryButton
import com.example.smartlapor.ui.components.EcoTextField
import com.example.smartlapor.ui.theme.*
import com.example.smartlapor.ui.viewmodel.ReportViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditReportScreen(
    reportId: Int,
    reportViewModel: ReportViewModel,
    onNavigateBack: () -> Unit,
    onReportUpdated: () -> Unit
) {
    val uiState by reportViewModel.uiState.collectAsState()
    val report = uiState.selectedReport

    // Muat detail laporan dan kategori jika belum sesuai / kosong
    LaunchedEffect(reportId) {
        if (report == null || report.reportId != reportId) {
            reportViewModel.loadReportDetail(reportId)
        }
        if (uiState.categories.none { it != "Semua" }) {
            reportViewModel.loadHomeData()
        }
    }

    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var newPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var existingPhotoPath by remember { mutableStateOf<String?>(null) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var initialized by remember { mutableStateOf(false) }

    // Isi field otomatis saat data laporan berhasil dimuat
    LaunchedEffect(report) {
        if (report != null && report.reportId == reportId && !initialized) {
            title = report.title
            category = report.category
            location = report.location
            description = report.description
            existingPhotoPath = report.evidencePhoto
            initialized = true
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            newPhotoUri = uri
        }
    }

    // Kategori yang bisa dipilih (tanpa "Semua")
    val selectableCategories = remember(uiState.categories) {
        uiState.categories.filter { it != "Semua" }
    }

    val errorText = when {
        !uiState.errorMessage.isNullOrBlank() -> uiState.errorMessage
        uiState.errorMessageRes != null && uiState.errorArg != null ->
            stringResource(uiState.errorMessageRes!!, uiState.errorArg!!)
        uiState.errorMessageRes != null ->
            stringResource(uiState.errorMessageRes!!)
        else -> null
    }

    Scaffold(
        containerColor = CreamBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.edit_report_title),
                        color = ForestGreenDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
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
        if (uiState.isLoading && !initialized) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = ForestGreenDark)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                // Pesan Error
                if (!errorText.isNullOrBlank()) {
                    Surface(
                        color = StatusRejectedBg,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                    ) {
                        Text(
                            text = errorText,
                            color = StatusRejectedText,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Judul Laporan
                Text(
                    text = stringResource(R.string.label_report_title),
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                EcoTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (errorText != null) reportViewModel.clearMessages()
                    },
                    placeholder = stringResource(R.string.label_report_title),
                    leadingIcon = Icons.Outlined.Title
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Kategori (Dropdown)
                Text(
                    text = stringResource(R.string.label_report_category),
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = !categoryExpanded }
                ) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded)
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SageSurface,
                            unfocusedContainerColor = SageSurface,
                            focusedBorderColor = ForestGreenPrimary,
                            unfocusedBorderColor = SageSurface
                        ),
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        selectableCategories.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(text = item) },
                                onClick = {
                                    category = item
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Lokasi
                Text(
                    text = stringResource(R.string.label_report_location),
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                EcoTextField(
                    value = location,
                    onValueChange = {
                        location = it
                        if (errorText != null) reportViewModel.clearMessages()
                    },
                    placeholder = stringResource(R.string.label_report_location),
                    leadingIcon = Icons.Outlined.LocationOn
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Deskripsi
                Text(
                    text = stringResource(R.string.label_report_description),
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                EcoTextField(
                    value = description,
                    onValueChange = {
                        description = it
                        if (errorText != null) reportViewModel.clearMessages()
                    },
                    placeholder = stringResource(R.string.label_report_description),
                    leadingIcon = Icons.Outlined.Description,
                    singleLine = false,
                    minLines = 4
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Foto Bukti
                Text(
                    text = stringResource(R.string.edit_report_photo_label),
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                val photoModel: Any? = when {
                    newPhotoUri != null -> newPhotoUri
                    !existingPhotoPath.isNullOrBlank() -> {
                        val file = File(existingPhotoPath!!)
                        if (file.exists()) file else existingPhotoPath
                    }
                    else -> null
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(SageSurface)
                        .clickable { imagePickerLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (photoModel != null) {
                        AsyncImage(
                            model = photoModel,
                            contentDescription = stringResource(R.string.edit_report_photo_label),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Outlined.AddAPhoto,
                                contentDescription = null,
                                tint = ForestGreenPrimary,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.edit_report_no_photo),
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                TextButton(
                    onClick = { imagePickerLauncher.launch("image/*") },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(
                        text = stringResource(R.string.edit_report_change_photo),
                        color = ForestGreenPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                EcoPrimaryButton(
                    text = stringResource(R.string.edit_report_save_btn),
                    isLoading = uiState.isSubmitting,
                    onClick = {
                        reportViewModel.updateReport(
                            reportId = reportId,
                            title = title,
                            category = category,
                            location = location,
                            description = description,
                            newPhotoUri = newPhotoUri,
                            existingPhotoPath = existingPhotoPath,
                            onSuccess = onReportUpdated
                        )
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}