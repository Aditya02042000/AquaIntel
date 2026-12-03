package com.example.aquaintel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.example.aquaintel.data.local.ThemeManager
import com.example.aquaintel.navigation.Screen
import com.example.aquaintel.ui.screens.*
import com.example.aquaintel.ui.theme.AquaIntelTheme
import com.example.aquaintel.ui.viewmodel.AuthViewModel
import com.example.aquaintel.ui.viewmodel.WaterQualityViewModel
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val themeManager = remember { ThemeManager(context) }
            val isDarkMode by themeManager.isDarkMode.collectAsState(initial = false)

            AquaIntelTheme(darkTheme = isDarkMode) {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp() {
    val authViewModel = remember { AuthViewModel() }
    val waterViewModel = remember { WaterQualityViewModel() }

    val auth = remember { FirebaseAuth.getInstance() }
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Splash) }

    val user by authViewModel.currentUser.collectAsState()
    val samples by waterViewModel.samples.collectAsState()

    var isUserLoaded by remember { mutableStateOf(false) }
    var splashFinished by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            authViewModel.loadCurrentUser()
            waterViewModel.loadSamples()
        }
        isUserLoaded = true
    }

    LaunchedEffect(isUserLoaded, splashFinished) {
        if (isUserLoaded && splashFinished && currentScreen == Screen.Splash) {
            if (auth.currentUser != null) {
                currentScreen = Screen.Dashboard
            } else {
                currentScreen = Screen.Login
            }
        }
    }

    when (currentScreen) {
        Screen.Splash -> SplashScreen {
            splashFinished = true
        }
        Screen.Login -> LoginScreen(
            onLogin = {
                authViewModel.loadCurrentUser()
                waterViewModel.loadSamples()
                currentScreen = Screen.Dashboard
            },
            onGuestLogin = {
                authViewModel.loginGuest {
                    waterViewModel.loadSamples()
                    currentScreen = Screen.Dashboard
                }
            },
            onSignUp = { currentScreen = Screen.SignUp }
        )
        Screen.SignUp -> SignUpScreen(
            onSignUp = { newUser ->
                authViewModel.setUser(newUser)
                currentScreen = Screen.Onboarding
            },
            onBack = { currentScreen = Screen.Login }
        )
        Screen.Onboarding -> OnboardingScreen(
            user = user,
            onComplete = { updatedUser ->
                authViewModel.updateUserProfile(updatedUser) {
                    currentScreen = Screen.Dashboard
                }
            }
        )
        Screen.Dashboard -> DashboardScreen(
            user = user,
            samples = samples,
            onNavigate = { currentScreen = it },
            onAddSample = { src, ph, turb, tds, temp, doVal, notes ->
                waterViewModel.validateAndAddSample(src, ph, turb, tds, temp, doVal, notes) {}
            },
            onDeleteSample = { sampleId ->
                waterViewModel.deleteSample(sampleId)
            },
            onLogout = {
                authViewModel.logout {
                    currentScreen = Screen.Login
                }
            }
        )
        Screen.AddSample -> SampleHistoryScreen(
            samples = samples,
            onNavigate = { currentScreen = it },
            onAddSample = { src, ph, turb, tds, temp, doVal, notes ->
                waterViewModel.validateAndAddSample(src, ph, turb, tds, temp, doVal, notes) {}
            },
            onDeleteSample = { sampleId ->
                waterViewModel.deleteSample(sampleId)
            },
            onBack = { currentScreen = Screen.Dashboard }
        )
        Screen.SampleHistory -> SampleHistoryScreen(
            samples = samples,
            onNavigate = { currentScreen = it },
            onAddSample = { src, ph, turb, tds, temp, doVal, notes ->
                waterViewModel.validateAndAddSample(src, ph, turb, tds, temp, doVal, notes) {}
            },
            onDeleteSample = { sampleId ->
                waterViewModel.deleteSample(sampleId)
            },
            onBack = { currentScreen = Screen.Dashboard }
        )
        Screen.Chat -> ChatScreen(
            onBack = { currentScreen = Screen.Dashboard }
        )
        Screen.Report -> ReportScreen(
            user = user,
            samples = samples,
            onBack = { currentScreen = Screen.Dashboard }
        )
        Screen.ReportUpload -> ReportUploadScreen(
            onSampleExtracted = { extractedSample ->
                waterViewModel.updateSample(extractedSample) {
                    currentScreen = Screen.Dashboard
                }
            },
            onBack = { currentScreen = Screen.Dashboard }
        )
        Screen.Profile -> ProfileScreen(
            user = user,
            onUpdate = { updatedUser ->
                authViewModel.updateUserProfile(updatedUser)
            },
            onNavigate = { currentScreen = it },
            onBack = { currentScreen = Screen.Dashboard }
        )
        Screen.Settings -> SettingsScreen(
            onBack = { currentScreen = Screen.Profile }
        )
    }
}
