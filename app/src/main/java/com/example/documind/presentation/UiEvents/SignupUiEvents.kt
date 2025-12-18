package com.example.documind.presentation.UiEvents

sealed class SignupUiEvents {
    data class ShowToast(val message: String) : SignupUiEvents()
}