package com.example.smartlapor.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartlapor.R
import com.example.smartlapor.data.model.Report
import com.example.smartlapor.ui.components.StatusBadge
import com.example.smartlapor.ui.theme.*
import com.example.smartlapor.ui.viewmodel.ReportViewModel

@OptIn(ExperimentalMaterial3Api::class)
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

    LaunchedEffect(Unit) {
        reportViewModel.loadFilteredReports()
    }

    val reports = uiState.reports
    val totalCount = reports.size
    val pendingCount = reports.count { it.status.lowercase() in listOf("pending", "menunggu", "terkirim") }
    val progressCount = reports.count { it.status.lowercase() in listOf("in_progress", "process", "diproses") }
    val resolvedCount = reports.count { it.status.lowercase() in listOf("resolved", "done", "selesai") }

    Scaffold(
        containerColor = CreamBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.admin_dashboard_title),
                            color = ForestGreenDark,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        )
                        Text(
                            text = stringResource(R.string.admin_dashboard_subtitle),
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onLogoutClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = stringResource(R.string.btn_logout),
                            tint = StatusRejectedText
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CreamBackground
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp)
        ) {
            // 1. Kartu Ringkasan Statistik
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminStatCard(
                        label = stringResource(R.string.admin_stat_total),
                        count = totalCount,
                        bgColor = SageSurface,
                        textColor = ForestGreenDark,
                        modifier = Modifier.weight(1f)
                    )
                    AdminStatCard(
                        label = stringResource(R.string.status_pending),
                        count = pendingCount,
                        bgColor = StatusPendingBg,
                        textColor = StatusPendingText,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminStatCard(
                        label = stringResource(R.string.status_in_progress),
                        count = progressCount,
                        bgColor = StatusProgressBg,
                        textColor = StatusProgressText,
                        modifier = Modifier.weight(1f)
                    )
                    AdminStatCard(
                        label = stringResource(R.string.status_resolved),
                        count = resolvedCount,
                        bgColor = StatusResolvedBg,
                        textColor = StatusResolvedText,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 2. Menu Pengelolaan
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.admin_menu_title),
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminMenuCard(
                        title = stringResource(R.string.admin_menu_reports),
                        icon = Icons.Outlined.Forum,
                        onClick = onNavigateToManageResponse,
                        modifier = Modifier.weight(1f)
                    )
                    AdminMenuCard(
                        title = stringResource(R.string.admin_menu_categories),
                        icon = Icons.Outlined.Category,
                        onClick = onNavigateToManageCategory,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminMenuCard(
                        title = stringResource(R.string.admin_menu_announcements),
                        icon = Icons.Outlined.Campaign,
                        onClick = onNavigateToManageAnnouncement,
                        modifier = Modifier.weight(1f)
                    )
                    AdminMenuCard(
                        title = stringResource(R.string.admin_menu_users),
                        icon = Icons.Outlined.Group,
                        onClick = onNavigateToManageUser,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 3. Header Laporan Terbaru
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.admin_recent_reports),
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // 4. Daftar Laporan Masuk
            if (uiState.isLoading) {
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
            } else if (reports.isEmpty()) {
                item {
                    Surface(
                        color = PureWhite,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.admin_empty_reports),
                            color = TextSecondary,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                items(reports, key = { it.reportId }) { report ->
                    AdminReportItemCard(
                        report = report,
                        onClick = { onReportClick(report.reportId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminStatCard(
    label: String,
    count: Int,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(
                text = count.toString(),
                color = textColor,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                color = textColor.copy(alpha = 0.85f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun AdminMenuCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = PureWhite,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 2.dp,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(SageSurface, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ForestGreenDark,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AdminReportItemCard(
    report: Report,
    onClick: () -> Unit
) {
    Surface(
        color = PureWhite,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = report.category,
                    color = ForestGreenPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                StatusBadge(status = report.status)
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