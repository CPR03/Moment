package com.example.itwm104_m005_rosales_moment.Model

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.itwm104_m005_rosales_moment.Room.AllMomentsEntity
import com.example.itwm104_m005_rosales_moment.Room.MainDatabaseInstance
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage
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

  fun onSaveMoment(localUri: Uri, title: String, description: String, id: Int? = null) {
    viewModelScope.launch {

      // Save the moment to the local database or update the existing one
      allMomentsDao.upsertAllMoments(
          AllMomentsEntity(
              uri = localUri.toString(), title = title, description = description, id = null))

      // Create a reference to the Firebase Storage location
      val storageRef =
          FirebaseStorage.getInstance().reference.child("images/${localUri.lastPathSegment}")

      // Upload the image to Firebase Storage
      storageRef
          .putFile(localUri)
          .continueWithTask { task ->
            if (!task.isSuccessful) {
              task.exception?.let { throw it }
            }
            // Retrieve the download URL
            storageRef.downloadUrl
          }
          .addOnCompleteListener { task ->
            if (task.isSuccessful) {
              // Get the download URL
              val downloadUri = task.result

              // Now you have the download URL, use it to save the moment in the Realtime Database
              val moment =
                  AllMomentsEntity(
                      uri = downloadUri.toString(),
                      title = title,
                      description = description,
                      id = id)

              // Get a reference to the "moments" location in the database
              val databaseRef = FirebaseDatabase.getInstance().getReference("moments")

              // Generate a unique ID for the new moment or use the existing one
              val momentId = id?.toString() ?: databaseRef.push().key

              // Save the moment to the Firebase Realtime Database
              momentId?.let { databaseRef.child(it).setValue(moment) }
            } else {
              // Handle failures
              // e.g., task.exception?.printStackTrace()
            }
          }
    }
  }

  // function is used to delete moment data from the database
  fun onDeleteMoment(id: Int, uri: String, context: Context) {
    viewModelScope.launch {
      allMomentsDao.deleteAllMoments(id)
      val contentResolver = context.contentResolver
      contentResolver.delete(Uri.parse(uri), null, null)
    }
  }

  // function is used to retrieved updated moment data from the database
  suspend fun getMomentById(id: Int): AllMomentsEntity {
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

  // function is used to check if the device is connected to the internet
  @SuppressLint("ServiceCast")
  fun isOnline(context: Context): Boolean {
    val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
      val network = connectivityManager.activeNetwork ?: return false
      val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false
      return when {
        activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
        activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
        activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
        else -> false
      }
    } else {
      @Suppress("DEPRECATION")
      val networkInfo = connectivityManager.activeNetworkInfo ?: return false
      @Suppress("DEPRECATION") return networkInfo.isConnected
    }
  }

  // function is used to fetch moments from the database
  fun fetchMoments(isOnline: Boolean) {
    viewModelScope.launch {
      if (isOnline) {
        // Fetch from Firebase
        fetchMomentsFromFirebase()
      } else {
        // Fetch from Room and update momentsData
        allMomentsDao.getAllMoments().collect { moments -> momentsData.value = moments }
      }
    }
  }

  // Network callback to monitor network changes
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

  // Initialize the ViewModel
  init {
    fetchMomentsFromFirebase()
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
