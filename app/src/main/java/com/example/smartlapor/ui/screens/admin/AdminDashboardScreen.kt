package com.example.smartlapor.ui.screens.admin

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.smartlapor.R
import com.example.smartlapor.data.model.Report
import com.example.smartlapor.ui.theme.*
import com.example.smartlapor.ui.viewmodel.ReportViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import androidx.compose.foundation.clickable

private val HeaderGradientStart = Color(0xFF1B4332)
private val HeaderGradientEnd = Color(0xFF2D6A4F)
private val HeaderMintSubtitle = Color(0xFFC8E6D5)
private val ProgressTrackColor = Color(0xFFE4EDE7)
private val ProgressFillColor = Color(0xFF2D9D68)
private val SubtleCardBorder = Color(0xFFE7EDE9)

@Composable
fun AdminDashboardScreen(
    reportViewModel: ReportViewModel,
    onReportClick: (Int) -> Unit,
    onNavigateToManageResponse: () -> Unit,
    onNavigateToManageCategory: () -> Unit,
    onNavigateToManageAnnouncement: () -> Unit,
    onNavigateToManageUser: () -> Unit,
    onLogoutClick: () -> Unit
) {
    val uiState by reportViewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedStatusFilter by remember { mutableStateOf("all") }

    val view = LocalView.current
    if (!view.isInEditMode) {
        DisposableEffect(view) {
            val window = view.context.findActivity()?.window
            val controller = window?.let { WindowCompat.getInsetsController(it, view) }
            val previousLightStatusBars = controller?.isAppearanceLightStatusBars
            controller?.isAppearanceLightStatusBars = false
            onDispose {
                if (previousLightStatusBars != null) {
                    controller.isAppearanceLightStatusBars = previousLightStatusBars
                }
            }
        }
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

    LaunchedEffect(Unit) {
        reportViewModel.loadFilteredReports()
    }

    LaunchedEffect(resolvedErrorMessage) {
        if (!resolvedErrorMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(resolvedErrorMessage)
            reportViewModel.clearMessages()
        }
    }

    val reports = uiState.reports
    val totalCount = reports.size
    val pendingCount = reports.count { normalizeStatusGroup(it.status) == "pending" }
    val progressCount = reports.count { normalizeStatusGroup(it.status) == "process" }
    val resolvedCount = reports.count { normalizeStatusGroup(it.status) == "done" }

    val filteredReports = remember(reports, selectedStatusFilter) {
        if (selectedStatusFilter == "all") {
            reports
        } else {
            reports.filter { normalizeStatusGroup(it.status) == selectedStatusFilter }
        }
    }

    val filterOptions = listOf(
        "all" to stringResource(R.string.admin_filter_all),
        "pending" to stringResource(R.string.status_pending),
        "process" to stringResource(R.string.status_in_progress),
        "done" to stringResource(R.string.status_resolved)
    )

    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Scaffold(
        containerColor = CreamBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding()
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = ForestGreenDark,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 28.dp + navBarBottom)
        ) {
            // 1. Header Gradasi Hijau + Kartu Progres Penyelesaian
            item {
                AdminGradientHeader(
                    resolvedCount = resolvedCount,
                    totalCount = totalCount,
                    onLogoutClick = onLogoutClick
                )
            }

            // 2. Grid 2x2 Statistik (bisa diketuk untuk filter cepat)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminStatCard(
                            label = stringResource(R.string.admin_stat_total),
                            count = totalCount,
                            icon = Icons.Outlined.Description,
                            bgColor = SageSurface,
                            borderColor = Color(0xFFD0DDD4),
                            iconBgColor = Color(0xFFCDE0D3),
                            textColor = ForestGreenDark,
                            isActive = false,
                            onClick = { selectedStatusFilter = "all" },
                            modifier = Modifier.weight(1f)
                        )
                        AdminStatCard(
                            label = stringResource(R.string.status_pending),
                            count = pendingCount,
                            icon = Icons.Outlined.Schedule,
                            bgColor = StatusPendingBg,
                            borderColor = Color(0xFFF0D493),
                            iconBgColor = Color(0xFFF8E0A6),
                            textColor = StatusPendingText,
                            isActive = selectedStatusFilter == "pending",
                            onClick = { selectedStatusFilter = "pending" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminStatCard(
                            label = stringResource(R.string.status_in_progress),
                            count = progressCount,
                            icon = Icons.Outlined.Sync,
                            bgColor = StatusProgressBg,
                            borderColor = Color(0xFFBCD4FC),
                            iconBgColor = Color(0xFFCCE0FE),
                            textColor = StatusProgressText,
                            isActive = selectedStatusFilter == "process",
                            onClick = { selectedStatusFilter = "process" },
                            modifier = Modifier.weight(1f)
                        )
                        AdminStatCard(
                            label = stringResource(R.string.status_resolved),
                            count = resolvedCount,
                            icon = Icons.Outlined.CheckCircle,
                            bgColor = StatusResolvedBg,
                            borderColor = Color(0xFFA7E7C5),
                            iconBgColor = Color(0xFFBDF2D6),
                            textColor = StatusResolvedText,
                            isActive = selectedStatusFilter == "done",
                            onClick = { selectedStatusFilter = "done" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 3. Menu Pengelolaan
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.admin_menu_title),
                        color = ForestGreenDark,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminMenuCard(
                            title = stringResource(R.string.admin_menu_reports),
                            subtitle = stringResource(R.string.admin_menu_reports_desc),
                            icon = Icons.Outlined.Forum,
                            iconBgColor = SageSurface,
                            iconTint = ForestGreenDark,
                            onClick = onNavigateToManageResponse,
                            modifier = Modifier.weight(1f)
                        )
                        AdminMenuCard(
                            title = stringResource(R.string.admin_menu_categories),
                            subtitle = stringResource(R.string.admin_menu_categories_desc),
                            icon = Icons.Outlined.Category,
                            iconBgColor = Color(0xFFE0F2F1),
                            iconTint = Color(0xFF0F6B66),
                            onClick = onNavigateToManageCategory,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminMenuCard(
                            title = stringResource(R.string.admin_menu_announcements),
                            subtitle = stringResource(R.string.admin_menu_announcements_desc),
                            icon = Icons.Outlined.Campaign,
                            iconBgColor = Color(0xFFFEF3C7),
                            iconTint = Color(0xFFB45309),
                            onClick = onNavigateToManageAnnouncement,
                            modifier = Modifier.weight(1f)
                        )
                        AdminMenuCard(
                            title = stringResource(R.string.admin_menu_users),
                            subtitle = stringResource(R.string.admin_menu_users_desc),
                            icon = Icons.Outlined.Group,
                            iconBgColor = Color(0xFFE6EEF6),
                            iconTint = Color(0xFF335472),
                            onClick = onNavigateToManageUser,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 4. Header Laporan Terbaru + Filter Chip Status (REQ-REP-06)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.admin_recent_reports),
                            color = ForestGreenDark,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.admin_see_all),
                            color = ForestGreenPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onNavigateToManageResponse)
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filterOptions, key = { it.first }) { (key, label) ->
                            AdminStatusFilterChip(
                                label = label,
                                selected = selectedStatusFilter == key,
                                onClick = { selectedStatusFilter = key }
                            )
                        }
                    }
                }
            }

            // 5. Daftar Laporan Masuk
            if (uiState.isLoading && reports.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = ForestGreenDark)
                    }
                }
            } else if (filteredReports.isEmpty()) {
                item {
                    Surface(
                        color = PureWhite,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, SubtleCardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (reports.isEmpty()) {
                                    stringResource(R.string.admin_empty_reports)
                                } else {
                                    stringResource(R.string.admin_empty_filtered)
                                },
                                color = TextSecondary,
                                fontSize = 14.sp
                            )
                            if (reports.isEmpty()) {
                                TextButton(onClick = { reportViewModel.loadFilteredReports() }) {
                                    Text(
                                        text = stringResource(R.string.history_retry),
                                        color = ForestGreenPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                items(filteredReports, key = { it.reportId }) { report ->
                    AdminReportItemCard(
                        report = report,
                        onClick = { onReportClick(report.reportId) },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminGradientHeader(
    resolvedCount: Int,
    totalCount: Int,
    onLogoutClick: () -> Unit
) {
    val progress = if (totalCount > 0) {
        (resolvedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        // Latar header gradasi hijau hutan
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 26.dp)
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(HeaderGradientStart, HeaderGradientEnd)
                    )
                )
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 46.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
                    ) {
                        Text(
                            text = stringResource(R.string.admin_role_badge),
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }

                    IconButton(
                        onClick = onLogoutClick,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = stringResource(R.string.btn_logout),
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = stringResource(R.string.admin_dashboard_title),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp
                    )
                    Text(
                        text = stringResource(R.string.admin_dashboard_subtitle),
                        color = HeaderMintSubtitle,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Kartu Progres Penyelesaian menumpuk di bagian bawah header
        Surface(
            color = PureWhite,
            shape = RoundedCornerShape(18.dp),
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, SubtleCardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 20.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.admin_progress_title),
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.admin_progress_count, resolvedCount, totalCount),
                        color = ForestGreenPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(ProgressTrackColor)
                ) {
                    if (progress > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(ProgressFillColor)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStatCard(
    label: String,
    count: Int,
    icon: ImageVector,
    bgColor: Color,
    borderColor: Color,
    iconBgColor: Color,
    textColor: Color,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = bgColor,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (isActive) 1.8.dp else 1.dp,
            color = if (isActive) textColor else borderColor
        ),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = count.toString(),
                    color = textColor,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = label,
                    color = textColor.copy(alpha = 0.9f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(iconBgColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun AdminMenuCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBgColor: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = PureWhite,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, SubtleCardBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(iconBgColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(19.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = title,
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        color = TextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = TextSecondary.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun AdminStatusFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = if (selected) ForestGreenDark else PureWhite,
        border = if (selected) null else BorderStroke(1.dp, Color(0xFFD5DFD9))
    ) {
        Text(
            text = label,
            color = if (selected) PureWhite else TextPrimary,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun AdminReportItemCard(
    report: Report,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = PureWhite,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, SubtleCardBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ReportThumbnail(photoPath = report.evidencePhoto)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(SageSurface)
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = report.category,
                            color = ForestGreenDark,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    DotStatusPill(status = report.status)
                }

                Text(
                    text = report.title,
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = report.location,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportThumbnail(photoPath: String?) {
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = photoPath) {
        value = withContext(Dispatchers.IO) {
            if (!photoPath.isNullOrBlank()) {
                decodeSampledBitmap(filePath = photoPath, reqWidth = 200, reqHeight = 200)
            } else {
                null
            }
        }
    }

    Box(
        modifier = Modifier
            .size(76.dp)
            .clip(RoundedCornerShape(12.dp))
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
                contentDescription = null,
                tint = ForestGreenPrimary,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun DotStatusPill(status: String) {
    val (labelRes, bgColor, textColor, dotColor) = when (normalizeStatusGroup(status)) {
        "process" -> Quad(
            R.string.status_in_progress,
            StatusProgressBg,
            StatusProgressText,
            Color(0xFF2563EB)
        )
        "done" -> Quad(
            R.string.status_resolved,
            StatusResolvedBg,
            StatusResolvedText,
            Color(0xFF16A34A)
        )
        "rejected" -> Quad(
            R.string.status_rejected,
            MaterialTheme.colorScheme.errorContainer,
            StatusRejectedText,
            Color(0xFFDC2626)
        )
        else -> Quad(
            R.string.status_pending,
            StatusPendingBg,
            StatusPendingText,
            Color(0xFFD97706)
        )
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bgColor)
            .padding(horizontal = 9.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(dotColor, CircleShape)
        )
        Text(
            text = stringResource(labelRes),
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

private data class Quad<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)

private fun normalizeStatusGroup(rawStatus: String): String {
    return when (rawStatus.lowercase()) {
        "in_progress", "process", "diproses" -> "process"
        "resolved", "done", "selesai" -> "done"
        "rejected", "ditolak" -> "rejected"
        else -> "pending"
    }
}

private fun decodeSampledBitmap(filePath: String, reqWidth: Int, reqHeight: Int): ImageBitmap? {
    return try {
        val file = File(filePath)
        if (!file.exists()) return null

        val boundsOptions = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeFile(file.absolutePath, boundsOptions)

        var inSampleSize = 1
        if (boundsOptions.outHeight > reqHeight || boundsOptions.outWidth > reqWidth) {
            val halfHeight = boundsOptions.outHeight / 2
            val halfWidth = boundsOptions.outWidth / 2
            while (
                halfHeight / inSampleSize >= reqHeight &&
                halfWidth / inSampleSize >= reqWidth
            ) {
                inSampleSize *= 2
            }
        }

        val decodeOptions = BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
        }
        BitmapFactory.decodeFile(file.absolutePath, decodeOptions)?.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}