package com.example.itwm104_m005_rosales_moment

import android.graphics.Bitmap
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

  fun onSaveMoment(uri: String, title: String, description: String) {
    viewModelScope.launch {
      allMomentsDao.upsertAllMoments(
          AllMomentsEntity(uri = uri, title = title, description = description, id = null))
    }
  }

}
