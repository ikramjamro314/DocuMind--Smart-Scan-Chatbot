package com.example.documind.presentation.viewModels

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.example.documind.domain.Model.PdfPage
import com.example.documind.domain.useCases.home.ChatUseCase
import com.example.documind.domain.useCases.home.ExtractPagesUseCase
import com.example.documind.domain.useCases.home.ExtractTextUseCase
import com.example.documind.presentation.UiEvents.ChatUiEvents
import com.example.documind.presentation.UiEvents.ScanPdfUiEvents
import com.example.documind.presentation.navigateTo
import com.example.documind.presentation.navigations.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScanPdfViewModel @Inject constructor(
    private val extractPagesUseCase: ExtractPagesUseCase,
    private val extractTextUseCase: ExtractTextUseCase
) : ViewModel() {
    private val _scanPdfUiEvents = MutableSharedFlow<ScanPdfUiEvents>(replay = 0)
    val scanPdfUiEvents = _scanPdfUiEvents.asSharedFlow()
    fun showToast(message: String) {
        viewModelScope.launch {
            _scanPdfUiEvents.emit(ScanPdfUiEvents.ShowToast(message))
        }
    }

    private val _scanPdfUiStates = MutableStateFlow(ScanPdfUiStates())
    val scanPdfUiStates = _scanPdfUiStates.asStateFlow()

    private val _scannedPdf =  MutableStateFlow<List<PdfPage>>(emptyList())
    val scannedPdf = _scannedPdf.asStateFlow()

    fun loadPdfPages(fileUri: Uri) {
        viewModelScope.launch {
            _scanPdfUiStates.value = _scanPdfUiStates.value.copy(isLoading = true)
            extractPagesUseCase.invoke(fileUri)
                .catch { e ->
                    showToast("Error extracting PDF pages: ${e.message}")
                    _scanPdfUiStates.value = _scanPdfUiStates.value.copy(isLoading = false)
                }
                .collect { pages ->
                    _scannedPdf.value = pages
                }
            _scanPdfUiStates.value = _scanPdfUiStates.value.copy(isLoading = false)
        }

    }
    fun extractPageText(nav: NavController,imageUri: Uri,docName:String,profileId:String) {
        viewModelScope.launch {
            if (imageUri == null) {
                showToast("No Image Found")
                return@launch
            }
            _scanPdfUiStates.value =
                _scanPdfUiStates.value.copy(extractingPageUri = imageUri)

            extractTextUseCase.invoke(imageUri, onProgress = { }, docName =docName,profileId).onSuccess { text ->
                showToast("Extraction Completed!")
                _scanPdfUiStates.value =
                    _scanPdfUiStates.value.copy(extractingPageUri = null)

                nav.currentBackStackEntry
                    ?.savedStateHandle
                    ?.set("scan_result_text", text)

                navigateTo(
                    nav,
                    Routes.ScanResultScreen.createRoute(display_name = docName),
                    popUpRoute = Routes.ScanResultScreen.route
                )
            }.onFailure {
                showToast(it.message ?: "Unknown Error")
                _scanPdfUiStates.value =
                    _scanPdfUiStates.value.copy(extractingPageUri = null)
            }
        }
    }



}

data class ScanPdfUiStates(
    val isLoading: Boolean = false,
    val extractingPageUri: Uri? = null
)
