package com.example.documind.domain.useCases.auth

import com.example.documind.domain.Repository.AuthRepository
import jakarta.inject.Inject

class GoogleSignInIntentUseCase @Inject constructor(
    private val repository: AuthRepository
) {
     operator fun invoke() = repository.googleSignInIntent()
}