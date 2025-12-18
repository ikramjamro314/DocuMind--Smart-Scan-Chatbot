package com.example.documind.presentation.UiEvents

sealed class HomeUiEvents {
    data class ShowToast(val message: String) : HomeUiEvents()
}