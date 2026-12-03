package com.example.aquaintel.navigation

sealed class Screen {
    object Splash : Screen()
    object Login : Screen()
    object SignUp : Screen()
    object Onboarding : Screen()
    object Dashboard : Screen()
    object AddSample : Screen()
    object SampleHistory : Screen()
    object Report : Screen()
    object ReportUpload : Screen()
    object Chat : Screen()
    object Profile : Screen()
    object Settings : Screen()
}
