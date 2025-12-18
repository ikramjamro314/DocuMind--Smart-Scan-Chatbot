package com.example.documind.presentation.UiEvents

sealed class ScanResultUiEvents {
    data class ShowToast(val message: String) : ScanResultUiEvents()
}