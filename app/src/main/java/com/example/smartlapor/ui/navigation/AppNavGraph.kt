package com.example.smartlapor.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Login.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // 1. Halaman Login
        composable(Screen.Login.route) {
            PlaceholderScreen(
                title = "Halaman Login Smart Lapor",
                primaryButtonText = "Simulasi Masuk sebagai Masyarakat",
                onPrimaryClick = {
                    navController.navigate(Screen.UserHome.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                secondaryButtonText = "Simulasi Masuk sebagai Admin",
                onSecondaryClick = {
                    navController.navigate(Screen.AdminDashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        // 2. Halaman Register
        composable(Screen.Register.route) {
            PlaceholderScreen(
                title = "Halaman Registrasi Masyarakat",
                primaryButtonText = "Daftar & Masuk ke Beranda",
                onPrimaryClick = {
                    navController.navigate(Screen.UserHome.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        // 3. Beranda Masyarakat (Role-Based UI)
        composable(Screen.UserHome.route) {
            PlaceholderScreen(
                title = "Beranda Masyarakat",
                primaryButtonText = "Keluar (Logout)",
                onPrimaryClick = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // 4. Dashboard Admin (Role-Based UI)
        composable(Screen.AdminDashboard.route) {
            PlaceholderScreen(
                title = "Dashboard Admin (Petugas)",
                primaryButtonText = "Keluar (Logout)",
                onPrimaryClick = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}

@Composable
private fun PlaceholderScreen(
    title: String,
    primaryButtonText: String,
    onPrimaryClick: () -> Unit,
    secondaryButtonText: String? = null,
    onSecondaryClick: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onPrimaryClick, modifier = Modifier.fillMaxWidth()) {
            Text(text = primaryButtonText)
        }
        if (secondaryButtonText != null && onSecondaryClick != null) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(onClick = onSecondaryClick, modifier = Modifier.fillMaxWidth()) {
                Text(text = secondaryButtonText)
            }
        }
    }
}