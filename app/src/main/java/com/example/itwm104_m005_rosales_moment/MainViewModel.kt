package com.example.itwm104_m005_rosales_moment

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


class MainViewModel() : ViewModel() {
  private val _bitmaps = MutableStateFlow<List<Bitmap>>(emptyList())
  val bitmaps = _bitmaps.asStateFlow()

  val allMomentsDao = MainDatabaseInstance.allMomentsDB.getAllMomentsDao()
  val allMoments = allMomentsDao.getAllMoments()

  fun onCaptureMoment(bitmap: Bitmap) {
    _bitmaps.value += bitmap
  }

  fun onSaveMoment(uri: String, title: String, description: String, id: Int? = null) {
    viewModelScope.launch {
      allMomentsDao.upsertAllMoments(
        AllMomentsEntity(uri = uri, title = title, description = description, id = id))
    }
  }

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

}
