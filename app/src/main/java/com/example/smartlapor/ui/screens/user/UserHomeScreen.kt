package com.example.smartlapor.ui.screens.user

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartlapor.data.model.Announcement
import com.example.smartlapor.data.model.Report
import com.example.smartlapor.ui.components.StatusBadge
import com.example.smartlapor.ui.navigation.Screen
import com.example.smartlapor.ui.theme.*
import com.example.smartlapor.ui.viewmodel.ReportViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun UserHomeScreen(
    reportViewModel: ReportViewModel,
    onCreateReportClick: () -> Unit,
    onReportClick: (Int) -> Unit,
    onNavigateTab: (String) -> Unit
) {
    val uiState by reportViewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Ambil data profil, laporan, & pengumuman saat halaman dibuka
    LaunchedEffect(Unit) {
        reportViewModel.loadHomeData()
    }

    // Tampilkan pesan sukses (misal setelah kirim laporan baru)
    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            reportViewModel.clearMessages()
        }
    }

    Scaffold(
        containerColor = CreamBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreateReportClick,
                shape = CircleShape,
                containerColor = ForestGreenDark,
                contentColor = PureWhite,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Buat Laporan",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Lapor",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        bottomBar = {
            UserBottomNavBar(
                currentRoute = Screen.UserHome.route,
                onNavigateTab = onNavigateTab
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            // 1. Header Terang: Smart Lapor + Sapaan + Ikon Lonceng (Pintasan Info)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Smart Lapor",
                            color = ForestGreenDark,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        val displayName = uiState.currentUser?.name
                            ?.takeIf { it.isNotBlank() }
                            ?: "Warga"
                        Text(
                            text = "Halo, $displayName",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    }

                    IconButton(onClick = { onNavigateTab(Screen.Announcements.route) }) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Info Lingkungan",
                            tint = ForestGreenDark,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            // 2. Kartu Hero Pengumuman Lingkungan Terbaru
            item {
                AnnouncementHeroCard(
                    announcement = uiState.announcements.firstOrNull(),
                    onClick = { onNavigateTab(Screen.Announcements.route) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // 3. Search Bar Putih Pill dengan Bayangan Halus
            item {
                HomePillSearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = { reportViewModel.updateSearchQuery(it) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            // 4. Filter Chip Kategori Horizontal
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(reportViewModel.reportCategories) { category ->
                        val isSelected = uiState.selectedCategory == category
                        Surface(
                            onClick = { reportViewModel.updateSelectedCategory(category) },
                            shape = CircleShape,
                            color = if (isSelected) ForestGreenDark else PureWhite,
                            border = if (isSelected) null else BorderStroke(1.dp, Color(0xFFD4DCD5))
                        ) {
                            Text(
                                text = category,
                                color = if (isSelected) PureWhite else TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }

            // 5. Judul Bagian "Laporan Terkini" + Tombol Refresh
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Laporan Terkini",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = { reportViewModel.loadHomeData() },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Muat ulang",
                            tint = ForestGreenPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Banner Error (jika koneksi server gagal)
            if (!uiState.errorMessage.isNullOrBlank()) {
                item {
                    Surface(
                        color = StatusRejectedBg.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = uiState.errorMessage ?: "",
                                color = StatusRejectedText,
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { reportViewModel.loadHomeData() }) {
                                Text(
                                    text = "Coba Lagi",
                                    color = StatusRejectedText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // 6. Daftar Kartu Laporan Terkini
            if (uiState.isLoading && uiState.reports.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = ForestGreenDark)
                    }
                }
            } else if (uiState.reports.isEmpty()) {
                item {
                    Surface(
                        color = PureWhite,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, Color(0xFFE6ECE7)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Eco,
                                contentDescription = null,
                                tint = ForestGreenPrimary,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Belum ada laporan ditemukan",
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tekan tombol + Lapor di kanan bawah untuk melaporkan masalah lingkungan sekitar.",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            } else {
                items(
                    items = uiState.reports,
                    key = { it.reportId }
                ) { report ->
                    ReportListCard(
                        report = report,
                        onClick = { onReportClick(report.reportId) },
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AnnouncementHeroCard(
    announcement: Announcement?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = ForestGreenDark,
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 4.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Aksen Lingkaran Halus + Ikon Kalender Daun di Pojok Kanan Atas
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(116.dp)
                    .offset(x = 18.dp, y = (-16).dp)
                    .clip(CircleShape)
                    .background(PureWhite.copy(alpha = 0.08f))
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = Color(0xFFD5E3D6),
                        shape = CircleShape
                    ) {
                        Text(
                            text = "INFO LINGKUNGAN",
                            color = ForestGreenDark,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = announcement?.title ?: "Info & Pengumuman Lingkungan",
                        color = PureWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 23.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    val subtitle = when {
                        announcement == null -> "Ketuk untuk melihat pengumuman terbaru dari petugas."
                        !announcement.publishDate.isNullOrBlank() ->
                            announcement.publishDate.take(10) + " • Ketuk untuk selengkapnya"
                        else -> announcement.content
                    }

                    Text(
                        text = subtitle,
                        color = PureWhite.copy(alpha = 0.80f),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(PureWhite.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = null,
                        tint = Color(0xFFD5E3D6),
                        modifier = Modifier.size(30.dp)
                    )
                    Icon(
                        imageVector = Icons.Outlined.Eco,
                        contentDescription = null,
                        tint = Color(0xFF81C784),
                        modifier = Modifier
                            .size(16.dp)
                            .align(Alignment.BottomEnd)
                            .padding(2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomePillSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = PureWhite,
        shape = CircleShape,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, Color(0xFFE7EDE8)),
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Cari laporan",
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "Cari laporan...",
                        color = TextSecondary.copy(alpha = 0.85f),
                        fontSize = 14.sp
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = TextPrimary,
                        fontSize = 14.sp
                    ),
                    cursorBrush = SolidColor(ForestGreenDark),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Bersihkan",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ReportListCard(
    report: Report,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = PureWhite,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Color(0xFFE5ECE6)),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Thumbnail Foto Bukti (Lokal) atau Ikon Kategori
            ReportThumbnail(
                photoPath = report.evidencePhoto,
                category = report.category
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = report.title,
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(3.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = report.location,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusBadge(status = report.status)
                    Text(
                        text = "• ${report.category}",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Lihat detail",
                tint = TextSecondary.copy(alpha = 0.7f),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun ReportThumbnail(
    photoPath: String?,
    category: String
) {
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = photoPath) {
        value = withContext(Dispatchers.IO) {
            if (!photoPath.isNullOrBlank()) {
                try {
                    val file = File(photoPath)
                    if (file.exists()) {
                        val options = BitmapFactory.Options().apply { inSampleSize = 4 }
                        BitmapFactory.decodeFile(file.absolutePath, options)?.asImageBitmap()
                    } else null
                } catch (_: Exception) {
                    null
                }
            } else null
        }
    }

    Box(
        modifier = Modifier
            .size(66.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SageSurface),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!,
                contentDescription = "Foto bukti laporan",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val icon = when (category.lowercase()) {
                "sampah" -> Icons.Outlined.DeleteOutline
                "drainase" -> Icons.Outlined.WaterDrop
                "pencemaran" -> Icons.Outlined.Eco
                else -> Icons.Outlined.ReportProblem
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ForestGreenPrimary,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

private data class UserNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun UserBottomNavBar(
    currentRoute: String,
    onNavigateTab: (String) -> Unit
) {
    val items = listOf(
        UserNavItem(Screen.UserHome.route, "Beranda", Icons.Filled.Home, Icons.Outlined.Home),
        UserNavItem(Screen.ReportHistory.route, "Riwayat", Icons.Filled.History, Icons.Outlined.History),
        UserNavItem(Screen.Announcements.route, "Info", Icons.Filled.Campaign, Icons.Outlined.Campaign),
        UserNavItem(Screen.Profile.route, "Profil", Icons.Filled.Person, Icons.Outlined.Person)
    )

    Surface(
        color = PureWhite,
        shadowElevation = 8.dp
    ) {
        Column {
            HorizontalDivider(color = Color(0xFFE6ECE7), thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(64.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val isSelected = currentRoute == item.route
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable {
                                if (!isSelected) onNavigateTab(item.route)
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Garis indikator hijau tipis di atas tab yang aktif (sesuai prototipe)
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp))
                                .background(if (isSelected) ForestGreenDark else Color.Transparent)
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                                tint = if (isSelected) ForestGreenDark else TextSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.label,
                                color = if (isSelected) ForestGreenDark else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}