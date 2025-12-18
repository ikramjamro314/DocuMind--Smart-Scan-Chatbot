package com.example.documind.domain.useCases.home

import android.net.Uri
import com.example.documind.domain.Model.PdfPage
import com.example.documind.domain.Repository.HomeRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow

class ExtractPagesUseCase @Inject constructor(
    private val repository: HomeRepository
) {
     operator fun invoke(
        uri: Uri
    ): Flow<List<PdfPage>> = repository.extractPagesFromPdf(fileUri = uri)
}