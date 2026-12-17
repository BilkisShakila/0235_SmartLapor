package com.example.smartlapor.ui.screens.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartlapor.R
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
    val uiState by authViewModel.uiState.collectAsState()

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    // Validasi visual kebijakan password SRS (minimal 8 karakter huruf & angka)
    val isPasswordValid = password.length >= 8 &&
            password.any { it.isLetter() } &&
            password.any { it.isDigit() }

    val errorText = when {
        !uiState.errorMessage.isNullOrBlank() -> uiState.errorMessage
        uiState.errorMessageRes != null && uiState.errorArg != null ->
            stringResource(uiState.errorMessageRes!!, uiState.errorArg!!)
        uiState.errorMessageRes != null ->
            stringResource(uiState.errorMessageRes!!)
        else -> null
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            authViewModel.resetState()
            onRegisterSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ForestGreenDark)
    ) {
        // 1. Latar Penuh Wallpaper Ilustrasi Lingkungan
        Image(
            painter = painterResource(id = R.drawable.bg_welcome),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Gradasi Gelap Hijau Hutan
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to ForestGreenDark.copy(alpha = 0.40f),
                            0.38f to ForestGreenDark.copy(alpha = 0.58f),
                            0.68f to ForestGreenDark.copy(alpha = 0.94f),
                            1.0f to ForestGreenDark
                        )
                    )
                )
        )

        // 3. Tombol Kembali di Pojok Kiri Atas
        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 10.dp, top = 6.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
                tint = PureWhite
            )
        }

        // 4. Konten Utama: Logo Putih + Kartu Form Melayang + Tautan Masuk
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(64.dp))

            // Logo Monogram Putih di Atas Kartu
            SmartLaporMonogramLogo(
                size = 82.dp,
                circleColor = PureWhite,
                strokeColor = ForestGreenDark
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Kartu Melayang (Floating Card)
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 10.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.register_title),
                        color = ForestGreenDark,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Pesan Error (jika validasi / server gagal)
                    if (!errorText.isNullOrBlank()) {
                        Surface(
                            color = StatusRejectedBg,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp)
                        ) {
                            Text(
                                text = errorText,
                                color = StatusRejectedText,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    // Input Nama Lengkap
                    FloatingAuthTextField(
                        value = fullName,
                        onValueChange = {
                            fullName = it
                            if (errorText != null) authViewModel.clearError()
                        },
                        placeholder = stringResource(R.string.label_full_name),
                        leadingIcon = Icons.Outlined.Person,
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Input Alamat Email
                    FloatingAuthTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            if (errorText != null) authViewModel.clearError()
                        },
                        placeholder = stringResource(R.string.label_email),
                        leadingIcon = Icons.Outlined.Email,
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Input Kata Sandi
                    FloatingAuthTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            if (errorText != null) authViewModel.clearError()
                        },
                        placeholder = stringResource(R.string.label_password),
                        leadingIcon = Icons.Outlined.Lock,
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) {
                                        Icons.Outlined.VisibilityOff
                                    } else {
                                        Icons.Outlined.Visibility
                                    },
                                    contentDescription = stringResource(R.string.cd_toggle_password),
                                    tint = TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Indikator Aturan Password SRS
                    Text(
                        text = if (isPasswordValid) {
                            stringResource(R.string.hint_password_valid)
                        } else {
                            stringResource(R.string.hint_password_rule)
                        },
                        color = if (isPasswordValid) ForestGreenPrimary else TextSecondary,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Tombol Daftar
                    Button(
                        onClick = {
                            authViewModel.register(
                                name = fullName.trim(),
                                email = email.trim(),
                                password = password
                            )
                        },
                        enabled = !uiState.isLoading,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ForestGreenDark,
                            contentColor = PureWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                color = PureWhite,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.btn_register),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Tautan Pindah ke Masuk di Bawah Kartu
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.prompt_have_account_prefix),
                    color = PureWhite.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
                Text(
                    text = stringResource(R.string.btn_login),
                    color = PureWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        authViewModel.clearError()
                        onNavigateToLogin()
                    }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}