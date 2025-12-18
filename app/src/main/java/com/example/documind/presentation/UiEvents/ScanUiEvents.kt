package com.example.documind.presentation.UiEvents

sealed class ScanUiEvents {
    data class ShowToast(val message: String) : ScanUiEvents()
}