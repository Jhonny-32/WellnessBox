package org.wellnessbox.project.ui.screens.login

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.wellnessbox.project.ui.screens.signin.SignInViewModel

private val LBgCanvas      = Color(0xFFF7F9FB)
private val LPrimary       = Color(0xFF006A62)
private val LMint          = Color(0xFF2EC4B6)
private val LOnSurface     = Color(0xFF0E1D28)
private val LOnSurVariant  = Color(0xFF3C4947)
private val LTextMuted     = Color(0xFF5C6B73)
private val LSurface       = Color(0xFFFFFFFF)
private val LOutlineVar    = Color(0xFFBBCAC6)
private val LOutline       = Color(0xFF6C7A77)
private val LInputBg       = Color(0xFFF6FAFF)
private val LError         = Color(0xFFBA1A1A)

@Composable
@Preview
fun LoginScreen(
    modifier: Modifier = Modifier,
    onAuthSuccess: () -> Unit = {},
    onRegisterClick: () -> Unit = {},
    onGuestClick: () -> Unit = {}
) {
    val viewModel: SignInViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LBgCanvas)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            Box(
                modifier = Modifier
                    .shadow(elevation = 4.dp, shape = RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(LSurface)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("🧘", fontSize = 48.sp)
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Bienvenido de nuevo",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = LOnSurface,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Inicia sesión para continuar cuidando tu bienestar",
                fontSize = 16.sp,
                color = LOnSurVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        Spacer(Modifier.height(40.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .shadow(elevation = 4.dp, shape = RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(LSurface)
                .padding(24.dp)
        ) {
            Column {
                // Email
                LoginFieldLabel("Email")
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = { Text("tu@email.com", color = LOutlineVar) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = loginFieldColors()
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LoginFieldLabel("Contraseña")
                    Text(
                        text = "¿Olvidaste tu contraseña?",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = LPrimary,
                        modifier = Modifier.clickable { /* TODO: recuperar contraseña */ }
                    )
                }
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = { Text("••••••••", color = LOutlineVar) },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        Text(
                            text = if (passwordVisible) "🙈" else "👁",
                            fontSize = 18.sp,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .clickable { passwordVisible = !passwordVisible }
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = loginFieldColors()
                )
                // Error
                uiState.error?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = it,
                        fontSize = 13.sp,
                        color = LError,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.signIn(email, password, onAuthSuccess) },
                    enabled = !uiState.isLoading,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LMint,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Iniciar sesión", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(LOutlineVar.copy(alpha = 0.5f))
                    )
                    Text(
                        text = "O continuar con",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = LOutline,
                        modifier = Modifier.padding(horizontal = 16.dp),
                        letterSpacing = 1.sp
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(LOutlineVar.copy(alpha = 0.5f))
                    )
                }

                Spacer(Modifier.height(16.dp))

                // Social logins
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LoginSocialButton(
                        label = "Google",
                        iconChar = "G",
                        iconBg = Color(0xFFEA4335),
                        enabled = uiState.googleSupported && !uiState.isLoading,
                        onClick = { viewModel.signInWithGoogle(onAuthSuccess) },
                        modifier = Modifier.weight(1f)
                    )
                    if (uiState.appleSupported) {
                        LoginSocialButton(
                            label = "Apple",
                            iconChar = "A",
                            iconBg = LOnSurface,
                            enabled = !uiState.isLoading,
                            onClick = { viewModel.signInWithApple(onAuthSuccess) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(28.dp))
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("¿No tienes una cuenta? ", fontSize = 16.sp, color = LOnSurVariant)
            Text(
                text = "Regístrate aquí",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = LPrimary,
                modifier = Modifier.clickable(onClick = onRegisterClick)
            )
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Explorar como invitado",
            fontSize = 14.sp,
            color = LTextMuted,
            modifier = Modifier.clickable(onClick = onGuestClick)
        )

        Spacer(Modifier.height(40.dp))
    }
}
@Composable
private fun LoginFieldLabel(text: String) {
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = LOnSurVariant,
        modifier = Modifier.padding(start = 2.dp)
    )
}

@Composable
private fun loginFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = LMint,
    unfocusedBorderColor = LOutlineVar,
    focusedContainerColor = LInputBg,
    unfocusedContainerColor = LInputBg,
    focusedTextColor = LOnSurface,
    unfocusedTextColor = LOnSurface,
    cursorColor = LMint
)

@Composable
private fun LoginSocialButton(
    label: String,
    iconChar: String,
    iconBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(LInputBg)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = iconChar,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = LOnSurVariant
            )
        }
    }
}
