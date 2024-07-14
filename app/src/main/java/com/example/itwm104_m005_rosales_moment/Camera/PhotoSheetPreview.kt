package com.example.itwm104_m005_rosales_moment.Camera

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import coil.compose.rememberImagePainter
import com.example.itwm104_m005_rosales_moment.Model.MainViewModel
import com.example.itwm104_m005_rosales_moment.Model.MainViewModelFactory
import com.example.itwm104_m005_rosales_moment.Room.AllMomentsEntity
import com.example.itwm104_m005_rosales_moment.poppins
import com.example.itwm104_m005_rosales_moment.poppinsBold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.TimeZone
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoSheetPreview() {
  val (selectedMoment, setSelectedMoment) = remember { mutableStateOf<AllMomentsEntity?>(null) }
  val context = LocalContext.current
  val viewModel: MainViewModel = viewModel(factory = MainViewModelFactory(context))
  // val allMoments by viewModel.allMoments.collectAsState(initial = emptyList())
  val firebaseMoments by viewModel.firebaseMoments.collectAsState(initial = emptyList())
  val moments by viewModel.momentsData.collectAsState()

  val scaffoldState =
      rememberBottomSheetScaffoldState(
          bottomSheetState = rememberStandardBottomSheetState(skipHiddenState = false))

  val painter = rememberImagePainter(data = selectedMoment?.uri?.let { Uri.parse(it) })
  val scope = rememberCoroutineScope()

  val showDialog = remember { mutableStateOf(false) }
  val showConfirmDeleteDialog = remember { mutableStateOf(false) }

  // Refresh selectedMoment when momentsData or networkStatus changes
  LaunchedEffect(moments) {
    selectedMoment?.id?.let { momentId ->
      val updatedMoment = moments.find { it.id == momentId }
      setSelectedMoment(updatedMoment)
    }
  }

  BottomSheetScaffold(
      sheetContainerColor = Color(android.graphics.Color.parseColor("#16181B")),
      scaffoldState = scaffoldState,
      sheetPeekHeight = 0.dp,
      sheetDragHandle = null,
      sheetContent = {
        Surface(color = Color.Transparent) {
          Column(
              modifier = Modifier.fillMaxSize().padding(bottom = 40.dp, top = 20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Top) {
                Spacer(modifier = Modifier.height(20.dp))

                // Image
                Image(
                    painter = painter,
                    contentDescription = "Moment Image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).size(340.dp))

                // Image Details
                if (selectedMoment != null) {
                  Spacer(modifier = Modifier.height(10.dp))

                  // Image Title
                  Text(
                      text = selectedMoment.title,
                      color = Color.White,
                      fontFamily = poppinsBold,
                      fontSize = 35.sp)

                  // Image Date
                  val timestamp = selectedMoment.timestamp.time
                  val date = Date(timestamp)
                  val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                  format.timeZone = TimeZone.getTimeZone("Asia/Manila")
                  val formattedDate = format.format(date)
                  Text(
                      text = "Date: $formattedDate",
                      color = Color.White,
                      fontFamily = poppins,
                      fontSize = 14.sp)
                  Spacer(modifier = Modifier.height(20.dp))

                  // Image URI
//                  Text(
//                      text = "URI: ${selectedMoment.uri}",
//                      color = Color.White,
//                      fontFamily = poppins,
//                      fontSize = 14.sp,
//                      textAlign = TextAlign.Center)
//                  Spacer(modifier = Modifier.height(20.dp))

                  // Image Description
                  Text(
                      text = "Description",
                      color = Color.White,
                      fontFamily = poppinsBold,
                      fontSize = 20.sp)
                  Spacer(modifier = Modifier.height(10.dp))
                  Text(
                      text = selectedMoment.description,
                      color = Color.White,
                      fontFamily = poppins,
                      fontSize = 17.sp)
                  Spacer(modifier = Modifier.height(10.dp))
                }

                Row(
                    modifier = Modifier.padding(top = 20.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom) {

                      // Delete button
                      OutlinedButton(
                          modifier = Modifier.width(120.dp),
                          onClick = { showConfirmDeleteDialog.value = true },
                          colors =
                              ButtonDefaults.outlinedButtonColors(
                                  contentColor =
                                      Color(android.graphics.Color.parseColor("#FF0000")),
                              ),
                          border = BorderStroke(2.dp, Color.Red)) {
                            Text(text = "Delete")
                          }
                      Spacer(modifier = Modifier.width(20.dp))

                      // Update button
                      Button(
                          modifier = Modifier.width(120.dp),
                          onClick = {
                            // Show dialog for updating the moment
                            showDialog.value = true
                          },
                          colors =
                              ButtonDefaults.buttonColors(
                                  containerColor =
                                      Color(android.graphics.Color.parseColor("#1B85F3")),
                              )) {
                            Text(text = "Update")
                          }
                    }

                if (showConfirmDeleteDialog.value) {
                  AlertDialog(
                      titleContentColor = Color.White,
                      textContentColor = Color.White,
                      containerColor = Color(android.graphics.Color.parseColor("#202326")),
                      onDismissRequest = { showConfirmDeleteDialog.value = false },
                      title = { Text("Confirmation") },
                      text = { Text("Are you sure you want to delete this moment?") },
                      confirmButton = {
                        Button(
                            onClick = {
                              if (selectedMoment != null) {
                                selectedMoment!!.id?.let {
                                  viewModel.onDeleteMoment(it, selectedMoment!!.uri, context)
                                }
                                setSelectedMoment(null)
                                scope.launch {
                                  if (scaffoldState.bottomSheetState.isVisible) {
                                    scaffoldState.bottomSheetState.hide()
                                  }
                                }
                              }
                              showConfirmDeleteDialog.value = false
                            },
                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor =
                                        Color(android.graphics.Color.parseColor("#505457")),
                                )) {
                              Text("Confirm")
                            }
                      },
                      dismissButton = {
                        Button(
                            onClick = { showConfirmDeleteDialog.value = false },
                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor =
                                        Color(android.graphics.Color.parseColor("#1B85F3")),
                                )) {
                              Text("Cancel")
                            }
                      })
                }

                if (showDialog.value) {
                  if (selectedMoment != null) {
                    UpdateDialog(
                        image = selectedMoment.uri,
                        currentTitle = selectedMoment.title,
                        currentDescription = selectedMoment.description,
                        onDismissRequest = { showDialog.value = false }) { title, description ->

                          // Update the moment
                          viewModel.onSaveMoment(
                              Uri.parse(selectedMoment.uri), title, description, selectedMoment.id)
                        }
                  }
                }
              }
        }
      }) { padding ->
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(android.graphics.Color.parseColor("#16181B"))) {
              if (moments.isEmpty()) {
                Box(modifier = Modifier.padding(16.dp), contentAlignment = Alignment.Center) {
                  Text(text = "No photos taken yet", color = Color.White, fontFamily = poppins)
                }
              } else {

                // Moments
                val sliderPosition = remember { mutableFloatStateOf(moments.size.toFloat()) }
                val displayedMoments = moments.take(sliderPosition.value.roundToInt())

                // Slider for selecting moments
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top) {
                      Surface(
                          shape = RoundedCornerShape(40.dp),
                          color = Color(android.graphics.Color.parseColor("#202326")),
                          modifier = Modifier.padding(16.dp).width(310.dp).height(50.dp)) {
                            Slider(
                                value = sliderPosition.value,
                                onValueChange = { newValue -> sliderPosition.value = newValue },
                                valueRange = 0f..moments.size.toFloat(),
                                steps = 1,
                                modifier = Modifier.padding(23.dp),
                                colors =
                                    SliderDefaults.colors(
                                        thumbColor = Color.White,
                                        activeTrackColor =
                                            Color(android.graphics.Color.parseColor("#1B85F3")),
                                        inactiveTrackColor = Color.White))
                          }

                      Text(
                          text = "Showing ${displayedMoments.size} of ${moments.size} moments",
                          color = Color.White,
                          fontFamily = poppins,
                          fontSize = 12.sp)

                      LazyVerticalStaggeredGrid(
                          columns = StaggeredGridCells.Fixed(2),
                          horizontalArrangement = Arrangement.spacedBy(16.dp),
                          verticalItemSpacing = 16.dp,
                          contentPadding = PaddingValues(16.dp),
                      ) {
                        items(displayedMoments) { moment ->
                          val painter = rememberAsyncImagePainter(model = moment.uri)
                          Image(
                              painter = painter,
                              contentDescription = "Moment Image",
                              contentScale = ContentScale.Crop,
                              modifier =
                                  Modifier.clip(RoundedCornerShape(10.dp)).size(200.dp).clickable {
                                    setSelectedMoment(moment)
                                    scope.launch { scaffoldState.bottomSheetState.expand() }
                                  })
                        }
                      }
                    }
              }
            }
      }
}

