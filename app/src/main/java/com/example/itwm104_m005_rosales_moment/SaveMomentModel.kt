package com.example.itwm104_m005_rosales_moment

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SaveMomentModel(private val allMomentsDao: AllMomentsDao): ViewModel() {
    fun saveMoment(uri: String, title: String, description: String) {
        viewModelScope.launch {
            val moment = AllMomentsEntity(uri, title, description)
            allMomentsDao.upsertAllMoments(moment)
        }
    }
}