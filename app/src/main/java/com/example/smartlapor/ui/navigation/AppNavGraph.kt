package com.example.smartlapor.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.smartlapor.data.local.LocalEvidenceStorage
import com.example.smartlapor.data.local.TokenManager
import com.example.smartlapor.data.remote.RetrofitClient
import com.example.smartlapor.data.repository.SmartLaporRepository
import com.example.smartlapor.ui.components.EcoPrimaryButton
import com.example.smartlapor.ui.screens.auth.LoginScreen
import com.example.smartlapor.ui.screens.auth.RegisterScreen
import com.example.smartlapor.ui.screens.auth.SplashScreen
import com.example.smartlapor.ui.screens.auth.WelcomeScreen
import com.example.smartlapor.ui.screens.user.CreateReportScreen
import com.example.smartlapor.ui.screens.user.UserBottomNavBar
import com.example.smartlapor.ui.screens.user.UserHomeScreen
import com.example.smartlapor.ui.theme.CreamBackground
import com.example.smartlapor.ui.theme.ForestGreenDark
import com.example.smartlapor.ui.theme.PureWhite
import com.example.smartlapor.ui.theme.TextSecondary
import com.example.smartlapor.ui.viewmodel.AuthViewModel
import com.example.smartlapor.ui.viewmodel.AuthViewModelFactory
import com.example.smartlapor.ui.viewmodel.ReportViewModel
import com.example.smartlapor.ui.viewmodel.ReportViewModelFactory
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking

@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Splash.route
) {
    val context = LocalContext.current

    // Inisialisasi lapisan Data (TokenManager, LocalEvidenceStorage, Retrofit, & Repository)
    val repository = remember {
        val tokenManager = TokenManager(context.applicationContext)
        val localEvidenceStorage = LocalEvidenceStorage(context.applicationContext)
        val apiService = RetrofitClient.create {
            runBlocking { tokenManager.accessToken.firstOrNull() }
        }
        SmartLaporRepository(
            apiService = apiService,
            tokenManager = tokenManager,
            localEvidenceStorage = localEvidenceStorage
        )
    }

    // ViewModel Autentikasi & Laporan
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(repository)
    )
    val reportViewModel: ReportViewModel = viewModel(
        factory = ReportViewModelFactory(repository)
    )

    // Helper pindah tab Bottom Navigation Masyarakat tanpa menumpuk backstack
    val navigateUserTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(Screen.UserHome.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // 1. Halaman Pembuka & Autentikasi
        composable(Screen.Splash.route) {
            SplashScreen(
                onStartClick = { navController.navigate(Screen.Welcome.route) }
            )
        }

        composable(Screen.Welcome.route) {
            WelcomeScreen(
                onContinueClick = { navController.navigate(Screen.Login.route) }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onBackClick = { navController.popBackStack() },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onLoginSuccessUser = {
                    navController.navigate(Screen.UserHome.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onLoginSuccessAdmin = {
                    navController.navigate(Screen.AdminDashboard.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onBackClick = { navController.popBackStack() },
                onNavigateToLogin = { navController.popBackStack() },
                onRegisterSuccess = {
                    navController.navigate(Screen.UserHome.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // 2. Role Masyarakat: Beranda & Buat Laporan (Sudah Aktif)
        composable(Screen.UserHome.route) {
            UserHomeScreen(
                reportViewModel = reportViewModel,
                onCreateReportClick = { navController.navigate(Screen.CreateReport.route) },
                onReportClick = { reportId ->
                    navController.navigate(Screen.ReportDetail.createRoute(reportId))
                },
                onNavigateTab = navigateUserTab
            )
        }

        composable(Screen.CreateReport.route) {
            CreateReportScreen(
                reportViewModel = reportViewModel,
                onBackClick = { navController.popBackStack() },
                onReportCreated = { navController.popBackStack() }
            )
        }

        // 3. Halaman Masyarakat Berikutnya (Target Hari 3 — Sementara agar tab aman diklik)
        composable(Screen.ReportHistory.route) {
            TempUserTabScreen(
                title = "Riwayat Laporan",
                subtitle = "Daftar laporan pribadi Anda akan tampil di sini (Target Hari 3).",
                currentRoute = Screen.ReportHistory.route,
                onNavigateTab = navigateUserTab
            )
        }

        composable(Screen.Announcements.route) {
            TempUserTabScreen(
                title = "Info Lingkungan",
                subtitle = "Daftar lengkap pengumuman lingkungan akan tampil di sini (Target Hari 3).",
                currentRoute = Screen.Announcements.route,
                onNavigateTab = navigateUserTab
            )
        }

        composable(Screen.Profile.route) {
            TempUserTabScreen(
                title = "Profil Pengguna",
                subtitle = "Informasi akun & bukti laporan tersimpan akan tampil di sini (Target Hari 3).",
                currentRoute = Screen.Profile.route,
                onNavigateTab = navigateUserTab,
                onLogoutClick = {
                    authViewModel.logout {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(
            route = Screen.ReportDetail.route,
            arguments = listOf(navArgument("reportId") { type = NavType.IntType })
        ) { backStackEntry ->
            val reportId = backStackEntry.arguments?.getInt("reportId") ?: 0
            TempDetailScreen(
                reportId = reportId,
                onBackClick = { navController.popBackStack() }
            )
        }

        // 4. Role Admin (Target Hari 4–5)
        composable(Screen.AdminDashboard.route) {
            TempRoleLandingScreen(
                roleTitle = "Dashboard Admin (Petugas)",
                subtitle = "Login berhasil! Sesi JWT tersimpan sebagai Admin.",
                onLogoutClick = {
                    authViewModel.logout {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun TempUserTabScreen(
    title: String,
    subtitle: String,
    currentRoute: String,
    onNavigateTab: (String) -> Unit,
    onLogoutClick: (() -> Unit)? = null
) {
    Scaffold(
        containerColor = CreamBackground,
        bottomBar = {
            UserBottomNavBar(
                currentRoute = currentRoute,
                onNavigateTab = onNavigateTab
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                color = ForestGreenDark,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = subtitle,
                color = TextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            if (onLogoutClick != null) {
                Spacer(modifier = Modifier.height(24.dp))
                EcoPrimaryButton(text = "Keluar (Logout)", onClick = onLogoutClick)
            }
        }
    }
}

@Composable
private fun TempDetailScreen(
    reportId: Int,
    onBackClick: () -> Unit
) {
    Scaffold(
        containerColor = CreamBackground,
        topBar = {
            Surface(color = ForestGreenDark) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .height(58.dp)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = PureWhite
                        )
                    }
                    Text(
                        text = "Detail Laporan #$reportId",
                        color = PureWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Halaman detail & tanggapan petugas untuk laporan #$reportId akan dibuat di tahap berikutnya (Hari 3).",
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun TempRoleLandingScreen(
    roleTitle: String,
    subtitle: String,
    onLogoutClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = roleTitle,
            color = ForestGreenDark,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = subtitle,
            color = TextSecondary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(28.dp))
        EcoPrimaryButton(
            text = "Keluar (Logout)",
            onClick = onLogoutClick
        )
    }
}