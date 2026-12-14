package com.example.smartlapor.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartlapor.R
import com.example.smartlapor.ui.components.SmartLaporMonogramLogo
import com.example.smartlapor.ui.theme.*

@Composable
fun SplashScreen(
    onStartClick: () -> Unit
) {
    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            ForestGreenDark,
            ForestGreenPrimary
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = backgroundGradient)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 28.dp, vertical = 32.dp)
    ) {
        // Bagian Tengah: Fokus Logo Monogram & Nama Aplikasi saja
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SmartLaporMonogramLogo(
                size = 112.dp,
                circleColor = PureWhite.copy(alpha = 0.14f),
                strokeColor = PureWhite
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = stringResource(id = R.string.app_name),
                color = PureWhite,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        }

        // Bagian Bawah: Tombol Mulai (diam menunggu klik, aman dari bar navigasi HP)
        Button(
            onClick = onStartClick,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = PureWhite,
                contentColor = ForestGreenDark
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(
                text = stringResource(id = R.string.btn_start),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}