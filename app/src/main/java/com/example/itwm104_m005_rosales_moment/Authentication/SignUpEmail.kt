package com.example.itwm104_m005_rosales_moment.Authentication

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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.itwm104_m005_rosales_moment.Model.AuthModel
import com.example.itwm104_m005_rosales_moment.R
import com.example.itwm104_m005_rosales_moment.poppinsBold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpEmail(navigateTo: (String) -> Unit) {
  var email by remember { mutableStateOf("") }
  val authViewModel = viewModel<AuthModel>()

  var isEmailValid by remember { mutableStateOf(true) }
  var isEmailEmpty by remember { mutableStateOf(false) }

  val validateEmail = {
    isEmailEmpty = email.isEmpty()
    isEmailValid = android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() && !isEmailEmpty
    if (isEmailValid && !isEmailEmpty) {
      navigateTo(email)
    }
  }

  Surface(color = Color(android.graphics.Color.parseColor("#16181B"))) {
    Column(
        modifier = Modifier.fillMaxSize().padding(start = 50.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center) {
          Text(
              text = "What's your email?",
              color = Color.White,
              fontFamily = poppinsBold,
              fontSize = 27.sp)

          Spacer(modifier = Modifier.height(10.dp))

          // Email text field
          OutlinedTextField(
              modifier = Modifier.width(350.dp),
              shape = RoundedCornerShape(15.dp),
              placeholder = { Text("Enter your email") },
              value = email,
              onValueChange = {
                email = it
                isEmailValid = true
                isEmailEmpty = false
              },
              label = {
                if (isEmailEmpty) Text("Email cannot be empty", color = Color.Red)
                else if (!isEmailValid) Text("Please enter correct email format", color = Color.Red)
                else Text("Email", color = Color.White)
              },
              colors =
                  TextFieldDefaults.outlinedTextFieldColors(
                      unfocusedTextColor = Color.White,
                      focusedTextColor = Color.White,
                      focusedBorderColor =
                          if (!isEmailValid || isEmailEmpty) Color.Red
                          else Color(android.graphics.Color.parseColor("#1B85F3")),
                      unfocusedBorderColor =
                          if (!isEmailValid || isEmailEmpty) Color.Red
                          else Color(android.graphics.Color.parseColor("#606873")),
                      cursorColor = Color(android.graphics.Color.parseColor("#1B85F3"))))
        }
  }

  Column(
      modifier = Modifier.fillMaxSize().padding(bottom = 80.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Bottom) {
        // Continue button
        Button(
            modifier = Modifier.width(200.dp).height(55.dp),
            onClick = validateEmail,
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = Color(android.graphics.Color.parseColor("#1B85F3")),
                )) {
              Text(text = "Continue")
              Spacer(modifier = Modifier.width(10.dp))
              Image(
                  painter = painterResource(id = R.drawable.rightarrow),
                  contentDescription = "Continue",
                  modifier = Modifier.size(20.dp))
            }
      }
}
