package com.example.itwm104_m005_rosales_moment.Authentication

import android.content.Context
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.itwm104_m005_rosales_moment.Model.AuthModel
import com.example.itwm104_m005_rosales_moment.R
import com.example.itwm104_m005_rosales_moment.Routes
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

@Composable
fun GoogleSignInButton(context: Context, navController: NavController) {
  val auth = Firebase.auth
  val credentialManager = CredentialManager.create(context)
  val scope = rememberCoroutineScope()
  val webClientID = "175939134360-5g2s4b2dgak34khfmn9jpd0311vlac49.apps.googleusercontent.com"
  val authViewModel = AuthModel

  OutlinedButton(
      modifier = Modifier.width(200.dp).height(55.dp),
      onClick = {
        Log.d("GoogleSignIn", "Button clicked")
        val googleIdOption =
            GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(context.getString(R.string.web_client_id))
                .build()

        val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()

        scope.launch {
          try {
            Log.d("GoogleSignIn", "Attempting to get credential")
            val result = credentialManager.getCredential(context, request)
            val credential = result.credential
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val googleIdToken = googleIdTokenCredential.idToken
            val firebaseCredential = GoogleAuthProvider.getCredential(googleIdToken, null)

            auth.signInWithCredential(firebaseCredential).addOnCompleteListener { task ->
              if (task.isSuccessful) {
                Log.d("GoogleSignIn", "Sign in successful")
                val user = auth.currentUser
                user?.let { firebaseUser ->
                  val photoUrl = firebaseUser.photoUrl?.toString()
                  val displayName = firebaseUser.displayName
                  authViewModel.updateUserInfo(
                      firebaseUser.email ?: "", firebaseUser.uid, photoUrl, displayName)

                  // Navigate to the welcome screen
                  navController.navigate(Routes.WELCOME)
                }
              } else {
                Log.d("GoogleSignIn", "Sign in failed")
              }
            }
          } catch (e: GetCredentialCancellationException) {
            Log.d("GoogleSignIn", "Credential retrieval cancelled by user", e)
            // Handle cancellation gracefully, e.g., by showing a message or logging the event.
          } catch (e: Exception) {
            Log.e("GoogleSignIn", "Exception in sign in: ${e.message}", e)
            // Handle any other exceptions gracefully.
          }
        }
      },
      colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)) {
        Image(
            painterResource(id = R.drawable.google_icon),
            contentDescription = "Google",
            Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = "Sign in with Google")
      }
}
