package com.example.smartlapor.ui.screens.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartlapor.R
import com.example.smartlapor.ui.theme.ForestGreenDark
import com.example.smartlapor.ui.theme.PureWhite

@Composable
fun WelcomeScreen(
    onContinueClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A2A1A))
    ) {
        // 1. Wallpaper Ilustrasi Lingkungan (Full-Screen)
        Image(
            painter = painterResource(id = R.drawable.bg_welcome),
            contentDescription = "Ilustrasi lingkungan Smart Lapor",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Gradasi Halus di Bagian Bawah agar Teks Putih Selalu Tajam di Semua Ukuran Layar
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.52f to Color.Transparent,
                            0.74f to Color(0xFF092517).copy(alpha = 0.85f),
                            1.0f to Color(0xFF082014).copy(alpha = 0.98f)
                        )
                    )
                )
        )

        // 3. Judul, Deskripsi, & Tombol Get Started di Bagian Bawah
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Selamat Datang di\nSmart Lapor",
                color = PureWhite,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 37.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Laporkan jalan rusak, tumpukan sampah, hingga saluran tersumbat di sekitar Anda dengan mudah. Pantau tindak lanjut petugas secara transparan demi lingkungan yang bersih dan aman.",
                color = PureWhite.copy(alpha = 0.90f),
                fontSize = 14.sp,
                lineHeight = 21.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onContinueClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PureWhite,
                    contentColor = ForestGreenDark
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = "Get Started",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}