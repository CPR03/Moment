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
import com.example.itwm104_m005_rosales_moment.poppins
import com.example.itwm104_m005_rosales_moment.poppinsBold
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginPassword(email: String, navigateTo: () -> Unit) {
    var password by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf(false) }
    val authViewModel = viewModel<AuthModel>()

    fun loginUser(password: String, callback: (Boolean) -> Unit) {
        val auth = FirebaseAuth.getInstance()
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                callback(true)
            } else {
                if (task.exception != null) {
                    val errorCode = (task.exception as FirebaseAuthException).errorCode
                    if (errorCode == "ERROR_USER_NOT_FOUND") {
                        callback(false)
                    } else {
                        // Handle other errors if needed
                        callback(false)
                    }
                } else {
                    callback(false)
                }
            }
        }
    }

    Surface(color = Color(android.graphics.Color.parseColor("#16181B"))) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 50.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center) {

            Text(
                text = "Enter password.",
                color = Color.White,
                fontFamily = poppinsBold,
                fontSize = 27.sp)

            Spacer(modifier = Modifier.height(10.dp))

            // Password text field
            OutlinedTextField(
                modifier = Modifier.width(350.dp),
                shape = RoundedCornerShape(15.dp),
                placeholder = { Text("Enter your password") },
                value = password,
                onValueChange = { password = it },
                label = { if (passwordError) Text("Wrong Password!", color = Color.White) else Text("Password", color = Color.White) },
                colors =
                TextFieldDefaults.outlinedTextFieldColors(
                    unfocusedTextColor = Color.White,
                    focusedTextColor = Color.White,
                    focusedBorderColor = if (passwordError) Color.Red else Color(android.graphics.Color.parseColor("#1B85F3")),
                    unfocusedBorderColor = if (passwordError) Color.Red else Color(android.graphics.Color.parseColor("#1B85F3")),
                    cursorColor = Color(android.graphics.Color.parseColor("#1B85F3"))))

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                text = "Email: $email",
                color = Color.White,
                fontFamily = poppins,
                fontSize = 13.sp)
        }

    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom) {
        // Continue button
        Button(
            modifier = Modifier
                .width(200.dp)
                .height(55.dp),
            onClick = {loginUser(password) { exists ->
                if (exists) {
                    navigateTo()
                } else {
                    passwordError = true
                }
            }},
            colors =
            ButtonDefaults.buttonColors(
                containerColor = Color(android.graphics.Color.parseColor("#1B85F3")),
            )) {
            Text(text = "Continue")
            Spacer(modifier = Modifier.width(10.dp))
            Image(
                painter = painterResource(id = R.drawable.rightarrow),
                contentDescription = "Switch camera",
                modifier = Modifier.size(20.dp))
        }
    }
}


