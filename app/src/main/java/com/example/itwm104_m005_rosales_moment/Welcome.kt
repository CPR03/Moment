package com.example.itwm104_m005_rosales_moment

import androidx.compose.foundation.Image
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.itwm104_m005_rosales_moment.Model.AuthModel

@Composable
fun Welcome(navigateTo: () -> Unit) {
  val authViewModel: AuthModel = AuthModel
  val userEmail by authViewModel.userEmail.collectAsState()
  val userId by authViewModel.userId.collectAsState()
  val userDisplayName by authViewModel.userDisplayName.collectAsState()
  val userPhotoUrl by authViewModel.userPhotoUrl.collectAsState()

  Surface(color = Color(android.graphics.Color.parseColor("#16181B"))) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {

          // Display photo
          if (userPhotoUrl != null) {
            val painter = rememberAsyncImagePainter(model = userPhotoUrl)
            Image(
                painter = painter,
                contentDescription = "User Photo",
                modifier = Modifier.size(135.dp).clip(RoundedCornerShape(100.dp)),
                contentScale = ContentScale.Crop)

            Spacer(modifier = Modifier.height(40.dp))
          }

          Text(
              text =
                  if (userDisplayName.isNullOrEmpty())
                      "Welcome, ${userEmail?.substringBefore('@') ?: "User"}"
                  else "Welcome, $userDisplayName",
              color = Color.White,
              fontFamily = poppinsBold,
              fontSize = 40.sp,
              textAlign = TextAlign.Center)

          Spacer(modifier = Modifier.height(20.dp))

          Text(
              text = "Ready to capture moment?",
              color = Color.White,
              fontFamily = poppins,
              fontSize = 22.sp)
        }

    Column(
        modifier = Modifier.fillMaxSize().padding(bottom = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom) {
          // Start button
          Button(
              modifier = Modifier.width(200.dp).height(55.dp),
              onClick = { navigateTo() },
              colors =
                  ButtonDefaults.buttonColors(
                      containerColor = Color(android.graphics.Color.parseColor("#1B85F3")),
                  )) {
                Text(text = "Start")
              }

          Spacer(modifier = Modifier.height(16.dp))
        }
  }
}
