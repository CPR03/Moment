package com.example.itwm104_m005_rosales_moment

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture.OnImageCapturedCallback
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberImagePainter
import kotlinx.coroutines.launch

val barlow = FontFamily(Font(R.font.barlowregular))
val barlowBold = FontFamily(Font(R.font.barlowbold))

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
    setContent {
      val navController = rememberNavController()

      NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(route = Routes.SPLASH) {
          Splash(navigateToMainScreen = { navController.navigate(Routes.MAIN) })
        }
        composable(route = Routes.MAIN) { MainScreen(applicationContext) }
      }

      // MainScreen(applicationContext)

    }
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

object Routes {
  const val SPLASH = "splash"
  const val MAIN = "main"
}

@Composable
fun Splash(navigateToMainScreen: () -> Unit) {
  val viewModel = viewModel<MainViewModel>()
  val allMoments by viewModel.allMoments.collectAsState(initial = emptyList())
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

          allMoments.forEach { moment ->
            // Display each moment here
            // Display the title of each moment
              Row {
                  Text(
                      text = moment.title,
                      color = Color.White,
                      fontFamily = poppins,
                      fontSize = 22.sp
                  )
                  // Display the image of each moment
                  val painter = rememberImagePainter(data = moment.uri)
                  Image(
                      painter = painter,
                      contentDescription = "Moment Image",
                      contentScale = ContentScale.Crop,
                      modifier = Modifier
                          .clip(RoundedCornerShape(10.dp))
                          .size(200.dp)
                  )
              }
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

// Preview composable for the CameraX preview
@Composable
fun FeedPreview() {
  val viewModel = viewModel<MainViewModel>()
  val bitmaps by viewModel.bitmaps.collectAsState()
  val context = LocalContext.current
  val controller = remember {
    LifecycleCameraController(context).apply { setEnabledUseCases(CameraController.IMAGE_CAPTURE) }
  }
  val coroutineScope = rememberCoroutineScope()
  val showDialog = remember { mutableStateOf(false) }

  // Camera preview composable
  Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center) {

        // Camera preview
        Surface(modifier = Modifier
            .width(400.dp)
            .height(400.dp)
            .clip(RoundedCornerShape(20.dp))) {
          CameraPreview(controller = controller, modifier = Modifier.fillMaxSize())
        }

        // Camera switch button
        Row(modifier = Modifier.padding(30.dp), verticalAlignment = Alignment.CenterVertically) {
          IconButton(
              onClick = {
                controller.cameraSelector =
                    if (controller.cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA) {
                      CameraSelector.DEFAULT_FRONT_CAMERA
                    } else {
                      CameraSelector.DEFAULT_BACK_CAMERA
                    }
              },
              modifier = Modifier
                  .width(100.dp)
                  .height(100.dp)) {
                Image(
                    painter = painterResource(id = R.drawable.cameraswitch),
                    contentDescription = "Switch camera",
                    modifier = Modifier.size(30.dp))
              }
          // Capture button
          IconButton(
              onClick = {
                coroutineScope.launch {
                  captureMoment(
                      context, controller = controller, onPhotoTaken = viewModel::onCaptureMoment)
                }
                showDialog.value = true
              },
              modifier = Modifier
                  .width(95.dp)
                  .height(95.dp)) {
                Image(
                    painter = painterResource(id = R.drawable.camera_shutter),
                    contentDescription = "Switch camera",
                    modifier = Modifier.size(95.dp))
              }

          if (showDialog.value && bitmaps.isNotEmpty()) {
            MinimalDialog(
                bitmap = bitmaps.last(), onDismissRequest = { showDialog.value = false }) {
                    title,
                    description ->
                  val uri = saveImage(context, bitmaps.last(), title)
                  if (uri != null) {
                    viewModel.onSaveMoment(
                        uri = uri.toString(), title = title, description = description)
                  }
                }
          }

          // Flash
          IconButton(onClick = {}, modifier = Modifier
              .width(100.dp)
              .height(100.dp)) {
            Image(
                painter = painterResource(id = R.drawable.cameraflash),
                contentDescription = "Switch camera",
                modifier = Modifier.size(35.dp))
          }
        } // End of Row
      }
}

fun captureMoment(
    context: Context,
    controller: LifecycleCameraController,
    onPhotoTaken: (Bitmap) -> Unit
) {
  controller.takePicture(
      ContextCompat.getMainExecutor(context),
      object : OnImageCapturedCallback() {
        override fun onCaptureSuccess(image: ImageProxy) {
          super.onCaptureSuccess(image)

          val matrix =
              android.graphics.Matrix().apply {
                postRotate(image.imageInfo.rotationDegrees.toFloat())
              }

          val rotatedBitmap =
              Bitmap.createBitmap(image.toBitmap(), 0, 0, image.width, image.height, matrix, true)

          onPhotoTaken(rotatedBitmap)
        }

        override fun onError(exception: ImageCaptureException) {
          super.onError(exception)
          Log.e("CameraX", "Error capturing image: ${exception.message}", exception)
        }
      })
}

fun saveImage(context: Context, bitmap: Bitmap, imageName: String): Uri? {
  val contentValues =
      ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, imageName) // Set the image name
        put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
        put(MediaStore.MediaColumns.RELATIVE_PATH, "DCIM/Test") // Set the save location
      }

  return context.contentResolver
      .insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
      ?.also { uri ->
        context.contentResolver.openOutputStream(uri)?.let { outputStream ->
          bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
          outputStream.close()
        }
      }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MinimalDialog(bitmap: Bitmap, onDismissRequest: () -> Unit, onSave: (String, String) -> Unit) {

  // Mutable state for the title and description
  var title by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }
  val snackBarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  // Dialog for saving the moment
  Dialog(
      onDismissRequest = { onDismissRequest() },
      properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center) {
              SnackbarHost(hostState = snackBarHostState, modifier = Modifier.width(410.dp))
              Card(
                  modifier = Modifier
                      .width(410.dp)
                      .height(600.dp),
                  shape = RoundedCornerShape(16.dp),
                  colors =
                      CardDefaults.cardColors(
                          containerColor = Color(android.graphics.Color.parseColor("#202326")))) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Top) {
                          Image(
                              bitmap = bitmap.asImageBitmap(),
                              contentDescription = null,
                              modifier = Modifier
                                  .size(280.dp)
                                  .clip(RoundedCornerShape(16.dp)),
                              contentScale = ContentScale.Crop)
                          Spacer(modifier = Modifier.height(15.dp))
                          // Input for title
                          OutlinedTextField(
                              shape = RoundedCornerShape(15.dp),
                              placeholder = { Text("Enter title") },
                              value = title,
                              onValueChange = { title = it },
                              label = { Text("Title", color = Color.White) },
                              colors =
                                  TextFieldDefaults.outlinedTextFieldColors(
                                      focusedTextColor = Color.White,
                                      focusedBorderColor =
                                          Color(android.graphics.Color.parseColor("#1B85F3")),
                                      unfocusedBorderColor =
                                          Color(android.graphics.Color.parseColor("#606873")),
                                      cursorColor =
                                          Color(android.graphics.Color.parseColor("#1B85F3"))))
                          Spacer(modifier = Modifier.height(5.dp))

                          // Input for description
                          OutlinedTextField(
                              shape = RoundedCornerShape(15.dp),
                              placeholder = { Text("Enter title") },
                              value = description,
                              onValueChange = { description = it },
                              label = { Text("Description", color = Color.White) },
                              colors =
                                  TextFieldDefaults.outlinedTextFieldColors(
                                      focusedTextColor = Color.White,
                                      focusedBorderColor =
                                          Color(android.graphics.Color.parseColor("#1B85F3")),
                                      unfocusedBorderColor =
                                          Color(android.graphics.Color.parseColor("#606873")),
                                      cursorColor =
                                          Color(android.graphics.Color.parseColor("#1B85F3"))))
                          Spacer(modifier = Modifier.height(20.dp))

                          // Save button
                          Button(
                              modifier = Modifier.width(150.dp),
                              onClick = {
                                onSave(title, description)
                                scope.launch { snackBarHostState.showSnackbar("Moment saved!") }
                              },
                              colors =
                                  ButtonDefaults.buttonColors(
                                      containerColor =
                                          Color(android.graphics.Color.parseColor("#1B85F3")),
                                  )) {
                                Text(text = "Save")
                              }
                        }
                  }
            }
      }
}

