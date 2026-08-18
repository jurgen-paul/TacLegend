package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.AppDatabase
import com.example.data.repository.TacRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.AuthViewModel
import com.example.ui.dashboard.DashboardScreen
import com.example.ui.dashboard.DashboardViewModel
import com.example.ui.theme.TacLegendTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val database = AppDatabase.getDatabase(applicationContext)
    val repository = TacRepository(database = database)

    setContent {
      TacLegendTheme {
        TacLegendApp(repository = repository)
      }
    }
  }
}

@Composable
fun TacLegendApp(
  repository: TacRepository,
  modifier: Modifier = Modifier
) {
  val navController = rememberNavController()

  val authViewModel: AuthViewModel = viewModel {
    AuthViewModel(repository)
  }

  val dashboardViewModel: DashboardViewModel = viewModel {
    DashboardViewModel(repository)
  }

  NavHost(
    navController = navController,
    startDestination = "auth",
    modifier = modifier.fillMaxSize()
  ) {
    composable("auth") {
      AuthScreen(
        viewModel = authViewModel,
        onAuthSuccess = {
          navController.navigate("dashboard") {
            popUpTo("auth") { inclusive = true }
          }
        }
      )
    }

    composable("dashboard") {
      DashboardScreen(
        viewModel = dashboardViewModel,
        onLogoutToAuth = {
          navController.navigate("auth") {
            popUpTo("dashboard") { inclusive = true }
          }
        }
      )
    }
  }
}
