package com.example.documind.domain.useCases.home

import android.app.Activity
import android.content.IntentSender
import com.example.documind.domain.Repository.AuthRepository
import com.example.documind.domain.Repository.HomeRepository
import jakarta.inject.Inject

class ChatUseCase @Inject constructor(
    private val repository: HomeRepository
) {
    suspend operator fun invoke(
        documentText: String,
        question: String
    ): Result<String> = repository.handleChat(documentText = documentText,question = question)
}