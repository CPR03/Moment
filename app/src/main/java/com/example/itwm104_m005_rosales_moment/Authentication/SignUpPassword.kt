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
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.itwm104_m005_rosales_moment.Model.AuthModel
import com.example.itwm104_m005_rosales_moment.R
import com.example.itwm104_m005_rosales_moment.poppins
import com.example.itwm104_m005_rosales_moment.poppinsBold
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpPassword(email: String, navigateTo: () -> Unit) {
  var password by remember { mutableStateOf("") }
  var passwordVisible by remember { mutableStateOf(false) }
  val authViewModel = viewModel<AuthModel>()
  var showError by remember { mutableStateOf(false) }
  var showEmptyError by remember { mutableStateOf(false) }

  fun signUpWithEmailPassword() {
    if (password.isEmpty()) {
      showEmptyError = true
      return
    } else {
      showEmptyError = false
    }

    if (password.length in 1..7) {
      showError = true
      return
    } else {
      showError = false
    }

    FirebaseAuth.getInstance()
        .createUserWithEmailAndPassword(email, password)
        .addOnCompleteListener { task ->
          if (task.isSuccessful) {
            navigateTo()
          } else {
            // Handle errors
          }
        }
  }

  Surface(color = Color(android.graphics.Color.parseColor("#16181B"))) {
    Column(
        modifier = Modifier.fillMaxSize().padding(start = 50.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center) {
          Text(
              text = "Choose password.",
              color = Color.White,
              fontFamily = poppinsBold,
              fontSize = 27.sp)

          Spacer(modifier = Modifier.height(10.dp))

          // Password field
          OutlinedTextField(
              modifier = Modifier.width(350.dp),
              shape = RoundedCornerShape(15.dp),
              placeholder = { Text("Enter your password") },
              value = password,
              onValueChange = {
                password = it
                showError = false
                showEmptyError = false
              },
              label = {
                if (showError) {
                  Text("Password must be at least 8 characters long", color = Color.Red)
                } else {
                  Text("Password", color = Color.White)
                }

                if (showEmptyError) {
                  Text("Password is required", color = Color.Red)
                } else {
                  //Text("Password", color = Color.White)
                }
              },
              colors =
                  TextFieldDefaults.outlinedTextFieldColors(
                      unfocusedTextColor = Color.White,
                      focusedTextColor = Color.White,
                      focusedBorderColor =
                          if (showError || showEmptyError) Color.Red
                          else Color(android.graphics.Color.parseColor("#1B85F3")),
                      unfocusedBorderColor =
                          if (showError || showEmptyError) Color.Red
                          else Color(android.graphics.Color.parseColor("#1B85F3")),
                      cursorColor = Color(android.graphics.Color.parseColor("#1B85F3"))),
              visualTransformation =
                  if (passwordVisible) VisualTransformation.None
                  else PasswordVisualTransformation(),
              trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                  Image(
                      painter =
                          painterResource(
                              id =
                                  if (passwordVisible) R.drawable.visibility
                                  else R.drawable.visibility_off),
                      contentDescription =
                          if (passwordVisible) "Hide password" else "Show password",
                      modifier = Modifier.size(20.dp))
                }
              })

          Spacer(modifier = Modifier.height(15.dp))
          Text(
              text = "Your password must be at least 8 characters long.",
              color = Color.White,
              fontFamily = poppins,
              fontSize = 13.sp)
        }
  }

  Column(
      modifier = Modifier.fillMaxSize().padding(bottom = 80.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Bottom) {
        // Continue button
        Button(
            modifier = Modifier.width(200.dp).height(55.dp),
            onClick = { signUpWithEmailPassword() },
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
