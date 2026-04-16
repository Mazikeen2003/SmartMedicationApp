package com.example.smartmedicationapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.smartmedicationapp.ui.screens.add_edit.AddEditMedicationScreen
import com.example.smartmedicationapp.ui.screens.home.HomeScreen
import com.example.smartmedicationapp.ui.theme.SmartMedicationAppTheme
import dagger.hilt.android.AndroidEntryPoint

import com.example.smartmedicationapp.notification.NotificationHelper

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize notification channel
        NotificationHelper(this).createNotificationChannel()
        
        // Request notification permission for Android 13+
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != 
                PackageManager.PERMISSION_GRANTED) {
                val requestPermissionLauncher = registerForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { isGranted: Boolean ->
                    // Handle permission result if needed
                }
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        enableEdgeToEdge()
        setContent {
            SmartMedicationAppTheme {
                MedicationApp()
            }
        }
    }
}

@Composable
fun MedicationApp() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                onAddMedicationClick = {
                    navController.navigate("add_edit/-1")
                },
                onEditMedicationClick = { medicationId ->
                    navController.navigate("add_edit/$medicationId")
                }
            )
        }
        composable(
            route = "add_edit/{medicationId}",
            arguments = listOf(
                navArgument("medicationId") {
                    type = NavType.IntType
                }
            )
        ) {
            AddEditMedicationScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
