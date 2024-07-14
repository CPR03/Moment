package com.example.itwm104_m005_rosales_moment

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.itwm104_m005_rosales_moment.Authentication.LoginEmail
import com.example.itwm104_m005_rosales_moment.Authentication.LoginPassword
import com.example.itwm104_m005_rosales_moment.Authentication.SignUpEmail
import com.example.itwm104_m005_rosales_moment.Authentication.SignUpPassword
import com.example.itwm104_m005_rosales_moment.Model.AuthModel

@Composable
fun Navigation() {
  val context = LocalContext.current
  val navController = rememberNavController()

  // Initialize user info and check login state
  LaunchedEffect(key1 = Unit) {
    AuthModel.initializeUserInfo()
    if (AuthModel.isLoggedIn()) {
      navController.navigate(Routes.WELCOME) { popUpTo(Routes.SPLASH) { inclusive = true } }
    }
  }

  NavHost(navController = navController, startDestination = Routes.SPLASH) {

    // Splash screen
    composable(
        route = Routes.SPLASH,
        enterTransition = {
          slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(500))
        },
        exitTransition = {
          slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(500))
        }) {
          Splash(
              navigateTo = { navController.navigate(Routes.SIGNUP) }, navController = navController)
        }

    // Sign up email screen
    composable(
        route = Routes.SIGNUP,
        enterTransition = {
          slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(500))
        },
        exitTransition = {
          slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(500))
        }) {
          SignUpEmail(navigateTo = { email -> navController.navigate("signUpPassword/$email") })
        }

    // Sign up password screen
    composable(
        route = Routes.SIGNUPPASSWORD,
        enterTransition = {
          slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(500))
        },
        exitTransition = {
          slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(500))
        },
        arguments = listOf(navArgument("email") { type = NavType.StringType })) { backStackEntry ->
          val email = backStackEntry.arguments?.getString("email") ?: ""
          SignUpPassword(email = email, navigateTo = { navController.navigate(Routes.LOGIN) })
        }

    // Login screen
    composable(
        route = Routes.LOGIN,
        enterTransition = {
          slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(500))
        },
        exitTransition = {
          slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(500))
        }) {
          LoginEmail(navigateTo = { navController.navigate(Routes.WELCOME) })
        }

    composable(
        route = Routes.LOGINPASSWORD,
        arguments = listOf(navArgument("email") { type = NavType.StringType })) { backStackEntry ->
          val email = backStackEntry.arguments?.getString("email") ?: ""
          LoginPassword(email = email, navigateTo = { Routes.MAIN })
        }

    // Welcome screen
    composable(
        route = Routes.WELCOME,
        enterTransition = {
          slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(500))
        }) {
          Welcome(navigateTo = { navController.navigate(Routes.MAIN) })
        }

    // Profile screen
    composable(
        route = Routes.PROFILE,
        enterTransition = {
          slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(500))
        },
        exitTransition = {
          slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(500))
        }) {
          Profile(navigateTo = { navController.navigate(Routes.SPLASH) }, navController)
        }

    // Main screen
    composable(
        route = Routes.MAIN,
        enterTransition = {
          slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(500))
        },
        exitTransition = {
          slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(500))
        }) {
          MainScreen(context, navController)
        }
  }
}

object Routes {
  const val SPLASH = "splash"
  const val MAIN = "main"
  const val SIGNUP = "signUpEmail"
  const val SIGNUPPASSWORD = "signUpPassword/{email}"
  const val LOGIN = "loginEmail"
  const val LOGINPASSWORD = "loginPassword/{email}"
  const val WELCOME = "welcome"
  const val PROFILE = "profile"
}
