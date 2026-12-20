package com.example.smartlapor.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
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
import com.example.smartlapor.ui.screens.admin.AdminDashboardScreen
import com.example.smartlapor.ui.screens.admin.ManageAnnouncementScreen
import com.example.smartlapor.ui.screens.admin.ManageCategoryScreen
import com.example.smartlapor.ui.screens.admin.ManageResponseScreen
import com.example.smartlapor.ui.screens.admin.ManageUserScreen
import com.example.smartlapor.ui.screens.auth.LoginScreen
import com.example.smartlapor.ui.screens.auth.RegisterScreen
import com.example.smartlapor.ui.screens.auth.SplashScreen
import com.example.smartlapor.ui.screens.auth.WelcomeScreen
import com.example.smartlapor.ui.screens.user.AnnouncementsScreen
import com.example.smartlapor.ui.screens.user.CreateReportScreen
import com.example.smartlapor.ui.screens.user.EditReportScreen
import com.example.smartlapor.ui.screens.user.ProfileScreen
import com.example.smartlapor.ui.screens.user.ReportDetailScreen
import com.example.smartlapor.ui.screens.user.ReportHistoryScreen
import com.example.smartlapor.ui.screens.user.UserHomeScreen
import com.example.smartlapor.ui.viewmodel.AdminViewModel
import com.example.smartlapor.ui.viewmodel.AdminViewModelFactory
import com.example.smartlapor.ui.viewmodel.AuthViewModel
import com.example.smartlapor.ui.viewmodel.AuthViewModelFactory
import com.example.smartlapor.ui.viewmodel.ReportViewModel
import com.example.smartlapor.ui.viewmodel.ReportViewModelFactory
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking

private object AdminRoutes {
    const val MANAGE_RESPONSE = "admin_manage_response"
    const val MANAGE_CATEGORY = "admin_manage_category"
    const val MANAGE_ANNOUNCEMENT = "admin_manage_announcement"
    const val MANAGE_USER = "admin_manage_user"
    const val ADMIN_REPORT_DETAIL = "admin_report_detail/{reportId}"
    fun adminReportDetail(reportId: Int) = "admin_report_detail/$reportId"
}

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

    // ViewModel Autentikasi, Laporan, & Admin
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(repository)
    )
    val reportViewModel: ReportViewModel = viewModel(
        factory = ReportViewModelFactory(repository)
    )
    val adminViewModel: AdminViewModel = viewModel(
        factory = AdminViewModelFactory(repository)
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

        // 2. Role Masyarakat: Semua Layar Utama Aktif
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

        composable(Screen.ReportHistory.route) {
            ReportHistoryScreen(
                reportViewModel = reportViewModel,
                onReportClick = { reportId ->
                    navController.navigate(Screen.ReportDetail.createRoute(reportId))
                },
                onNavigateToHome = { navigateUserTab(Screen.UserHome.route) },
                onNavigateToAnnouncements = { navigateUserTab(Screen.Announcements.route) },
                onNavigateToProfile = { navigateUserTab(Screen.Profile.route) }
            )
        }

        composable(Screen.Announcements.route) {
            AnnouncementsScreen(
                reportViewModel = reportViewModel,
                onNavigateTab = navigateUserTab
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                reportViewModel = reportViewModel,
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
            ReportDetailScreen(
                reportId = reportId,
                reportViewModel = reportViewModel,
                onNavigateBack = { navController.popBackStack() },
                onEditClick = { editReportId ->
                    navController.navigate(Screen.EditReport.createRoute(editReportId))
                }
            )
        }

        composable(
            route = Screen.EditReport.route,
            arguments = listOf(navArgument("reportId") { type = NavType.IntType })
        ) { backStackEntry ->
            val reportId = backStackEntry.arguments?.getInt("reportId") ?: 0
            EditReportScreen(
                reportId = reportId,
                reportViewModel = reportViewModel,
                onNavigateBack = { navController.popBackStack() },
                onReportUpdated = { navController.popBackStack() }
            )
        }

        // 3. Role Admin: Dashboard, Verifikasi Status Laporan, & 4 Modul CRUDS
        composable(Screen.AdminDashboard.route) {
            AdminDashboardScreen(
                reportViewModel = reportViewModel,
                onReportClick = { reportId ->
                    navController.navigate(AdminRoutes.adminReportDetail(reportId))
                },
                onNavigateToManageResponse = {
                    navController.navigate(AdminRoutes.MANAGE_RESPONSE)
                },
                onNavigateToManageCategory = {
                    navController.navigate(AdminRoutes.MANAGE_CATEGORY)
                },
                onNavigateToManageAnnouncement = {
                    navController.navigate(AdminRoutes.MANAGE_ANNOUNCEMENT)
                },
                onNavigateToManageUser = {
                    navController.navigate(AdminRoutes.MANAGE_USER)
                },
                onLogoutClick = {
                    authViewModel.logout {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(AdminRoutes.MANAGE_RESPONSE) {
            ManageResponseScreen(
                adminViewModel = adminViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(AdminRoutes.MANAGE_CATEGORY) {
            ManageCategoryScreen(
                adminViewModel = adminViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(AdminRoutes.MANAGE_ANNOUNCEMENT) {
            ManageAnnouncementScreen(
                adminViewModel = adminViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(AdminRoutes.MANAGE_USER) {
            ManageUserScreen(
                adminViewModel = adminViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = AdminRoutes.ADMIN_REPORT_DETAIL,
            arguments = listOf(navArgument("reportId") { type = NavType.IntType })
        ) { backStackEntry ->
            val reportId = backStackEntry.arguments?.getInt("reportId") ?: 0
            ReportDetailScreen(
                reportId = reportId,
                reportViewModel = reportViewModel,
                onNavigateBack = { navController.popBackStack() },
                onEditClick = {},
                isAdmin = true,
                adminViewModel = adminViewModel
            )
        }
    }
}