package com.example.smartlapor.ui.screens.auth

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartlapor.R
import com.example.smartlapor.ui.components.SmartLaporMonogramLogo
import com.example.smartlapor.ui.theme.*

@Composable
fun WelcomeScreen(
    onContinueClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        // Bagian Atas (52% layar): Ilustrasi Lanskap Ekosistem & Logo Monogram
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.52f)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFD8E6D6),
                            SageSurface
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            // Gambar ilustrasi perbukitan & siluet daun di latar belakang
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Lingkaran cahaya matahari lembut
                drawCircle(
                    color = PureWhite.copy(alpha = 0.45f),
                    radius = w * 0.28f,
                    center = Offset(w * 0.72f, h * 0.28f)
                )

                // Bukit hijau belakang
                val backHill = Path().apply {
                    moveTo(0f, h * 0.75f)
                    quadraticTo(w * 0.35f, h * 0.52f, w * 0.75f, h * 0.70f)
                    quadraticTo(w * 0.90f, h * 0.76f, w, h * 0.68f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(
                    path = backHill,
                    color = ForestGreenPrimary.copy(alpha = 0.28f)
                )

                // Bukit hijau depan
                val frontHill = Path().apply {
                    moveTo(0f, h * 0.85f)
                    quadraticTo(w * 0.45f, h * 0.66f, w, h * 0.82f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(
                    path = frontHill,
                    color = ForestGreenDark.copy(alpha = 0.38f)
                )
            }

            // Badge Logo Monogram di tengah area atas
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                SmartLaporMonogramLogo(
                    size = 88.dp,
                    circleColor = ForestGreenDark,
                    strokeColor = PureWhite
                )
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = PureWhite.copy(alpha = 0.85f),
                    shape = CircleShape
                ) {
                    Text(
                        text = "Jaga Ekosistem Lokal",
                        color = ForestGreenDark,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Bagian Bawah (48% layar): Kartu Hijau Hutan dengan Sudut Atas Melengkung
        Surface(
            color = ForestGreenDark,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.48f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Garis indikator kecil di bagian atas kartu
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(PureWhite.copy(alpha = 0.3f))
                )

                // Judul & Deskripsi Pengantar
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(id = R.string.welcome_title),
                        color = PureWhite,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        lineHeight = 31.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = stringResource(id = R.string.welcome_desc),
                        color = SageSurface.copy(alpha = 0.88f),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 21.sp
                    )
                }

                // Tombol Putih "Lanjutkan" menuju halaman Login
                Button(
                    onClick = onContinueClick,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PureWhite,
                        contentColor = ForestGreenDark
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.btn_continue),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}