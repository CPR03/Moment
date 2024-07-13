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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberImagePainter
import com.example.itwm104_m005_rosales_moment.Model.AuthModel
import com.example.itwm104_m005_rosales_moment.Model.MainViewModel
import com.example.itwm104_m005_rosales_moment.Model.MainViewModelFactory

@Composable
fun Splash(navigateTo: () -> Unit, navController: NavController) {
  val context = LocalContext.current
  val viewModel: MainViewModel = viewModel(factory = MainViewModelFactory(context))
  val firebaseMoments by viewModel.firebaseMoments.collectAsState(initial = emptyList())
  val moments by viewModel.momentsData.collectAsState()
    val authModel = AuthModel

  //LaunchedEffect(key1 = Unit) { viewModel.fetchMoments(context) }

  // Get the first moment from the list
  val moment = firebaseMoments.lastOrNull()

  Surface(color = Color(android.graphics.Color.parseColor("#16181B"))) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {

          Text(text = "Moment", color = Color.White, fontFamily = poppinsBold, fontSize = 50.sp)
          Text(
              text = "Capture moment. Blog of life.",
              color = Color.White,
              fontFamily = poppins,
              fontSize = 22.sp)
        }

    Column(
        modifier = Modifier.fillMaxSize().padding(bottom = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom) {
          // Create an Account button
          Button(
              modifier = Modifier.width(200.dp).height(55.dp),
              onClick = { navigateTo() },
              colors =
                  ButtonDefaults.buttonColors(
                      containerColor = Color(android.graphics.Color.parseColor("#1B85F3")),
                  )) {
                Text(text = "Create an account")
              }

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = "Login",
            modifier = Modifier.clickable { navController.navigate(Routes.LOGIN) },
            fontSize = 18.sp,
            color = Color(android.graphics.Color.parseColor("#1B85F3"))
        )
        }
  }
}
