package com.example.itwm104_m005_rosales_moment

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberImagePainter
import com.example.itwm104_m005_rosales_moment.Model.MainViewModel
import com.example.itwm104_m005_rosales_moment.Model.MainViewModelFactory
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.itwm104_m005_rosales_moment.Model.AuthModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun Profile(navigateTo: () -> Unit, navController: NavController) {
    val authViewModel: AuthModel = AuthModel
    val userEmail by authViewModel.userEmail.collectAsState()
    val userId by authViewModel.userId.collectAsState()

    // Logout function
    fun logout() {
        FirebaseAuth.getInstance().signOut()
        navController.navigate(Routes.SPLASH) {
            popUpTo(Routes.SPLASH) { inclusive = true }
        }
    }

    Surface(color = Color(android.graphics.Color.parseColor("#16181B"))) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Your Profile",
                color = Color.White,
                fontFamily = poppinsBold,
                fontSize = 45.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = "${userEmail?.substringBefore('@') ?: "User"}",
                color = Color.White,
                fontFamily = poppinsBold,
                fontSize = 27.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Email: $userEmail",
                color = Color.White,
                fontFamily = poppins,
                fontSize = 16.sp
            )
            Text(
                text = "User ID: $userId",
                color = Color.White,
                fontFamily = poppins,
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(50.dp))

            Text(
                text = "Moment",
                color = Color.White,
                fontFamily = poppinsBold,
                fontSize = 18.sp
            )

            Text(
                text = "Capture Moment. Blog of life. \n2024.",
                color = Color.White,
                fontFamily = poppins,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom
        ) {
            // Start button
            Button(
                modifier = Modifier
                    .width(200.dp)
                    .height(55.dp),
                onClick = { logout() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(android.graphics.Color.parseColor("#505457")),
                )
            ) {
                Text(text = "Logout")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
