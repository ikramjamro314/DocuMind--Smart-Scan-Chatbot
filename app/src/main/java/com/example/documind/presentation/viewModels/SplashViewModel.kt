package com.example.documind.presentation.viewModels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.documind.domain.useCases.user.GetUserDataUserCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val getUserDataUserCase: GetUserDataUserCase
) : ViewModel() {

    init {
        checkLoggedInUser()
    }

    private val _isLoggedIn = MutableStateFlow<Boolean?>(null)
    val isLoggedIn = _isLoggedIn.asStateFlow()

    private fun checkLoggedInUser() {
        viewModelScope.launch {
            try {
                Log.e("Check", "Starting login check...")
                val user = getUserDataUserCase().first()
                Log.e("Check", "User emitted: $user")
                _isLoggedIn.value = user != null
                Log.e("Check", "isLoggedIn = ${_isLoggedIn.value}")
            } catch (e: Exception) {
                Log.e("Check", "ERROR in checkLoggedInUser: ${e.message}")
                _isLoggedIn.value = false
            }
        }
    }
}