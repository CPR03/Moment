package com.example.itwm104_m005_rosales_moment

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.itwm104_m005_rosales_moment.Camera.FeedPreview
import com.example.itwm104_m005_rosales_moment.Camera.PhotoSheetPreview
import com.example.itwm104_m005_rosales_moment.Model.AuthModel
import com.example.itwm104_m005_rosales_moment.Model.MainViewModel
import com.example.itwm104_m005_rosales_moment.Model.MainViewModelFactory
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

val poppins = FontFamily(Font(R.font.poppinsregular))
val poppinsBold = FontFamily(Font(R.font.poppinsbold))

class MainActivity : ComponentActivity() {
  @OptIn(ExperimentalMaterial3Api::class) private lateinit var auth: FirebaseAuth

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    auth = FirebaseAuth.getInstance()

    AuthModel.initializeUserInfo()

    if (!hasRequiredPermissions()) {
      ActivityCompat.requestPermissions(this, arrayOf(CAMERAX_PERMISSION), 0)
    }
    setContent { Navigation() }
  }

  // Check if the app has the required permissions
  private fun hasRequiredPermissions(): Boolean {
    return CAMERAX_PERMISSION.all {
      ContextCompat.checkSelfPermission(this, it.toString()) == PackageManager.PERMISSION_GRANTED
    }
  }

  companion object {
    private const val CAMERAX_PERMISSION = Manifest.permission.CAMERA
  }
}

// Main screen composable
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(context: Context, navController: NavController) {
  val scaffoldState = rememberBottomSheetScaffoldState()
  val scope = rememberCoroutineScope()
  val authViewModel: AuthModel = AuthModel
  val userPhotoUrl by authViewModel.userPhotoUrl.collectAsState()
  val painter = rememberAsyncImagePainter(model = userPhotoUrl)

  BottomSheetScaffold(
      sheetContainerColor = Color(android.graphics.Color.parseColor("#16181B")),
      scaffoldState = scaffoldState,
      sheetPeekHeight = 0.dp,
      sheetDragHandle = null,
      sheetContent = {
        Surface(color = Color.Transparent) {
          Column(
              modifier = Modifier.fillMaxSize().padding(bottom = 40.dp, top = 70.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Top) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "History",
                    color = Color.White,
                    fontFamily = poppinsBold,
                    fontSize = 35.sp)
                Spacer(modifier = Modifier.height(20.dp))
                PhotoSheetPreview()
              }
        }
      }) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(android.graphics.Color.parseColor("#16181B"))) {
              // Profile button
              Column(
                  modifier = Modifier.fillMaxHeight().padding(top = 60.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.Top) {

                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 30.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.moment_transparent),
                            contentDescription = "Logo",
                            Modifier.size(50.dp))
                          IconButton(
                              onClick = { navController.navigate(Routes.PROFILE) },
                              modifier = Modifier.width(100.dp)) {
                                Image(
                                    painter =
                                        if (userPhotoUrl.isNullOrEmpty())
                                            painterResource(id = R.drawable.account_circle)
                                        else painterResource(id = R.drawable.account_circle),
                                    contentDescription = "History",
                                    modifier = Modifier.size(37.dp))
                              }
                        }

                    // Content
                    Spacer(modifier = Modifier.height(45.dp))
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center) {
                          FeedPreview()

                          Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            BadgeHistory(context)

                            IconButton(
                                onClick = {
                                  scope.launch { scaffoldState.bottomSheetState.expand() }
                                }) {
                                  Image(
                                      painter = painterResource(id = R.drawable.arrowdown),
                                      contentDescription = "History",
                                      modifier = Modifier.size(30.dp))
                                }
                          }
                        }
                  }
            }
      }
}

@Composable
fun BadgeHistory(context: Context) {
  val viewModel: MainViewModel = viewModel(factory = MainViewModelFactory(context))
  val moments by viewModel.momentsData.collectAsState()
  BadgedBox(
      badge = {
        Badge(
            containerColor = Color(android.graphics.Color.parseColor("#1B85F3")),
        ) {
          Text(text = moments.size.toString(), color = Color.White, fontSize = 15.sp)
        }
      }) {
        Text(text = "history", color = Color.White, fontSize = 25.sp, fontFamily = poppinsBold)
      }
}
