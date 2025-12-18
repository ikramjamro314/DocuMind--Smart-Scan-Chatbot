package com.example.documind.presentation.viewModels

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import androidx.lifecycle.VIEW_MODEL_STORE_OWNER_KEY
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.documind.domain.useCases.home.ExtractTextUseCase
import com.example.documind.domain.useCases.home.ScanDocumentUseCase
import com.example.documind.presentation.UiEvents.ScanResultUiEvents
import com.example.documind.presentation.UiEvents.ScanUiEvents
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class ScanResultViewModel @Inject constructor(
) : ViewModel() {
    private val _scanResultUiEvents = MutableSharedFlow<ScanResultUiEvents>(replay = 0)
    val scanResultUiEvents = _scanResultUiEvents.asSharedFlow()
    fun showToast(message: String) {
        viewModelScope.launch {
            _scanResultUiEvents.emit(ScanResultUiEvents.ShowToast(message))
        }
    }

    private val _scanUiState = MutableStateFlow(ScanUiStates())
    val scanUiState = _scanUiState.asStateFlow()
    @SuppressLint("ServiceCast")
    fun copyText(ctx: Context, text: String) {
            val clipboard = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("document", text))
            showToast("Copied!")
    }
    @RequiresApi(Build.VERSION_CODES.Q)
    fun downloadTextFile(ctx: Context, text: String) {
        val date = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())

        val filename = "scanned_document_${date}.txt"

        val resolver = ctx.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, filename)
            put(MediaStore.Downloads.MIME_TYPE, "text/plain")
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }

         // add an empty file entry
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)

        uri?.let {
            resolver.openOutputStream(it)?.use { output ->
                output.write(text.toByteArray())
            }
            showToast("Downloaded")
        }
    }
    fun shareTextFile(ctx: Context, text: String) {

        val date = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val filename = "scanned_document_${date}.txt"
        val file = File(ctx.cacheDir, filename)
        file.writeText(text)

        val uri = FileProvider.getUriForFile(
            ctx,
            "${ctx.packageName}.provider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        ctx.startActivity(Intent.createChooser(intent, "Share as TXT"))
    }

}

data class ScanResultUiStates(
    val isLoading: Boolean = false,
)
