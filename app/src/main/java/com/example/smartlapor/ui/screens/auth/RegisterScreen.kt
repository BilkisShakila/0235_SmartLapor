package com.example.smartlapor.ui.screens.auth

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartlapor.R
import com.example.smartlapor.ui.components.EcoPrimaryButton
import com.example.smartlapor.ui.components.EcoTextField
import com.example.smartlapor.ui.components.SmartLaporMonogramLogo
import com.example.smartlapor.ui.theme.*
import com.example.smartlapor.ui.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    authViewModel: AuthViewModel,
    onBackClick: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit
) {
    // Membaca kondisi state dari AuthViewModel
    val uiState by authViewModel.uiState.collectAsState()

    // State input formulir registrasi
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    // Pengecekan syarat kata sandi secara langsung untuk indikator visual
    val isPasswordRuleMet = password.length >= 8 &&
            password.any { it.isLetter() } &&
            password.any { it.isDigit() }

    // Sesuai Activity Diagram 3.2 SRS: jika registrasi sukses, token tersimpan & langsung ke Beranda Masyarakat
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            authViewModel.resetState()
            onRegisterSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .verticalScroll(rememberScrollState())
    ) {
        // Bagian Atas: Header Hijau Melengkung + Tombol Kembali + Logo Monogram
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(215.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(ForestGreenDark, ForestGreenPrimary)
                    )
                )
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val wavePath = Path().apply {
                    moveTo(0f, h * 0.82f)
                    quadraticTo(w * 0.5f, h * 1.04f, w, h * 0.78f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(path = wavePath, color = CreamBackground)
            }

            // Tombol Kembali di pojok kiri atas
            IconButton(
                onClick = {
                    authViewModel.clearError()
                    onBackClick()
                },
                modifier = Modifier
                    .padding(16.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(PureWhite.copy(alpha = 0.2f))
                    .align(Alignment.TopStart)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Kembali",
                    tint = PureWhite
                )
            }

            SmartLaporMonogramLogo(
                size = 72.dp,
                circleColor = PureWhite.copy(alpha = 0.16f),
                strokeColor = PureWhite,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 14.dp)
            )
        }

        // Bagian Bawah: Form Pendaftaran Akun Masyarakat
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(id = R.string.register_title),
                color = TextPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(id = R.string.register_subtitle),
                color = TextSecondary,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Kotak Peringatan jika validasi gagal atau email sudah terdaftar (HTTP 400)
            if (uiState.errorMessage != null) {
                Surface(
                    color = StatusRejectedBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                ) {
                    Text(
                        text = uiState.errorMessage!!,
                        color = StatusRejectedText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            // Input Nama Lengkap
            EcoTextField(
                value = name,
                onValueChange = {
                    name = it
                    if (uiState.errorMessage != null) authViewModel.clearError()
                },
                placeholder = stringResource(id = R.string.label_full_name),
                leadingIcon = Icons.Default.Person,
                keyboardType = KeyboardType.Text
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Input Alamat Email
            EcoTextField(
                value = email,
                onValueChange = {
                    email = it
                    if (uiState.errorMessage != null) authViewModel.clearError()
                },
                placeholder = stringResource(id = R.string.label_email),
                leadingIcon = Icons.Default.Email,
                keyboardType = KeyboardType.Email
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Input Kata Sandi
            EcoTextField(
                value = password,
                onValueChange = {
                    password = it
                    if (uiState.errorMessage != null) authViewModel.clearError()
                },
                placeholder = stringResource(id = R.string.label_password),
                leadingIcon = Icons.Default.Lock,
                isPassword = true
            )

            // Keterangan Aturan Kata Sandi (SRS Bab 5.3)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, top = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(id = R.string.hint_password_rule),
                    color = if (password.isNotEmpty() && isPasswordRuleMet) {
                        StatusResolvedText
                    } else {
                        TextSecondary
                    },
                    fontSize = 12.sp,
                    fontWeight = if (password.isNotEmpty() && isPasswordRuleMet) {
                        FontWeight.SemiBold
                    } else {
                        FontWeight.Normal
                    }
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Tombol Daftar
            EcoPrimaryButton(
                text = stringResource(id = R.string.btn_register),
                isLoading = uiState.isLoading,
                onClick = {
                    authViewModel.register(
                        name = name,
                        email = email,
                        password = password
                    )
                }
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Tautan Kembali ke Halaman Login
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sudah punya akun? ",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
                Text(
                    text = "Masuk",
                    color = ForestGreenDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        authViewModel.clearError()
                        onNavigateToLogin()
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}