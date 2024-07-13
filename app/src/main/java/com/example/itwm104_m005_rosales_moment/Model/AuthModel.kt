// AuthModel.kt
package com.example.itwm104_m005_rosales_moment.Model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

object AuthModel : ViewModel() {
    private val _userEmail = MutableStateFlow<String?>(null)
    val userEmail: StateFlow<String?> = _userEmail

    private val _userId = MutableStateFlow<String?>(null)
    val userId: StateFlow<String?> = _userId

    fun updateUserInfo(email: String, userId: String) {
        viewModelScope.launch {
            _userEmail.value = email
            _userId.value = userId
        }
    }

    fun clearUserInfo() {
        viewModelScope.launch {
            _userEmail.value = null
            _userId.value = null
        }
    }

    fun isLoggedIn(): Boolean = _userEmail.value != null && _userId.value != null

    fun initializeUserInfo() {
        val currentUser = FirebaseAuth.getInstance().currentUser
        currentUser?.let {
            viewModelScope.launch {
                _userEmail.value = it.email
                _userId.value = it.uid
            }
        }
    }
}