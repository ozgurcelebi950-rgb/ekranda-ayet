package com.example.ekrandaayet

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ekrandaayet.ui.MainViewModel
import com.example.ekrandaayet.ui.navigation.MainScreen
import com.example.ekrandaayet.ui.navigation.Screen
import com.example.ekrandaayet.ui.onboarding.OnboardingScreen
import com.example.ekrandaayet.ui.preview.PreviewScreen
import com.example.ekrandaayet.ui.theme.EkrandaAyetTheme

class MainActivity : ComponentActivity() {
    
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { }
            // 1. Theme Configuration
            val themeStr by viewModel.theme.collectAsState()
            val darkTheme = when (themeStr) {
                "light" -> false
                "dark" -> true
                else -> isSystemInDarkTheme()
            }

            EkrandaAyetTheme(darkTheme = darkTheme, dynamicColor = false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val rootNavController = rememberNavController()
                    val onboardingCompleted by viewModel.onboardingCompleted.collectAsState()

                    LaunchedEffect(onboardingCompleted) {
                        if (onboardingCompleted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            ContextCompat.checkSelfPermission(
                                this@MainActivity,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }

                    // Toast message event collector
                    LaunchedEffect(key1 = Unit) {
                        viewModel.uiEvent.collect { message ->
                            Toast.makeText(this@MainActivity, message, Toast.LENGTH_LONG).show()
                        }
                    }

                    // 2. Navigation Routing Flow
                    // We check if onboarding is completed to decide where to start
                    val startDest = if (onboardingCompleted) Screen.Main.route else Screen.Onboarding.route
                    
                    NavHost(
                        navController = rootNavController,
                        startDestination = startDest
                    ) {
                        // Onboarding Screen
                        composable(Screen.Onboarding.route) {
                            OnboardingScreen(
                                viewModel = viewModel,
                                onStartClick = {
                                    rootNavController.navigate(Screen.Main.route) {
                                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // Main Container Screen (Tabs)
                        composable(Screen.Main.route) {
                            MainScreen(
                                viewModel = viewModel,
                                rootNavController = rootNavController
                            )
                        }

                        // Preview Screen (Full screen)
                        composable(
                            route = Screen.Preview.route,
                            arguments = listOf(navArgument("verseId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val verseId = backStackEntry.arguments?.getInt("verseId") ?: -1
                            PreviewScreen(
                                viewModel = viewModel,
                                verseId = verseId,
                                onBackClick = {
                                    rootNavController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
