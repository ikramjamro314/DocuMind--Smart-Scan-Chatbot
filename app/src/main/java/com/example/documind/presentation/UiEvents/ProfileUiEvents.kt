package com.example.documind.presentation.UiEvents

sealed class ProfileUiEvents {
    data class ShowToast(val message: String) : ProfileUiEvents()
}