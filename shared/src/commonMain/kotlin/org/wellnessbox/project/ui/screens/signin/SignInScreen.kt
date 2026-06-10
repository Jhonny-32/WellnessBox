package org.wellnessbox.project.ui.screens.signin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

// ── Colors ────────────────────────────────────────────────────────────────────
private val ColorBackground = Color(0xFFF2F4F7)
private val ColorAppTitle = Color(0xFF163530)
private val ColorAccentUnderline = Color(0xFF3DC87A)
private val ColorTabSignInSelected = Color(0xFF4255D8)
private val ColorTabSignUpSelected = Color(0xFF6B3B1F)
private val ColorTabContainer = Color(0xFFE8E9EE)
private val ColorTabUnselectedText = Color(0xFF777777)
private val ColorCard = Color.White
private val ColorInputBackground = Color(0xFFF0F3F7)
private val ColorBodyText = Color(0xFF333333)
private val ColorSubtitle = Color(0xFF888888)
private val ColorMuted = Color(0xFFAAAAAA)
private val ColorDivider = Color(0xFFDDDDDD)
private val ColorError = Color(0xFFCC0000)

// ── Screen ────────────────────────────────────────────────────────────────────

@Composable
fun SignInScreen(
    modifier: Modifier = Modifier,
    initialTab: AuthTab = AuthTab.SIGN_IN,
    onAuthSuccess: () -> Unit = {},
    onGoogleClick: () -> Unit = {},
    onFacebookClick: () -> Unit = {},
    onForgotPasswordClick: () -> Unit = {},
    onTermsClick: () -> Unit = {}
) {
    val viewModel: SignInViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf(initialTab) }

    // SignIn local state
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    // SignUp local state
    var fullName by remember { mutableStateOf("") }
    var signUpEmail by remember { mutableStateOf("") }
    var signUpPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var signUpPasswordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ColorBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(60.dp))
        AppHeader(selectedTab = selectedTab)
        Spacer(Modifier.height(32.dp))
        AuthTabSelector(
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it }
        )
        Spacer(Modifier.height(20.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = ColorCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                if (selectedTab == AuthTab.SIGN_IN) {
                    SignInFormContent(
                        email = email,
                        password = password,
                        passwordVisible = passwordVisible,
                        isLoading = uiState.isLoading,
                        onEmailChange = { email = it },
                        onPasswordChange = { password = it },
                        onTogglePasswordVisibility = { passwordVisible = !passwordVisible },
                        onLoginClick = { viewModel.signIn(email, password, onAuthSuccess) },
                        onForgotPasswordClick = onForgotPasswordClick,
                        onGoogleClick = onGoogleClick,
                        onFacebookClick = onFacebookClick
                    )
                } else {
                    SignUpFormContent(
                        fullName = fullName,
                        email = signUpEmail,
                        password = signUpPassword,
                        confirmPassword = confirmPassword,
                        passwordVisible = signUpPasswordVisible,
                        confirmPasswordVisible = confirmPasswordVisible,
                        isLoading = uiState.isLoading,
                        onFullNameChange = { fullName = it },
                        onEmailChange = { signUpEmail = it },
                        onPasswordChange = { signUpPassword = it },
                        onConfirmPasswordChange = { confirmPassword = it },
                        onTogglePasswordVisibility = { signUpPasswordVisible = !signUpPasswordVisible },
                        onToggleConfirmPasswordVisibility = { confirmPasswordVisible = !confirmPasswordVisible },
                        onCreateAccountClick = {
                            viewModel.signUp(fullName, signUpEmail, signUpPassword, onAuthSuccess)
                        },
                        onGoogleClick = onGoogleClick,
                        onFacebookClick = onFacebookClick
                    )
                }
                uiState.error?.let { errorMsg ->
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = errorMsg,
                        color = ColorError,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (uiState.isLoading) {
                    Spacer(Modifier.height(12.dp))
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(28.dp)
                            .align(Alignment.CenterHorizontally),
                        color = if (selectedTab == AuthTab.SIGN_IN) ColorTabSignInSelected else ColorTabSignUpSelected,
                        strokeWidth = 2.dp
                    )
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        TermsFooter(selectedTab = selectedTab, onTermsClick = onTermsClick)
        Spacer(Modifier.height(40.dp))
    }
}

// ── Header ────────────────────────────────────────────────────────────────────
@Composable
private fun AppHeader(selectedTab: AuthTab, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "WellnessBox",
            color = ColorAppTitle,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .width(80.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(ColorAccentUnderline)
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = if (selectedTab == AuthTab.SIGN_IN)
                "Bienvenido de nuevo a tu espacio de equilibrio en WellnessBox."
            else
                "Comienza tu viaje hacia el bienestar integral.",
            color = ColorSubtitle,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            lineHeight = 21.sp
        )
    }
}

