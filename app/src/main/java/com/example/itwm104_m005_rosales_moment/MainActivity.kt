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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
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
import com.example.itwm104_m005_rosales_moment.Camera.FeedPreview
import com.example.itwm104_m005_rosales_moment.Camera.PhotoSheetPreview
import kotlinx.coroutines.launch

val poppins = FontFamily(Font(R.font.poppinsregular))
val poppinsBold = FontFamily(Font(R.font.poppinsbold))

class MainActivity : ComponentActivity() {
  @OptIn(ExperimentalMaterial3Api::class)
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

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
fun MainScreen(context: Context) {
  val scaffoldState = rememberBottomSheetScaffoldState()
  val scope = rememberCoroutineScope()

  BottomSheetScaffold(
      sheetContainerColor = Color(android.graphics.Color.parseColor("#16181B")),
      scaffoldState = scaffoldState,
      sheetPeekHeight = 0.dp,
      sheetContent = {
        Surface(color = Color.Transparent) {
          Column(
              modifier = Modifier.fillMaxSize().padding(bottom = 40.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Top) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "History",
                    color = Color.White,
                    fontFamily = poppinsBold,
                    fontSize = 25.sp)
                Spacer(modifier = Modifier.height(20.dp))
                PhotoSheetPreview()
              }
        }
      }) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(android.graphics.Color.parseColor("#16181B"))) {
              Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.Center) {
                    FeedPreview()

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                      Text(
                          text = "history",
                          color = Color.White,
                          fontSize = 25.sp,
                          fontFamily = poppinsBold)
                      IconButton(
                          onClick = { scope.launch { scaffoldState.bottomSheetState.expand() } }) {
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
