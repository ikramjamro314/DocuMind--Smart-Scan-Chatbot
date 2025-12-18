package com.example.documind.presentation.UiEvents

sealed class ChatUiEvents {
    data class ShowToast(val message: String) : ChatUiEvents()
}