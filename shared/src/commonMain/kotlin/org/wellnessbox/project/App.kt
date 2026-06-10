package org.wellnessbox.project

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import org.wellnessbox.project.data.auth.AuthRepository
import org.wellnessbox.project.ui.screens.login.LoginScreen
import org.wellnessbox.project.ui.screens.main.MainScreen
import org.wellnessbox.project.ui.screens.signin.AuthTab
import org.wellnessbox.project.ui.screens.signin.SignInScreen

private enum class AppScreen { LOGIN, SIGN_IN, MAIN }

@Composable
@Preview
fun App() {
    val authRepo = remember { AuthRepository() }
    var screen by remember {
        mutableStateOf(if (authRepo.currentUser != null) AppScreen.MAIN else AppScreen.LOGIN)
    }
    var signInInitialTab by remember { mutableStateOf(AuthTab.SIGN_IN) }

    when (screen) {
        AppScreen.LOGIN -> LoginScreen(
            onLoginClick = {
                signInInitialTab = AuthTab.SIGN_IN
                screen = AppScreen.SIGN_IN
            },
            onRegisterClick = {
                signInInitialTab = AuthTab.SIGN_UP
                screen = AppScreen.SIGN_IN
            },
            onGuestClick = { screen = AppScreen.MAIN }
        )
        AppScreen.SIGN_IN -> SignInScreen(
            initialTab = signInInitialTab,
            onAuthSuccess = { screen = AppScreen.MAIN }
        )
        AppScreen.MAIN -> MainScreen(
            onLogoutClick = { screen = AppScreen.LOGIN }
        )
    }
}