// ── Tab selector ──────────────────────────────────────────────────────────────
@Composable
private fun AuthTabSelector(
    selectedTab: AuthTab,
    onTabSelected: (AuthTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50.dp))
            .background(ColorTabContainer)
            .padding(4.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            AuthTabItem(
                label = "Iniciar Sesión",
                selected = selectedTab == AuthTab.SIGN_IN,
                selectedColor = ColorTabSignInSelected,
                onClick = { onTabSelected(AuthTab.SIGN_IN) },
                modifier = Modifier.weight(1f)
            )
            AuthTabItem(
                label = "Registrarse",
                selected = selectedTab == AuthTab.SIGN_UP,
                selectedColor = ColorTabSignUpSelected,
                onClick = { onTabSelected(AuthTab.SIGN_UP) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AuthTabItem(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(46.dp))
            .background(if (selected) selectedColor else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else ColorTabUnselectedText,
            fontSize = 15.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

// ── Sign-In form ──────────────────────────────────────────────────────────────
@Composable
private fun SignInFormContent(
    email: String,
    password: String,
    passwordVisible: Boolean,
    isLoading: Boolean,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onLoginClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onGoogleClick: () -> Unit,
    onFacebookClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        FormField(
            label = "Correo Electrónico",
            value = email,
            onValueChange = onEmailChange,
            placeholder = "ejemplo@flow.com",
            keyboardType = KeyboardType.Email
        )
        Spacer(Modifier.height(16.dp))
        PasswordFormField(
            label = "Contraseña",
            value = password,
            onValueChange = onPasswordChange,
            visible = passwordVisible,
            onToggleVisibility = onTogglePasswordVisibility
        )
        Spacer(Modifier.height(10.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            Text(
                text = "¿Olvidaste tu contraseña?",
                color = ColorTabSignInSelected,
                fontSize = 13.sp,
                modifier = Modifier.clickable(onClick = onForgotPasswordClick)
            )
        }
        Spacer(Modifier.height(22.dp))
        Button(
            onClick = onLoginClick,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ColorTabSignInSelected,
                contentColor = Color.White
            )
        ) {
            Text("Acceder", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(22.dp))
        SocialSection(onGoogleClick = onGoogleClick, onFacebookClick = onFacebookClick)
    }
}

// ── Sign-Up form ──────────────────────────────────────────────────────────────

@Composable
private fun SignUpFormContent(
    fullName: String,
    email: String,
    password: String,
    confirmPassword: String,
    passwordVisible: Boolean,
    confirmPasswordVisible: Boolean,
    isLoading: Boolean,
    onFullNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onToggleConfirmPasswordVisibility: () -> Unit,
    onCreateAccountClick: () -> Unit,
    onGoogleClick: () -> Unit,
    onFacebookClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        FormField(
            label = "Nombre Completo",
            value = fullName,
            onValueChange = onFullNameChange,
            placeholder = "Tu nombre"
        )
        Spacer(Modifier.height(16.dp))
        FormField(
            label = "Correo Electrónico",
            value = email,
            onValueChange = onEmailChange,
            placeholder = "ejemplo@flow.com",
            keyboardType = KeyboardType.Email
        )
        Spacer(Modifier.height(16.dp))
        PasswordFormField(
            label = "Contraseña",
            value = password,
            onValueChange = onPasswordChange,
            visible = passwordVisible,
            onToggleVisibility = onTogglePasswordVisibility
        )
        Spacer(Modifier.height(16.dp))
        PasswordFormField(
            label = "Confirmar Contraseña",
            value = confirmPassword,
            onValueChange = onConfirmPasswordChange,
            visible = confirmPasswordVisible,
            onToggleVisibility = onToggleConfirmPasswordVisibility
        )
        Spacer(Modifier.height(22.dp))
        Button(
            onClick = onCreateAccountClick,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ColorTabSignUpSelected,
                contentColor = Color.White
            )
        ) {
            Text("Crear Cuenta", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(22.dp))
        SocialSection(onGoogleClick = onGoogleClick, onFacebookClick = onFacebookClick)
    }
}

// ── Reusable form fields ──────────────────────────────────────────────────────
@Composable
private fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(modifier = modifier) {
        Text(label, color = ColorBodyText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(6.dp))
        TextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = ColorMuted, fontSize = 14.sp) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = ColorInputBackground,
                unfocusedContainerColor = ColorInputBackground,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                errorIndicatorColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun PasswordFormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    visible: Boolean,
    onToggleVisibility: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(label, color = ColorBodyText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(6.dp))
        TextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text("Tu contraseña", color = ColorMuted, fontSize = 14.sp) },
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                Text(
                    text = if (visible) "🙈" else "👁",
                    fontSize = 18.sp,
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .clickable { onToggleVisibility() }
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = ColorInputBackground,
                unfocusedContainerColor = ColorInputBackground,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                errorIndicatorColor = Color.Transparent
            )
        )
    }
}

// ── Social login ──────────────────────────────────────────────────────────────
@Composable
private fun SocialSection(
    onGoogleClick: () -> Unit,
    onFacebookClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = ColorDivider)
            Text(
                text = "O continúa con",
                color = ColorSubtitle,
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = ColorDivider)
        }
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SocialButton(
                label = "Google",
                iconColor = Color(0xFFEA4335),
                iconLetter = "G",
                onClick = onGoogleClick,
                modifier = Modifier.weight(1f)
            )
            SocialButton(
                label = "Facebook",
                iconColor = Color(0xFF1877F2),
                iconLetter = "f",
                onClick = onFacebookClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
@Composable
private fun SocialButton(
    label: String,
    iconColor: Color,
    iconLetter: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = ColorBodyText
        ),
        border = BorderStroke(1.dp, ColorDivider)
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(iconColor),
            contentAlignment = Alignment.Center
        ) {
            Text(iconLetter, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(8.dp))
        Text(label, fontSize = 14.sp, color = ColorBodyText)
    }
}
// ── Footer ────────────────────────────────────────────────────────────────────
@Composable
private fun TermsFooter(
    selectedTab: AuthTab,
    onTermsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val linkColor = if (selectedTab == AuthTab.SIGN_IN) ColorTabSignInSelected else ColorTabSignUpSelected
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Text("Al continuar, aceptas nuestros ", color = ColorSubtitle, fontSize = 13.sp)
        Text(
            text = "Términos de Servicio",
            color = linkColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable(onClick = onTermsClick)
        )
        Text(".", color = ColorSubtitle, fontSize = 13.sp)
    }
}
