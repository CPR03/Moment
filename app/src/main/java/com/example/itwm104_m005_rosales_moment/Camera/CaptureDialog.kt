package com.example.itwm104_m005_rosales_moment.Camera

import android.graphics.Bitmap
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaptureDialog(bitmap: Bitmap, onDismissRequest: () -> Unit, onSave: (String, String) -> Unit) {

    // Mutable state for the title and description
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Dialog for saving the moment
    Dialog(
        onDismissRequest = { onDismissRequest() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center) {
            SnackbarHost(hostState = snackBarHostState, modifier = Modifier.width(410.dp))
            Card(
                modifier = Modifier.width(410.dp).height(600.dp),
                shape = RoundedCornerShape(16.dp),
                colors =
                CardDefaults.cardColors(
                    containerColor = Color(android.graphics.Color.parseColor("#202326"))
                )) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(top = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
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
                            Color(android.graphics.Color.parseColor("#1B85F3"))
                        ))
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
                            unfocusedTextColor = Color.White,
                            focusedTextColor = Color.White,
                            focusedBorderColor =
                            Color(android.graphics.Color.parseColor("#1B85F3")),
                            unfocusedBorderColor =
                            Color(android.graphics.Color.parseColor("#606873")),
                            cursorColor =
                            Color(android.graphics.Color.parseColor("#1B85F3"))
                        ))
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
