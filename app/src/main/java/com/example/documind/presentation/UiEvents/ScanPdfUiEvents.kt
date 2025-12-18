package com.example.documind.presentation.UiEvents

sealed class ScanPdfUiEvents {
    data class ShowToast(val message: String) : ScanPdfUiEvents()
}