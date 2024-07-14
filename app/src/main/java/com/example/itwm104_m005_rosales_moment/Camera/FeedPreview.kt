package com.example.itwm104_m005_rosales_moment.Camera

import androidx.camera.core.CameraSelector
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.itwm104_m005_rosales_moment.Model.MainViewModel
import com.example.itwm104_m005_rosales_moment.R
import kotlinx.coroutines.launch


@Composable
fun FeedPreview() {
  val viewModel = viewModel<MainViewModel>()
  val bitmaps by viewModel.bitmaps.collectAsState() // List of bitmaps
  val context = LocalContext.current
  val controller = remember {
    LifecycleCameraController(context).apply { setEnabledUseCases(CameraController.IMAGE_CAPTURE) }
  }
  val coroutineScope = rememberCoroutineScope()
  val showDialog = remember { mutableStateOf(false) }
  val cameraOn = remember { mutableStateOf(true) }
  val lifecycleOwner = LocalLifecycleOwner.current
  val flashMode = remember { mutableStateOf(false) }

  if (cameraOn.value) {
    controller.bindToLifecycle(lifecycleOwner)
    flashMode.value = false
  } else {
    controller.unbind()
  }

  // Camera preview composable
  Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center) {

        // Camera preview or off
        if (cameraOn.value) {
          // Camera preview
          Surface(
              modifier = Modifier.width(400.dp).height(400.dp).clip(RoundedCornerShape(20.dp))) {
                CameraPreview(controller = controller, modifier = Modifier.fillMaxSize())
              }
        } else {
          // Camera off
          Surface(
              modifier = Modifier.width(400.dp).height(400.dp).clip(RoundedCornerShape(20.dp)),
              color = Color.Black) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize()) {
                      Image(
                          painter = painterResource(id = R.drawable.cameraoff),
                          contentDescription = "Camera off",
                          modifier = Modifier.size(45.dp))
                    }
              }
        }

        // Camera toggle on or off
        Switch(
            checked = cameraOn.value,
            onCheckedChange = { isChecked -> cameraOn.value = isChecked },
            modifier = Modifier.padding(16.dp),
            colors =
                SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(android.graphics.Color.parseColor("#1B85F3")),
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color(android.graphics.Color.parseColor("#202326")),
                ),
        )

        // Camera switch button
        Row(modifier = Modifier.padding(30.dp), verticalAlignment = Alignment.CenterVertically) {
          IconButton(
              enabled = cameraOn.value,
              onClick = {
                controller.cameraSelector =
                    if (controller.cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA) {
                      CameraSelector.DEFAULT_FRONT_CAMERA
                    } else {
                      CameraSelector.DEFAULT_BACK_CAMERA
                    }
              },
              modifier = Modifier.width(100.dp).height(100.dp)) {
                Image(
                    painter =
                        painterResource(
                            id =
                                if (cameraOn.value) R.drawable.cameraswitch
                                else R.drawable.cameraswitch_disabled),
                    contentDescription = "Switch camera",
                    modifier = Modifier.size(30.dp))
              }

          // Capture button
          IconButton(
              enabled = cameraOn.value,
              onClick = {
                coroutineScope.launch {
                  // Call the captureMoment function and pass the onCaptureMoment function to add
                  // the bitmap to the list
                  captureMoment(
                      context, controller = controller, onPhotoTaken = viewModel::onCaptureMoment)
                }
                showDialog.value = true
              },
              modifier = Modifier.width(95.dp).height(95.dp)) {
                Image(
                    painter =
                        painterResource(
                            id =
                                if (cameraOn.value) R.drawable.camera_shutter
                                else R.drawable.camerashutter_disabled),
                    contentDescription = "Switch camera",
                    modifier = Modifier.size(95.dp))
              }

          // Dialog for capturing a moment
          if (showDialog.value && bitmaps.isNotEmpty()) {
            // Show the recently captured image in the dialog
            CaptureDialog(
                bitmap = bitmaps.last(), onDismissRequest = { showDialog.value = false }) {
                    title,
                    description ->

                  // Save image to storage
                  val uri = saveImage(context, bitmaps.last(), title)

                  // Save moment to database
                  if (uri != null) {
                    viewModel.onSaveMoment(localUri = uri, title = title, description = description)
                  }
                }
          }

          // Flash (Not implemented yet)
          IconButton(
              enabled = cameraOn.value,
              onClick = {
                flashMode.value = !flashMode.value
                if (controller.cameraInfo?.hasFlashUnit() == true) {
                  controller.cameraControl?.enableTorch(flashMode.value)
                }
              },
              modifier = Modifier.width(100.dp).height(100.dp)) {
                val flashIcon =
                    if (cameraOn.value) {
                      if (flashMode.value) R.drawable.cameraflash else R.drawable.cameraflash_off
                    } else {
                      R.drawable.flash_disabled
                    }
                Image(
                    painter = painterResource(id = flashIcon),
                    contentDescription = "Toggle flash",
                    modifier = Modifier.size(35.dp))
              }
        } // End of Row
      }
}
