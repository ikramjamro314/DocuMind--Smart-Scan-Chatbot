package com.example.documind.domain.useCases.home

import android.net.Uri
import com.example.documind.domain.Repository.HomeRepository
import jakarta.inject.Inject

class ExtractTextUseCase @Inject constructor(
    private val repository: HomeRepository
) {
    suspend operator fun invoke(
        imageUri: Uri,
        onProgress: (Int) -> Unit,
        docName: String,
        profileId:String
    ): Result<String> = repository.extractTextFromScannedDoc(imageUri, onProgress, docName,profileId)
}