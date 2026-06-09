package com.example.ekrandaayet.ui.navigation

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Main : Screen("main")
    
    // Bottom tabs destinations
    object Home : Screen("home")
    object Favorites : Screen("favorites")
    object Settings : Screen("settings")
    
    // Sub-screens
    object Preview : Screen("preview/{verseId}") {
        fun createRoute(verseId: Int) = "preview/$verseId"
    }
}
