package org.wellnessbox.project.ui.screens.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val SplashGradientStart = Color(0xFFE0F0FF)
private val SplashGradientEnd   = Color(0xFF70F8E8)
private val SplashPrimary       = Color(0xFF006A62)
private val SplashOnSurface     = Color(0xFF3C4947)
private val SplashTextMuted     = Color(0xFF5C6B73)

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2200L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SplashGradientStart, SplashGradientEnd)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Central branding cluster
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo card
            Box(
                modifier = Modifier
                    .shadow(8.dp, RoundedCornerShape(32.dp))
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color.White)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🧘", fontSize = 64.sp)
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Pausa Activa",
                fontSize = 40.sp,
                fontWeight = FontWeight.ExtraBold,
                color = SplashPrimary,
                letterSpacing = (-0.8).sp
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Cuida tu cuerpo mientras trabajas",
                fontSize = 18.sp,
                color = SplashOnSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 40.dp)
            )
        }

        // Loading indicator at bottom
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 64.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LinearProgressIndicator(
                modifier = Modifier
                    .size(width = 120.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = SplashPrimary,
                trackColor = SplashPrimary.copy(alpha = 0.15f)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Iniciando tu bienestar...",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = SplashTextMuted.copy(alpha = 0.6f),
                letterSpacing = 1.sp
            )
        }
    }
}