@Composable
fun ShowMoment(bitmap: Bitmap, onDismissRequest: () -> Unit) {
  Dialog(
      onDismissRequest = { onDismissRequest() },
      properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            modifier = Modifier
                .width(410.dp)
                .height(600.dp),
            shape = RoundedCornerShape(16.dp),
            colors =
                CardDefaults.cardColors(
                    containerColor = Color(android.graphics.Color.parseColor("#202326")))) {
              Column(
                  modifier = Modifier
                      .fillMaxSize()
                      .padding(top = 40.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.Top) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier
                            .size(280.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop)
                    Spacer(modifier = Modifier.height(15.dp))
                    Text(
                        text = "Title",
                        color = Color.White,
                        fontFamily = poppinsBold,
                        fontSize = 30.sp)
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = "Description",
                        color = Color.White,
                        fontFamily = poppins,
                        fontSize = 15.sp)
                  }
            }
      }
}

// Main screen composable
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(context: Context) {
  val viewModel = viewModel<MainViewModel>()
  val bitmaps by viewModel.bitmaps.collectAsState()
  val scaffoldState = rememberBottomSheetScaffoldState()
  val scope = rememberCoroutineScope()

  BottomSheetScaffold(
      sheetContainerColor = Color(android.graphics.Color.parseColor("#16181B")),
      scaffoldState = scaffoldState,
      sheetPeekHeight = 0.dp,
      sheetContent = {
        Surface(color = Color.Transparent) {
          Column(
              modifier = Modifier
                  .fillMaxSize()
                  .padding(bottom = 40.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Top) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "History",
                    color = Color.White,
                    fontFamily = poppinsBold,
                    fontSize = 25.sp)
                Spacer(modifier = Modifier.height(20.dp))
                PhotoSheetPreview(bitmaps = bitmaps)
              }
        }
      }) { padding ->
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
