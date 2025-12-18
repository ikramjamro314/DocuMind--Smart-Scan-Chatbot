package com.example.documind.domain.useCases.home

import android.app.Activity
import android.content.IntentSender
import com.example.documind.domain.Repository.AuthRepository
import com.example.documind.domain.Repository.HomeRepository
import jakarta.inject.Inject

class DeleteDocUseCase @Inject constructor(
    private val repository: HomeRepository
) {
    suspend operator fun invoke(
        docId: Int
    ) = repository.deleteDoc(docId)
}