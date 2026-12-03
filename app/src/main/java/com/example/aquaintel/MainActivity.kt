package com.example.aquaintel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.example.aquaintel.data.local.ThemeManager
import com.example.aquaintel.data.model.User
import com.example.aquaintel.data.remote.FirebaseUtils
import com.example.aquaintel.navigation.Screen
import com.example.aquaintel.ui.screens.*
import com.example.aquaintel.ui.theme.AquaIntelTheme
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
    val auth = remember { FirebaseAuth.getInstance() }
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Splash) }
    var user by remember { mutableStateOf(User()) }
    var isUserLoaded by remember { mutableStateOf(false) }
    var splashFinished by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            FirebaseUtils.getUser { loadedUser ->
                if (loadedUser != null) user = loadedUser
                isUserLoaded = true
            }
        } else {
            isUserLoaded = true
        }
    }

    LaunchedEffect(isUserLoaded, splashFinished) {
        if (isUserLoaded && splashFinished && currentScreen == Screen.Splash) {
            if (auth.currentUser != null) {
                currentScreen = if (user.age == "0" || user.age.isBlank()) Screen.Onboarding else Screen.Dashboard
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
                val fbUser = auth.currentUser
                if (fbUser != null) {
                    user = user.copy(
                        name = fbUser.displayName ?: user.name,
                        email = fbUser.email ?: user.email
                    )
                }
                currentScreen = Screen.Dashboard
                FirebaseUtils.getUser { loadedUser ->
                    if (loadedUser != null) {
                        user = loadedUser
                    } else if (user.age == "0" || user.age.isBlank()) {
                        currentScreen = Screen.Onboarding
                    }
                }
            },
            onGuestLogin = {
                user = User(
                    name = "Alex Rivera",
                    email = "demo@aquaintel.app",
                    age = "28",
                    height = "175",
                    weight = "70",
                    gender = "Male",
                    isPro = true,
                    healthScore = 88,
                    joinDate = "Dec 2026",
                    heartRate = "72",
                    bloodPressure = "121/80",
                    oxygenLevel = "98",
                    sleepHours = "7.4"
                )
                currentScreen = Screen.Dashboard
            },
            onSignUp = { currentScreen = Screen.SignUp }
        )
        Screen.SignUp -> SignUpScreen(
            onSignUp = { newUser ->
                user = newUser
                currentScreen = Screen.Onboarding
            },
            onBack = { currentScreen = Screen.Login }
        )
        Screen.Onboarding -> OnboardingScreen(
            user = user,
            onComplete = { updatedUser ->
                user = updatedUser
                currentScreen = Screen.Dashboard
                FirebaseUtils.saveUser(updatedUser) {}
            }
        )
        Screen.Dashboard -> DashboardScreen(
            user = user,
            onNavigate = { currentScreen = it },
            onLogout = {
                auth.signOut()
                currentScreen = Screen.Login
            }
        )
        Screen.Home -> HomeScreen(
            user = user,
            onNavigate = { currentScreen = it },
            onBack = { currentScreen = Screen.Dashboard }
        )
        Screen.BloodPressure -> BloodPressureScreen(
            onNavigate = { currentScreen = it }
        )
        Screen.HeartRate -> HeartRateScreen(
            onBack = { currentScreen = Screen.Home }
        )
        Screen.Sleep -> SleepScreen(
            onNavigate = { currentScreen = it }
        )
        Screen.Nutrition -> NutritionScreen(
            onNavigate = { currentScreen = it }
        )
        Screen.Activity -> ActivityScreen(
            onNavigate = { currentScreen = it }
        )
        Screen.Chat -> ChatScreen(
            onBack = { currentScreen = Screen.Dashboard }
        )
        Screen.Report -> ReportScreen(
            user = user,
            onBack = { currentScreen = Screen.Dashboard }
        )
        Screen.ReportUpload -> ReportUploadScreen(
            user = user,
            onReportAnalyzed = { updatedUser ->
                user = updatedUser
                FirebaseUtils.saveUser(updatedUser) {
                    currentScreen = Screen.Dashboard
                }
            },
            onBack = { currentScreen = Screen.Dashboard }
        )
        Screen.Profile -> ProfileScreen(
            user = user,
            onUpdate = { updatedUser ->
                user = updatedUser
                FirebaseUtils.saveUser(updatedUser) {}
            },
            onNavigate = { currentScreen = it },
            onBack = { currentScreen = Screen.Dashboard }
        )
        Screen.Settings -> SettingsScreen(
            onBack = { currentScreen = Screen.Profile }
        )
    }
}
