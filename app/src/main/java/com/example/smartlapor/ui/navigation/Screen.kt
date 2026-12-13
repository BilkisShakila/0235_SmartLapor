package com.example.smartlapor.ui.navigation

sealed class Screen(val route: String) {
    // 1. Pembuka & Autentikasi (SRS Bab 3.1)
    data object Splash : Screen("splash")
    data object Welcome : Screen("welcome")
    data object Login : Screen("login")
    data object Register : Screen("register")

    // 2. Role Masyarakat (SRS Bab 3.2, 3.5, 3.6)
    data object UserHome : Screen("user_home")
    data object CreateReport : Screen("create_report")
    data object ReportHistory : Screen("report_history")
    data object EditReport : Screen("edit_report/{reportId}") {
        fun createRoute(reportId: Int) = "edit_report/$reportId"
    }
    data object ReportDetail : Screen("report_detail/{reportId}") {
        fun createRoute(reportId: Int) = "report_detail/$reportId"
    }
    data object Announcements : Screen("announcements")
    data object Profile : Screen("profile")

    // 3. Role Admin / Petugas (SRS Bab 3.2 - 3.6)
    data object AdminDashboard : Screen("admin_dashboard")
    data object AdminReportDetail : Screen("admin_report_detail/{reportId}") {
        fun createRoute(reportId: Int) = "admin_report_detail/$reportId"
    }
    data object ManageResponse : Screen("manage_response")
    data object ManageCategory : Screen("manage_category")
    data object ManageAnnouncement : Screen("manage_announcement")
    data object ManageUser : Screen("manage_user")
}