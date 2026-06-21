package org.wellnessbox.project.ui.screens.signin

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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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

private val RBgCanvas     = Color(0xFFF7F9FB)
private val RPrimary      = Color(0xFF006A62)
private val RMint         = Color(0xFF2EC4B6)
private val ROnSurface    = Color(0xFF0E1D28)
private val ROnSurVariant = Color(0xFF3C4947)
private val RTextMuted    = Color(0xFF5C6B73)
private val RSurface      = Color(0xFFFFFFFF)
private val ROutlineVar   = Color(0xFFBBCAC6)
private val ROutline      = Color(0xFF6C7A77)
private val RInputBg      = Color(0xFFF6FAFF)
private val RError        = Color(0xFFBA1A1A)

@Composable
@Preview
fun SignInScreen(
    modifier: Modifier = Modifier,
    onAuthSuccess: () -> Unit = {},
    onBackToLoginClick: () -> Unit = {}
) {
    val viewModel: SignInViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var termsAccepted by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(RBgCanvas)
            .verticalScroll(rememberScrollState())
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE0F0FF))
                    .clickable(onClick = onBackToLoginClick),
                contentAlignment = Alignment.Center
            ) {
                Text("←", fontSize = 20.sp, color = RPrimary, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "Pausa Activa",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = RPrimary
            )
            Spacer(Modifier.size(40.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            // Header
            Text(
                text = "Crea tu cuenta",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = ROnSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Empieza hoy mismo a mejorar tu productividad y salud",
                fontSize = 16.sp,
                color = RTextMuted,
                lineHeight = 22.sp
            )

            Spacer(Modifier.height(32.dp))

            // Full name
            RegFieldLabel("Nombre completo")
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                placeholder = { Text("Ej. Juan Pérez", color = ROutlineVar) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = regFieldColors()
            )

            Spacer(Modifier.height(12.dp))

            // Email
            RegFieldLabel("Email")
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = { Text("tu@email.com", color = ROutlineVar) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = regFieldColors()
            )

            Spacer(Modifier.height(12.dp))

            // Password
            RegFieldLabel("Contraseña")
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = { Text("••••••••", color = ROutlineVar) },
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
                colors = regFieldColors()
            )

            Spacer(Modifier.height(12.dp))

            // Terms checkbox
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Checkbox(
                    checked = termsAccepted,
                    onCheckedChange = { termsAccepted = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = RMint,
                        uncheckedColor = ROutlineVar,
                        checkmarkColor = Color.White
                    ),
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "Acepto los términos y condiciones y la política de privacidad.",
                    fontSize = 12.sp,
                    color = ROnSurVariant,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            // Error
            uiState.error?.let {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = it,
                    fontSize = 13.sp,
                    color = RError,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(16.dp))

            // Create account button
            Button(
                onClick = { viewModel.signUp(fullName, email, password, onAuthSuccess) },
                enabled = !uiState.isLoading && termsAccepted,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = RMint,
                    contentColor = Color.White,
                    disabledContainerColor = RMint.copy(alpha = 0.4f),
                    disabledContentColor = Color.White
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
                    Text("Crear cuenta", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(28.dp))

            // Divider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(ROutlineVar.copy(alpha = 0.5f))
                )
                Text(
                    text = "O regístrate con",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = ROutline,
                    modifier = Modifier.padding(horizontal = 16.dp),
                    letterSpacing = 1.sp
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(ROutlineVar.copy(alpha = 0.5f))
                )
            }

            Spacer(Modifier.height(16.dp))

            // Social logins (stacked)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                RegSocialButton(
                    label = "Google",
                    iconChar = "G",
                    iconBg = Color(0xFFEA4335),
                    darkBg = false,
                    onClick = { /* TODO: Google Sign-Up */ }
                )
                RegSocialButton(
                    label = "Apple",
                    iconChar = "A",
                    iconBg = ROnSurface,
                    darkBg = true,
                    onClick = { /* TODO: Apple Sign-Up */ }
                )
            }

            Spacer(Modifier.height(32.dp))

            // Footer link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("¿Ya tienes una cuenta? ", fontSize = 16.sp, color = ROnSurVariant)
                Text(
                    text = "Inicia sesión",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = RPrimary,
                    modifier = Modifier.clickable(onClick = onBackToLoginClick)
                )
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

// ── Sub-composables ───────────────────────────────────────────────────────────

@Composable
private fun RegFieldLabel(text: String) {
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = ROnSurVariant,
        modifier = Modifier.padding(start = 2.dp)
    )
}

@Composable
private fun regFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = RMint,
    unfocusedBorderColor = ROutlineVar,
    focusedContainerColor = RInputBg,
    unfocusedContainerColor = RInputBg,
    focusedTextColor = ROnSurface,
    unfocusedTextColor = ROnSurface,
    cursorColor = RMint
)

@Composable
private fun RegSocialButton(
    label: String,
    iconChar: String,
    iconBg: Color,
    darkBg: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (darkBg) ROnSurface else RSurface
    val textColor = if (darkBg) Color.White else ROnSurface

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = iconChar,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Text(
                text = label,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
        }
    }
}