// Dialog for updating a moment
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateDialog(
    image: String,
    currentTitle: String,
    currentDescription: String,
    onDismissRequest: () -> Unit,
    onUpdate: (String, String) -> Unit
) {

  // Mutable state for the title and description
  var title by remember { mutableStateOf(currentTitle) }
  var description by remember { mutableStateOf(currentDescription) }
  val snackBarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  // Dialog for updating the moment
  Dialog(
      onDismissRequest = { onDismissRequest() },
      properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center) {
              SnackbarHost(hostState = snackBarHostState, modifier = Modifier.width(410.dp))
              Card(
                  modifier = Modifier.width(410.dp).height(600.dp),
                  shape = RoundedCornerShape(16.dp),
                  colors =
                      CardDefaults.cardColors(
                          containerColor = Color(android.graphics.Color.parseColor("#202326")))) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(top = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Top) {

                          // Show the image of moment to be updated
                          Image(
                              painter = rememberImagePainter(data = image),
                              contentDescription = null,
                              modifier = Modifier.size(280.dp).clip(RoundedCornerShape(16.dp)),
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
                                      unfocusedTextColor = Color.White,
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
                              placeholder = { Text("Enter description") },
                              value = description,
                              onValueChange = { description = it },
                              label = { Text("Description", color = Color.White) },
                              colors =
                                  TextFieldDefaults.outlinedTextFieldColors(
                                      unfocusedTextColor = Color.White,
                                      focusedTextColor = Color.White,
                                      focusedBorderColor =
                                          Color(android.graphics.Color.parseColor("#1B85F3")),
                                      unfocusedBorderColor =
                                          Color(android.graphics.Color.parseColor("#606873")),
                                      cursorColor =
                                          Color(android.graphics.Color.parseColor("#1B85F3"))))
                          Spacer(modifier = Modifier.height(20.dp))

                          // Update button
                          Button(
                              modifier = Modifier.width(150.dp),
                              onClick = {
                                onUpdate(title, description)
                                scope.launch { snackBarHostState.showSnackbar("Moment updated!") }
                              },
                              colors =
                                  ButtonDefaults.buttonColors(
                                      containerColor =
                                          Color(android.graphics.Color.parseColor("#1B85F3")),
                                  )) {
                                Text(text = "Update")
                              }
                        }
                  }
            }
      }
}
