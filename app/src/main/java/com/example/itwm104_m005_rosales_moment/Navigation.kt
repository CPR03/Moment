package com.example.itwm104_m005_rosales_moment

import android.window.SplashScreen
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun Navigation() {
    val context = LocalContext.current
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(route = Routes.SPLASH) {
            Splash(navigateToMainScreen = { navController.navigate(Routes.MAIN) })
        }
        composable(route = Routes.MAIN) { MainScreen(context) }
    }
}

object Routes {
    const val SPLASH = "splash"
    const val MAIN = "main"
}




