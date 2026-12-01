package com.example.smartlapor.ui.navigation

sealed class Screen(val route: String) {
    // Autentikasi (Bab 3.1)
    data object Login : Screen("login")
    data object Register : Screen("register")

    // Role Masyarakat (Bab 3.2, 3.5, 3.6)
    data object UserHome : Screen("user_home")
    data object CreateReport : Screen("create_report")
    data object ReportHistory : Screen("report_history")
    data object Announcements : Screen("announcements")
    data object Profile : Screen("profile")

    // Role Admin / Petugas (Bab 3.2 - 3.6)
    data object AdminDashboard : Screen("admin_dashboard")
}