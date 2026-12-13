package com.example.smartlapor.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.smartlapor.data.local.LocalEvidenceStorage
import com.example.smartlapor.data.local.TokenManager
import com.example.smartlapor.data.remote.RetrofitClient
import com.example.smartlapor.data.repository.SmartLaporRepository
import com.example.smartlapor.ui.components.EcoPrimaryButton
import com.example.smartlapor.ui.screens.auth.LoginScreen
import com.example.smartlapor.ui.screens.auth.RegisterScreen
import com.example.smartlapor.ui.screens.auth.SplashScreen
import com.example.smartlapor.ui.screens.auth.WelcomeScreen
import com.example.smartlapor.ui.theme.CreamBackground
import com.example.smartlapor.ui.theme.ForestGreenDark
import com.example.smartlapor.ui.theme.TextPrimary
import com.example.smartlapor.ui.theme.TextSecondary
import com.example.smartlapor.ui.viewmodel.AuthViewModel
import com.example.smartlapor.ui.viewmodel.AuthViewModelFactory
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

    // Inisialisasi AuthViewModel menggunakan Factory
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(repository)
    )

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // 1. Halaman Depan (Cover / Splash Screen)
        composable(Screen.Splash.route) {
            SplashScreen(
                onStartClick = {
                    navController.navigate(Screen.Welcome.route)
                }
            )
        }

        // 2. Halaman Pengantar (Welcome Screen)
        composable(Screen.Welcome.route) {
            WelcomeScreen(
                onContinueClick = {
                    navController.navigate(Screen.Login.route)
                }
            )
        }

        // 3. Halaman Masuk (Login Screen + Role-Based Redirect)
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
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

        // 4. Halaman Pendaftaran Masyarakat (Register Screen)
        composable(Screen.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                },
                onRegisterSuccess = {
                    navController.navigate(Screen.UserHome.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // 5. Halaman Sementara Beranda Masyarakat (akan diganti UserHomeScreen asli di tahap berikutnya)
        composable(Screen.UserHome.route) {
            TempRoleLandingScreen(
                roleTitle = "Beranda Masyarakat",
                subtitle = "Login / Registrasi berhasil! Sesi JWT tersimpan sebagai Masyarakat.",
                onLogoutClick = {
                    authViewModel.logout {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }

        // 6. Halaman Sementara Dashboard Admin (akan diganti AdminDashboardScreen asli di tahap berikutnya)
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