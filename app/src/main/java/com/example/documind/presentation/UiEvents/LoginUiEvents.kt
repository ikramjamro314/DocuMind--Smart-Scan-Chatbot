package com.example.documind.presentation.UiEvents

sealed class LoginUiEvents {
    data class ShowToast(val message: String) : LoginUiEvents()
}