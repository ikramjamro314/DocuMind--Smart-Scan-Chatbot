package com.example.documind.presentation.viewModels

import android.app.Activity
import android.content.IntentSender
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.example.documind.domain.useCases.home.ExtractTextUseCase
import com.example.documind.domain.useCases.home.ScanDocumentUseCase
import com.example.documind.presentation.UiEvents.LoginUiEvents
import com.example.documind.presentation.UiEvents.ScanUiEvents
import com.example.documind.presentation.navigateTo
import com.example.documind.presentation.navigations.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val scanDocUseCase: ScanDocumentUseCase,
    private val extractTextUseCase: ExtractTextUseCase
) : ViewModel() {
    private val _scanUiEvents = MutableSharedFlow<ScanUiEvents>(replay = 0)
    val scanUiEvents = _scanUiEvents.asSharedFlow()
    fun showToast(message: String) {
        viewModelScope.launch {
            _scanUiEvents.emit(ScanUiEvents.ShowToast(message))
        }
    }

    private val _scanUiState = MutableStateFlow(ScanUiStates())
    val scanUiState = _scanUiState.asStateFlow()

    fun saveScannedImages(images: List<Uri>, onDone: () -> Unit) {
        _scanUiState.value = _scanUiState.value.copy(imageUris = images)
        onDone.invoke()
    }

    private val _scanIntentSender = MutableStateFlow<IntentSender?>(null)
    val scanIntentSender: StateFlow<IntentSender?> = _scanIntentSender

    fun clearScanIntentSender() {
        _scanIntentSender.value = null
    }

    fun prepareScanDocument(activity: Activity) {
        viewModelScope.launch {
            scanDocUseCase(activity).onSuccess {
                _scanIntentSender.value = it
            }.onFailure {
                it.printStackTrace()
            }
        }
    }

    fun extractText(nav: NavController,docName:String,profileId:String) {
        _scanUiState.value = _scanUiState.value.copy(isLoading = true)
        viewModelScope.launch {
            val imageUri = _scanUiState.value.imageUris.first()
            if (imageUri == null) {
                showToast("No Image Found")
                return@launch
            }
                extractTextUseCase.invoke(imageUri, docName = docName, profileId = profileId,onProgress = { p->
                    viewModelScope.launch {
                        val current = _scanUiState.value.progress
                        for(i in current until p) {
                            delay(10)
                            _scanUiState.value = _scanUiState.value.copy(progress = i)
                        }
                    }
                }).onSuccess { text ->
                    showToast("Extraction Completed!")
                    _scanUiState.value = _scanUiState.value.copy(isLoading = false)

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
                    _scanUiState.value = _scanUiState.value.copy(isLoading = false)
                }
        }
    }
}

data class ScanUiStates(
    val imageUris: List<Uri> = emptyList(),
    val isLoading: Boolean = false,
    val progress: Int = 0
)