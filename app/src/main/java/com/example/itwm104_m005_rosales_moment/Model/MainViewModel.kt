package com.example.itwm104_m005_rosales_moment.Model

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.itwm104_m005_rosales_moment.Room.AllMomentsEntity
import com.example.itwm104_m005_rosales_moment.Room.MainDatabaseInstance
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage
import java.util.Date
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(private val context: Context) : ViewModel() {
  private val _bitmaps = MutableStateFlow<List<Bitmap>>(emptyList())
  val bitmaps = _bitmaps.asStateFlow()

  val allMomentsDao = MainDatabaseInstance.allMomentsDB.getAllMomentsDao()
  val allMoments = allMomentsDao.getAllMoments()

  private val database = FirebaseDatabase.getInstance()
  private val ref = database.getReference("moments")

  val momentsData = MutableStateFlow<List<AllMomentsEntity>>(emptyList())

  // ConnectivityManager instance
  private val connectivityManager =
      context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

  fun onCaptureMoment(bitmap: Bitmap) {
    _bitmaps.value += bitmap
  }

  fun onSaveMoment(localUri: Uri, title: String, description: String, id: String? = null) {
    viewModelScope.launch {
      val sanitizedTitle = title.replace(Regex("[^a-zA-Z0-9\\-_]"), "_")
      val storageRef = FirebaseStorage.getInstance().reference.child("images/$sanitizedTitle")

      storageRef
          .putFile(localUri)
          .continueWithTask { task ->
            if (!task.isSuccessful) {
              task.exception?.let { throw it }
            }
            storageRef.downloadUrl
          }
          .addOnCompleteListener { task ->
            if (task.isSuccessful) {
              val downloadUri = task.result.toString()
              val momentId = id ?: FirebaseDatabase.getInstance().getReference("moments").push().key

              momentId?.let {
                val moment =
                    AllMomentsEntity(
                        uri = localUri.toString(), // Use localUri for ROOM database
                        title = sanitizedTitle,
                        description = description,
                        timestamp = Date(),
                        id = it)

                // Update Firebase Database with downloadUri
                val firebaseMoment =
                    moment.copy(uri = downloadUri) // Create a copy with downloadUri for Firebase
                FirebaseDatabase.getInstance()
                    .getReference("moments")
                    .child(it)
                    .setValue(firebaseMoment)
                    .addOnSuccessListener {
                      // Update ROOM Database with localUri
                      viewModelScope.launch { allMomentsDao.upsertAllMoments(moment) }
                    }
              }
            } else {
              // Handle failures, e.g., log the error
            }
          }
    }
  }

  // function is used to delete moment data from the database
  fun onDeleteMoment(id: String, localUri: String, context: Context) {
    viewModelScope.launch {

        // Retrieve the image URI from Firebase Realtime Database
      val databaseRef = FirebaseDatabase.getInstance().getReference("moments")
      databaseRef
          .child(id)
          .get()
          .addOnSuccessListener { dataSnapshot ->
            val firebaseUri = dataSnapshot.child("uri").value.toString()

            // Delete the moment from the ROOM database
            viewModelScope.launch { allMomentsDao.deleteAllMoments(id) }

            // Delete the image from the local storage
            val contentResolver = context.contentResolver
            contentResolver.delete(Uri.parse(localUri), null, null)

            // Delete the moment from Firebase Realtime Database
            databaseRef.child(id).removeValue()

            // Delete the image from Firebase Storage
            if (firebaseUri.isNotEmpty()) {
              val storageRef = FirebaseStorage.getInstance().getReferenceFromUrl(firebaseUri)
              storageRef
                  .delete()
                  .addOnSuccessListener {
                    // Image successfully deleted from Firebase Storage
                  }
                  .addOnFailureListener {
                    // Handle any errors during the deletion process
                  }
            }
          }
          .addOnFailureListener {
            // Handle any errors in retrieving the data
          }
    }
  }

  // function is used to retrieved updated moment data from the database
  suspend fun getMomentById(id: String): AllMomentsEntity {
    return allMomentsDao.getMomentById(id)
  }

  // MutableStateFlow to hold the moments data from Firebase
  private val _firebaseMoments = MutableStateFlow<List<AllMomentsEntity>>(emptyList())
  val firebaseMoments = _firebaseMoments.asStateFlow()

  private fun fetchMomentsFromFirebase() {
    ref.addValueEventListener(
        object : ValueEventListener {
          override fun onDataChange(snapshot: DataSnapshot) {
            val moments = snapshot.children.mapNotNull { it.getValue(AllMomentsEntity::class.java) }
            _firebaseMoments.value = moments
            momentsData.value = moments
          }

          override fun onCancelled(error: DatabaseError) {
            // Handle error here
            println("Failed to fetch moments: ${error.message}")
          }
        })
  }

  // function is used to check if the device is connected to the internet (not real-time)
  @SuppressLint("ServiceCast")
  fun isOnline(context: Context): Boolean {
    val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = connectivityManager.activeNetwork ?: return false
    val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false
    return when {
      activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
      activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
      else -> false
    }
  }

  // function is used to fetch moments from the database
  fun fetchMoments(isOnline: Boolean) {
    viewModelScope.launch {
      if (isOnline && isOnline(context)) {
        // Fetch from Firebase
        fetchMomentsFromFirebase()
      } else {
        // Fetch from Room and update momentsData
        allMomentsDao.getAllMoments().collect { moments -> momentsData.value = moments }
      }
    }
  }

  // Network callback to monitor network changes in real-time
  private val networkCallback =
      object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
          super.onAvailable(network)
          // Network available, fetch from Firebase
          fetchMoments(true)
        }

        override fun onLost(network: Network) {
          super.onLost(network)
          // Network lost, fetch from Room
          fetchMoments(false)
        }
      }

  init {
    // Check network status and fetch moments accordingly
    if (isOnline(context)) {
      fetchMomentsFromFirebase()
    } else {
      viewModelScope.launch {
        allMomentsDao.getAllMoments().collect { moments -> momentsData.value = moments }
      }
    }

    // Setup network callback for future network status changes
    val networkRequest =
        NetworkRequest.Builder().addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET).build()
    connectivityManager.registerNetworkCallback(networkRequest, networkCallback)
  }

  // Unregister the network callback when the ViewModel is cleared
  override fun onCleared() {
    super.onCleared()
    connectivityManager.unregisterNetworkCallback(networkCallback)
  }
}
