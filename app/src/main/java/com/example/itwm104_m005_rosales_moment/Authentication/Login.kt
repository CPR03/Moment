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
import com.example.itwm104_m005_rosales_moment.Model.AuthModel
import com.example.itwm104_m005_rosales_moment.R
import com.example.itwm104_m005_rosales_moment.poppinsBold
import com.google.firebase.auth.FirebaseAuth
import android.util.Patterns
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.IconButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginEmail(navigateTo: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }
    var emailErrorMessage by remember { mutableStateOf("") }
    var passwordErrorMessage by remember { mutableStateOf("") }
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorDialogMessage by remember { mutableStateOf("") }
    val authViewModel = AuthModel

    var passwordVisible by remember { mutableStateOf(false) }

    fun isValidEmail(email: String): Boolean {
        return email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun signInWithEmailAndPassword(email: String, password: String, callback: (Boolean) -> Unit) {
        val auth = FirebaseAuth.getInstance()
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // Sign in success
                    val user = auth.currentUser
                    user?.let {
                        authViewModel.updateUserInfo(it.email ?: "", it.uid)
                    }
                    callback(true)
                } else {
                    // Sign in failed
                    callback(false)
                }
            }
    }

    Surface(color = Color(android.graphics.Color.parseColor("#16181B"))) {
        Column(
            modifier = Modifier.fillMaxSize().padding(start = 50.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "Login",
                color = Color.White,
                fontFamily = poppinsBold,
                fontSize = 47.sp
            )

            Spacer(modifier = Modifier.height(21.dp))

            Text(
                text = "Enter your email",
                color = Color.White,
                fontFamily = poppinsBold,
                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Email text field
            OutlinedTextField(
                modifier = Modifier.width(350.dp),
                shape = RoundedCornerShape(15.dp),
                placeholder = { Text("Enter your email") },
                value = email,
                onValueChange = {
                    email = it
                    emailError = false
                    passwordError = false
                },
                label = { if (emailError) Text(emailErrorMessage, color = Color.Red) else Text("Email", color = Color.White) },
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    unfocusedTextColor = Color.White,
                    focusedTextColor = Color.White,
                    focusedBorderColor = if (emailError) Color.Red else Color(android.graphics.Color.parseColor("#1B85F3")),
                    unfocusedBorderColor = if (emailError) Color.Red else Color(android.graphics.Color.parseColor("#606873")),
                    cursorColor = Color(android.graphics.Color.parseColor("#1B85F3"))
                ),
            )

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = "Enter your password",
                color = Color.White,
                fontFamily = poppinsBold,
                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                modifier = Modifier.width(350.dp),
                shape = RoundedCornerShape(15.dp),
                placeholder = { Text("Enter your password") },
                value = password,
                onValueChange = {
                    password = it
                    passwordError = false
                    emailError = false
                },
                label = { if (passwordError) Text(passwordErrorMessage, color = Color.Red) else Text("Password", color = Color.White) },
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    unfocusedTextColor = Color.White,
                    focusedTextColor = Color.White,
                    focusedBorderColor = if (passwordError) Color.Red else Color(android.graphics.Color.parseColor("#1B85F3")),
                    unfocusedBorderColor = if (passwordError) Color.Red else Color(android.graphics.Color.parseColor("#606873")),
                    cursorColor = Color(android.graphics.Color.parseColor("#1B85F3"))
                ),
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Image(
                            painter = painterResource(
                                id = if (passwordVisible) R.drawable.visibility else R.drawable.visibility_off
                            ),
                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(bottom = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom
        ) {
            // Continue button
            Button(
                modifier = Modifier.width(200.dp).height(55.dp),
                onClick = {
                    when {
                        email.isEmpty() && password.isEmpty() -> {
                            emailError = true
                            passwordError = true
                            emailErrorMessage = "Email is required"
                            passwordErrorMessage = "Password is required"
                        }
                        email.isEmpty() -> {
                            emailError = true
                            emailErrorMessage = "Email is required"
                        }
                        password.isEmpty() -> {
                            passwordError = true
                            passwordErrorMessage = "Password is required"
                        }
                        !isValidEmail(email) -> {
                            emailError = true
                            emailErrorMessage = "Invalid email format"
                        }
                        else -> {
                            signInWithEmailAndPassword(email, password) { success ->
                                if (success) {
                                    navigateTo()
                                } else {
                                    emailError = true
                                    passwordError = true
                                    emailErrorMessage = "Invalid email or password"
                                    passwordErrorMessage = "Invalid email or password"
                                }
                            }
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(android.graphics.Color.parseColor("#1B85F3")),
                )
            ) {
                Text(text = "Login")
            }
        }
    }

    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { showErrorDialog = false },
            title = { Text("Error") },
            text = { Text(errorDialogMessage) },
            confirmButton = {
                Button(onClick = { showErrorDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
}

