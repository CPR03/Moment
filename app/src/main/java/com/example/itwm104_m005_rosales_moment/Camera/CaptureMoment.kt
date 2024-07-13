package com.example.itwm104_m005_rosales_moment.Camera

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import androidx.camera.core.ImageCapture.OnImageCapturedCallback
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.LifecycleCameraController
import androidx.core.content.ContextCompat
import com.example.itwm104_m005_rosales_moment.Model.AuthModel

// Function to capture a moment using the camera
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

                // Rotate the image
                val matrix =
                    android.graphics.Matrix().apply {
                        postRotate(image.imageInfo.rotationDegrees.toFloat())
                    }

                // Create a bitmap from the image
                val rotatedBitmap =
                    Bitmap.createBitmap(image.toBitmap(), 0, 0, image.width, image.height, matrix, true)

                // Call the onPhotoTaken function with the rotated bitmap
                onPhotoTaken(rotatedBitmap)
            }

            override fun onError(exception: ImageCaptureException) {
                super.onError(exception)
                Log.e("CameraX", "Error capturing image: ${exception.message}", exception)
            }
        })
}

// Function to save the image to the device
fun saveImage(context: Context, bitmap: Bitmap, imageName: String): Uri? {
    val userEmailString = AuthModel.userEmail.value
    val contentValues =
        ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, imageName) // Set the image name
            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg") // Set the image type
            put(MediaStore.MediaColumns.RELATIVE_PATH, "DCIM/MOMENT/$userEmailString") // Set the save location
        }

    // Insert the image into the device's media store and return the URI
    return context.contentResolver
        .insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
        ?.also { uri ->
            context.contentResolver.openOutputStream(uri)?.let { outputStream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
                outputStream.close()
            }
        }
}