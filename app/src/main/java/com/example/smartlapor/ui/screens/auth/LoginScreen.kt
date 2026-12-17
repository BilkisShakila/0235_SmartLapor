package com.example.smartlapor.ui.screens.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
fun LoginScreen(
    authViewModel: AuthViewModel,
    onBackClick: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onLoginSuccessUser: () -> Unit,
    onLoginSuccessAdmin: () -> Unit
) {
    val uiState by authViewModel.uiState.collectAsState()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val errorText = when {
        !uiState.errorMessage.isNullOrBlank() -> uiState.errorMessage
        uiState.errorMessageRes != null && uiState.errorArg != null ->
            stringResource(uiState.errorMessageRes!!, uiState.errorArg!!)
        uiState.errorMessageRes != null ->
            stringResource(uiState.errorMessageRes!!)
        else -> null
    }

    // Arahkan otomatis sesuai Role (Masyarakat / Admin) saat login berhasil
    LaunchedEffect(uiState.isSuccess, uiState.userRole) {
        if (uiState.isSuccess) {
            val role = uiState.userRole?.lowercase()
            authViewModel.resetState()
            if (role == "admin") {
                onLoginSuccessAdmin()
            } else {
                onLoginSuccessUser()
            }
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

        // 2. Gradasi Gelap Hijau Hutan agar Logo & Kartu Melayang Menonjol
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

        // 3. Tombol Kembali di Pojok Kiri Atas (Aman dari Status Bar / Jam)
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

        // 4. Konten Utama: Logo Putih + Kartu Form Melayang + Tautan Daftar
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
            Spacer(modifier = Modifier.height(72.dp))

            // Logo Monogram Putih di Atas Kartu
            SmartLaporMonogramLogo(
                size = 82.dp,
                circleColor = PureWhite,
                strokeColor = ForestGreenDark
            )

            Spacer(modifier = Modifier.height(28.dp))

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
                        text = stringResource(R.string.btn_login),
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

                    Spacer(modifier = Modifier.height(22.dp))

                    // Tombol Masuk
                    Button(
                        onClick = { authViewModel.login(email.trim(), password) },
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
                                text = stringResource(R.string.btn_login),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Tautan Pindah ke Daftar di Bawah Kartu
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.prompt_no_account_prefix),
                    color = PureWhite.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
                Text(
                    text = stringResource(R.string.btn_register),
                    color = PureWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        authViewModel.clearError()
                        onNavigateToRegister()
                    }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
internal fun FloatingAuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                color = TextSecondary.copy(alpha = 0.8f),
                fontSize = 14.sp
            )
        },
        leadingIcon = {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        },
        trailingIcon = trailingIcon,
        singleLine = true,
        visualTransformation = visualTransformation,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction
        ),
        shape = RoundedCornerShape(12.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = SageSurface.copy(alpha = 0.5f),
            unfocusedContainerColor = SageSurface.copy(alpha = 0.5f),
            disabledContainerColor = SageSurface.copy(alpha = 0.5f),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = ForestGreenDark
        ),
        modifier = Modifier.fillMaxWidth()
    )
}