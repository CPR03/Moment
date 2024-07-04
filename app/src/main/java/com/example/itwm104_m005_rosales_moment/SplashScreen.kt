package com.example.itwm104_m005_rosales_moment

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import coil.compose.rememberImagePainter
import com.example.itwm104_m005_rosales_moment.Model.MainViewModel
import com.example.itwm104_m005_rosales_moment.Model.MainViewModelFactory

@Composable
fun Splash(navigateToMainScreen: () -> Unit) {
  val context = LocalContext.current
  val viewModel: MainViewModel = viewModel(factory = MainViewModelFactory(context))
  val firebaseMoments by viewModel.firebaseMoments.collectAsState(initial = emptyList())
  val moments by viewModel.momentsData.collectAsState()

  //LaunchedEffect(key1 = Unit) { viewModel.fetchMoments(context) }

  // Get the first moment from the list
  val moment = firebaseMoments.lastOrNull()

  Surface(color = Color(android.graphics.Color.parseColor("#16181B"))) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {

          // Display the image, title, and description of the moment
//          moments.forEach { moment ->
//            val painter = rememberImagePainter(data = moment.uri)
//            Image(
//                painter = painter,
//                contentDescription = "Moment Image",
//                contentScale = ContentScale.Crop,
//                modifier = Modifier.clip(RoundedCornerShape(10.dp)).size(200.dp))
//            Text(text = moment.title, color = Color.White, fontSize = 30.sp)
//            Text(text = moment.description, color = Color.White, fontSize = 22.sp)
//          }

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
          // Continue button
          Button(
              modifier = Modifier.width(200.dp).height(55.dp),
              onClick = { navigateToMainScreen() },
              colors =
                  ButtonDefaults.buttonColors(
                      containerColor = Color(android.graphics.Color.parseColor("#1B85F3")),
                  )) {
                Text(text = "Continue")
              }
        }
  }
}
