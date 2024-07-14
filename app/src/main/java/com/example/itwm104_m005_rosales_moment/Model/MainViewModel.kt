package com.example.itwm104_m005_rosales_moment.Model

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.itwm104_m005_rosales_moment.Camera.saveImage
import com.example.itwm104_m005_rosales_moment.Model.AuthModel.userEmail
import com.example.itwm104_m005_rosales_moment.Model.AuthModel.userId
import com.example.itwm104_m005_rosales_moment.Room.AllMomentsEntity
import com.example.itwm104_m005_rosales_moment.Room.MainDatabaseInstance
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage
import java.util.Date
import java.util.UUID
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class MainViewModel(private val context: Context) : ViewModel() {
  private val _bitmaps = MutableStateFlow<List<Bitmap>>(emptyList())
  val bitmaps = _bitmaps.asStateFlow()

  val allMomentsDao = MainDatabaseInstance.allMomentsDB.getAllMomentsDao()

  val userIdString = userId.value
  val userEmailString = AuthModel.userEmail.value

  val allMoments = userIdString?.let { allMomentsDao.getAllMoments(it) }

  private val database = FirebaseDatabase.getInstance()
  private val ref = database.getReference("moments")

  val momentsData = MutableStateFlow<List<AllMomentsEntity>>(emptyList())

  // ConnectivityManager instance
  private val connectivityManager =
      context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

  // Add the captured moment to the list of bitmaps
  fun onCaptureMoment(bitmap: Bitmap) {
    _bitmaps.value += bitmap
  }

  // function is used to save or update the moment data to the database
  fun onSaveMoment(localUri: Uri, title: String, description: String, id: String? = null) {
    viewModelScope.launch {
      val momentId = id ?: UUID.randomUUID().toString()
      val existingMoment = id?.let { allMomentsDao.getMomentById(it) }

      val sanitizedTitle = title.replace(Regex("[^a-zA-Z0-9\\-_]"), "_")
      val storageRef =
          FirebaseStorage.getInstance().reference.child("images/$userEmailString/$sanitizedTitle")

      val uriToUseForFirebase =
          existingMoment?.uri?.takeIf { it.isNotEmpty() } ?: localUri.toString()

      if (userIdString != null) { // Ensure the userId is not null
        val moment =
            AllMomentsEntity(
                userId = userIdString,
                uri = uriToUseForFirebase,
                title = sanitizedTitle,
                description = description,
                timestamp = Date(),
                needsSync = !isOnline(context),
                id = momentId)

        allMomentsDao.upsertAllMoments(moment)

        if (isOnline(context)) {
          storageRef
              .putFile(Uri.parse(uriToUseForFirebase))
              .continueWithTask { task ->
                if (!task.isSuccessful) task.exception?.let { throw it }
                storageRef.downloadUrl
              }
              .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                  val downloadUri = task.result.toString()
                  val firebaseMoment = moment.copy(uri = downloadUri, needsSync = false)
                  FirebaseDatabase.getInstance()
                      .getReference(
                          "users/$userIdString/moments") // Correctly use the currentUserId
                      .child(momentId)
                      .setValue(firebaseMoment)
                } else {
                  Log.e("onSaveMoment", "Failed to get download URL")
                }
              }
        }
      } else {
        Log.e("onSaveMoment", "User ID is null")
      }
    }
  }

  private var isSyncInProgress = false
  private suspend fun syncDataFromFirebaseIfNeeded() {
    if (isSyncInProgress) return
    isSyncInProgress = true
    viewModelScope.launch(Dispatchers.IO) {
      try {
        val userMomentsRef =
            FirebaseDatabase.getInstance().getReference("users/$userIdString/moments")
        val snapshot = userMomentsRef.get().await()
        val firebaseMoments =
            snapshot.children.mapNotNull { it.getValue(AllMomentsEntity::class.java) }

        val localMomentsList =
            userIdString?.let { userId -> allMomentsDao.getAllMoments(userId).first() }
                ?: emptyList()

        val missingMoments =
            firebaseMoments.filter { firebaseMoment ->
              localMomentsList.none { localMoment -> localMoment.id == firebaseMoment.id }
            }

        // Use a Set to automatically handle uniqueness
        val processedUris = mutableSetOf<String>()

        missingMoments.forEach { moment ->
          if (moment.uri !in processedUris) {
            val imageUri = Uri.parse(moment.uri)
            val bitmap = downloadImage(imageUri)

            val newUri = bitmap?.let { saveImage(context, it, moment.title) }

            val updatedMoment = moment.copy(uri = newUri.toString())
            allMomentsDao.upsertAllMoments(updatedMoment)

            // Safely add the URI to the set of processed URIs
            synchronized(processedUris) { processedUris.add(moment.uri) }
          }
        }
      } finally {
        isSyncInProgress = false
      }
    }
  }

  private suspend fun downloadImage(imageUri: Uri): Bitmap? {
    return try {
      val storageReference = FirebaseStorage.getInstance().getReferenceFromUrl(imageUri.toString())
      val maxDownloadSize = 25L * 1024 * 1024 // 25 MB maximum download size
      val bytes = storageReference.getBytes(maxDownloadSize).await()
      BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (e: Exception) {
      e.printStackTrace()
      null
    }
  }

  // function is used to synchronize the moment data from ROOM with Firebase
  fun synchronizeWithFirebase(): Deferred<Boolean> =
      viewModelScope.async {
        var syncSuccessful = true

        val momentsToSync = userIdString?.let { allMomentsDao.getMomentNeedsSync(true, it) }

        // Synchronize each moment with Firebase that needs synchronization
        // Or upload the image to Firebase Storage if it doesn't exist
        momentsToSync?.forEach { moment ->
          val storageRef =
              FirebaseStorage.getInstance()
                  .reference
                  .child("images/$userEmailString/${moment.title}")
          val uriToUseForFirebase = Uri.parse(moment.uri)

          storageRef
              .putFile(uriToUseForFirebase)
              .continueWithTask { task ->
                if (!task.isSuccessful) {
                  task.exception?.let { throw it }
                }
                storageRef.downloadUrl
              }
              .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                  val downloadUri = task.result.toString()
                  val firebaseMoment = moment.copy(uri = downloadUri, needsSync = false)
                  val firebaseData =
                      mapOf(
                          "uri" to downloadUri,
                          "title" to moment.title,
                          "description" to moment.description,
                          "timestamp" to moment.timestamp,
                          "needsSync" to false)

                  FirebaseDatabase.getInstance()
                      .getReference("users/$userIdString/moments")
                      .child(moment.id)
                      .addListenerForSingleValueEvent(
                          object : ValueEventListener {
                            override fun onDataChange(dataSnapshot: DataSnapshot) {
                              if (dataSnapshot.exists()) {
                                // Moment exists, update it
                                dataSnapshot.ref.updateChildren(firebaseData)
                                fetchMoments(isOnline(context))
                              } else {
                                // Moment doesn't exist, create it
                                dataSnapshot.ref.setValue(firebaseMoment)
                                fetchMoments(isOnline(context))
                              }
                            }

                            override fun onCancelled(databaseError: DatabaseError) {
                              Log.e(
                                  "synchronizeWithFirebase",
                                  "Error updating Firebase: ${databaseError.message}")
                              syncSuccessful = false
                            }
                          })
                } else {
                  Log.e("synchronizeWithFirebase", "Failed to get download URL")
                  syncSuccessful = false
                }
              }
              .await() // Ensure the Firebase operation completes before proceeding

          if (syncSuccessful) {
            // Update the ROOM database to mark the moment as synchronized
            val updatedMoment = moment.copy(needsSync = false)
            allMomentsDao.upsertAllMoments(updatedMoment)
            fetchMomentsFromFirebase()
            fetchMoments(isOnline(context))
          }
        }
        syncDataFromFirebaseIfNeeded()
        syncSuccessful
      }

  // function is used to delete moment data from the database
  fun onDeleteMoment(id: String, localUri: String, context: Context) {
    viewModelScope.launch {
      val existingMoment = id?.let { getROOMMomentById(it) }

      val uriToUseForFirebase =
          if (existingMoment?.uri?.isNotEmpty() == true) Uri.parse(existingMoment.uri) else localUri

      // Retrieve the image URI from Firebase Realtime Database
      val databaseRef = FirebaseDatabase.getInstance().getReference("users/$userIdString/moments")
      databaseRef
          .child(id)
          .get()
          .addOnSuccessListener { dataSnapshot ->
            val firebaseUri = dataSnapshot.child("uri").value.toString()

            // Delete the moment from the ROOM database
            viewModelScope.launch { allMomentsDao.deleteAllMoments(id) }

            // Delete the image from the local storage
            val contentResolver = context.contentResolver
            contentResolver.delete(Uri.parse(uriToUseForFirebase.toString()), null, null)

            // Delete the moment from Firebase Realtime Database
            databaseRef.child(id).removeValue()

            // Delete the image from Firebase Storage
            if (firebaseUri.isNotEmpty()) {
              val storageRef = FirebaseStorage.getInstance().getReferenceFromUrl(firebaseUri)
              storageRef
                  .delete()
                  .addOnSuccessListener {
                    Log.e("onDeleteMoment", "Image deleted successfully")
                    // Update the UI after deletion (fixes the displayed deleted moment)
                    momentsData.value = momentsData.value.filterNot { it.id == id }
                  }
                  .addOnFailureListener {
                    // Handle any errors during the deletion process
                    Log.e("onDeleteMoment", "Failed to delete image from Firebase Storage")
                  }
            }
          }
          .addOnFailureListener {
            Log.e("onDeleteMoment", "Failed to delete moment: ${it.message}")
          }
      fetchMomentsFromFirebase()
      fetchMoments(isOnline(context))
    }
  }

  fun synchronizeDeletionsWithFirebase(): Deferred<Boolean> =
      viewModelScope.async {
        var deletionSuccessful = true
        val momentsMarkedForDeletion = allMomentsDao.getMomentMarkedForDeletion(true)

        momentsMarkedForDeletion.forEach { moment ->
          try {
            val storageRef = FirebaseStorage.getInstance().getReferenceFromUrl(moment.uri)
            storageRef.delete().await()

            val databaseRef =
                FirebaseDatabase.getInstance()
                    .getReference("users/$userIdString/moments")
                    .child(moment.id)
            databaseRef.removeValue().await()

            allMomentsDao.deleteAllMoments(moment.id)
          } catch (e: Exception) {
            Log.e("synchronizeDeletionsWithFirebase", "Error deleting moment: ${moment.id}", e)
            deletionSuccessful = false
          }
        }
        syncDataFromFirebaseIfNeeded()
        deletionSuccessful
      }

  // function is used to retrieved updated moment data from the ROOM database
  suspend fun getROOMMomentById(id: String): AllMomentsEntity {
    return allMomentsDao.getMomentById(id)
  }

  // function is used to retrieve moment data from Firebase or ROOM
  suspend fun getMomentById(id: String): AllMomentsEntity? =
      withContext(Dispatchers.IO) {
        if (isOnline(context)) {
          // Online: Fetch from Firebase asynchronously
          try {
            val snapshot =
                suspendCoroutine<DataSnapshot?> { continuation ->
                  FirebaseDatabase.getInstance()
                      .getReference("moments")
                      .child(id)
                      .addListenerForSingleValueEvent(
                          object : ValueEventListener {
                            override fun onDataChange(snapshot: DataSnapshot) {
                              continuation.resume(snapshot)
                            }

                            override fun onCancelled(error: DatabaseError) {
                              Log.e(
                                  "getMomentById",
                                  "Failed to fetch moment from Firebase: ${error.message}")
                              continuation.resume(null)
                            }
                          })
                }
            snapshot?.getValue(AllMomentsEntity::class.java)
          } catch (e: Exception) {
            Log.e("getMomentById", "Error fetching moment from Firebase", e)
            null
          }
        } else {
          // Offline: Fetch from Room
          allMomentsDao.getMomentById(id)
        }
      }

  // MutableStateFlow to hold the moments data from Firebase
  private val _firebaseMoments = MutableStateFlow<List<AllMomentsEntity>>(emptyList())
  val firebaseMoments = _firebaseMoments.asStateFlow()

  // function is used to fetch moment data from Firebase
  private fun fetchMomentsFromFirebase() {
    val userMomentsRef = FirebaseDatabase.getInstance().getReference("users/$userIdString/moments")

    userMomentsRef.addValueEventListener(
        object : ValueEventListener {
          override fun onDataChange(snapshot: DataSnapshot) {
            val moments = snapshot.children.mapNotNull { it.getValue(AllMomentsEntity::class.java) }
            _firebaseMoments.value = moments
            momentsData.value = moments
            viewModelScope.launch { syncDataFromFirebaseIfNeeded() }
          }

          override fun onCancelled(error: DatabaseError) {
            Log.e("fetchMomentsFromFirebase", "Failed to fetch moments: ${error.message}")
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

  // function is used to fetch moment data from ROOM
  private fun fetchMomentsFromRoom() {
    viewModelScope.launch {
      if (userIdString != null) {
        allMomentsDao.getAllMoments(userIdString).collect { moments -> momentsData.value = moments }
      }
    }
  }

  // function is used to fetch moments from the database
  fun fetchMoments(isOnline: Boolean) {
    viewModelScope.launch {
      if (isOnline) {
        // Wait for both synchronization functions to complete
        val syncSuccessful = synchronizeWithFirebase().await()
        val deletionSyncSuccessful = synchronizeDeletionsWithFirebase().await()
        if (syncSuccessful && deletionSyncSuccessful) {
          fetchMomentsFromFirebase()
        } else {
          // Handle synchronization failure if needed
          Log.e("fetchMoments", "Synchronization with Firebase failed.")
        }
      } else {
        fetchMomentsFromRoom()
      }
    }
  }

  // Network callback to monitor network changes in real-time
  private val networkCallback =
      object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
          super.onAvailable(network)
          // Launch a coroutine to ensure synchronization completes before fetching moments
          viewModelScope.launch {
            val syncSuccessful = synchronizeWithFirebase().await()
            val deletionSyncSuccessful = synchronizeDeletionsWithFirebase().await()
            if (syncSuccessful && deletionSyncSuccessful) {
              fetchMoments(true)
            } else {
              // handle synchronization failure
              Log.e("NetworkCallback", "Synchronization with Firebase failed.")
            }
          }
        }

        override fun onLost(network: Network) {
          super.onLost(network)
          // Network lost, fetch from Room
          fetchMoments(false)
        }
      }

  // function is used to initialize the ViewModel
  init {
    // Check network status and fetch moments accordingly
    fetchMomentsFromFirebase() // Updates the UI in online mode
    if (isOnline(context)) {
      fetchMomentsFromFirebase()
    } else {
      viewModelScope.launch {
        if (userIdString != null) {
          allMomentsDao.getAllMoments(userIdString).collect { moments ->
            momentsData.value = moments
          }
        }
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
