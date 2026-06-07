package org.wellnessbox.project.ui.screens.login

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BackgroundGradient = Brush.verticalGradient(
    colorStops = arrayOf(
        0.0f to Color(0xFFB09BC5),
        0.3f to Color(0xFF9B7FB4),
        0.6f to Color(0xFF6B5080),
        0.85f to Color(0xFF3D2A50),
        1.0f to Color(0xFF1C1030)
    )
)

private val ColorButtonPrimary = Color(0xFF1A2E6E)
private val ColorButtonSecondary = Color(0xFF5C3317)
private val ColorTextWhite = Color.White
private val ColorTextMuted = Color(0xCCFFFFFF)
private val ColorIconBackground = Color(0x33FFFFFF)

@Composable
@Preview
fun LoginScreen(
    modifier: Modifier = Modifier,
    onLoginClick: () -> Unit = {},
    onRegisterClick: () -> Unit = {},
    onGuestClick: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundGradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(52.dp))
            AppLogo()
            Spacer(modifier = Modifier.weight(1f))
            HeroSection()
            Spacer(modifier = Modifier.weight(1f))
            ActionsSection(
                onLoginClick = onLoginClick,
                onRegisterClick = onRegisterClick,
                onGuestClick = onGuestClick
            )
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
private fun AppLogo(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(ColorIconBackground),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "🧘",
                fontSize = 28.sp
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "WellnessBox",
            color = ColorTextWhite,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(
            modifier = Modifier.width(40.dp),
            thickness = 1.5.dp,
            color = ColorTextMuted
        )
    }
}

@Composable
private fun HeroSection(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Bienvenido a\nWellnessBox",
            color = ColorTextWhite,
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = 42.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Tu bienestar disponible para ti\nen un solo lugar",
            color = ColorTextMuted,
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )
    }
}

@Composable
private fun ActionsSection(
    modifier: Modifier = Modifier,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onGuestClick: () -> Unit
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(
            onClick = onLoginClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ColorButtonPrimary,
                contentColor = ColorTextWhite
            )
        ) {
            Text(
                text = "Iniciar Sesión  →",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = onRegisterClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ColorButtonSecondary,
                contentColor = ColorTextWhite
            )
        ) {
            Text(
                text = "Registrarse  ✦",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Explorar como invitado",
            color = ColorTextMuted,
            fontSize = 14.sp,
            modifier = Modifier.clickable(onClick = onGuestClick)
        )
    }
}
