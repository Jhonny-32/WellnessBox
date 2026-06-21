package org.wellnessbox.project

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.coroutines.launch
import org.wellnessbox.project.data.auth.AuthRepository
import org.wellnessbox.project.data.local.OnboardingLocalDataSource
import org.wellnessbox.project.data.local.wellnessDatabase
import org.wellnessbox.project.data.profile.UserProfileRepository
import org.wellnessbox.project.ui.screens.login.LoginScreen
import org.wellnessbox.project.ui.screens.main.MainScreen
import org.wellnessbox.project.ui.screens.onboarding.OnboardingScreen
import org.wellnessbox.project.ui.screens.signin.SignInScreen
import org.wellnessbox.project.ui.screens.splash.SplashScreen

private enum class AppScreen { SPLASH, LOGIN, SIGN_IN, ONBOARDING, MAIN }

@Composable
@Preview
fun App() {
    val authRepo = remember { AuthRepository() }
    val profileRepo = remember { UserProfileRepository() }
    val onboardingDs = remember {
        OnboardingLocalDataSource(runCatching { wellnessDatabase }.getOrNull())
    }
    val scope = rememberCoroutineScope()
    var screen by remember { mutableStateOf(AppScreen.SPLASH) }

    // Decide si el usuario debe ir a Main u Onboarding. Usa el flag local como
    // ruta rápida/offline y, si no, consulta Firestore (estado multi-dispositivo),
    // cacheándolo localmente para los próximos arranques.
    suspend fun resolveScreenFor(userId: String): AppScreen {
        if (onboardingDs.isCompleted(userId)) return AppScreen.MAIN
        val completedRemote = profileRepo.isOnboardingCompleted(userId)
        if (completedRemote) {
            runCatching { onboardingDs.markCompleted(userId) }
            return AppScreen.MAIN
        }
        return AppScreen.ONBOARDING
    }

    when (screen) {
        AppScreen.SPLASH -> SplashScreen(
            onFinished = {
                val user = authRepo.currentUser
                if (user != null) {
                    scope.launch { screen = resolveScreenFor(user.uid) }
                } else {
                    screen = AppScreen.LOGIN
                }
            }
        )
        AppScreen.LOGIN -> LoginScreen(
            onAuthSuccess = {
                val userId = authRepo.currentUser?.uid
                if (userId.isNullOrEmpty()) {
                    screen = AppScreen.MAIN
                } else {
                    scope.launch { screen = resolveScreenFor(userId) }
                }
            },
            onRegisterClick = { screen = AppScreen.SIGN_IN },
            onGuestClick = { screen = AppScreen.MAIN }
        )
        AppScreen.SIGN_IN -> SignInScreen(
            onAuthSuccess = { screen = AppScreen.ONBOARDING },
            onBackToLoginClick = { screen = AppScreen.LOGIN }
        )
        AppScreen.ONBOARDING -> OnboardingScreen(
            onFinish = { screen = AppScreen.MAIN },
            onBack = { screen = AppScreen.LOGIN }
        )
        AppScreen.MAIN -> MainScreen(
            onLogoutClick = { screen = AppScreen.LOGIN }
        )
    }
}
