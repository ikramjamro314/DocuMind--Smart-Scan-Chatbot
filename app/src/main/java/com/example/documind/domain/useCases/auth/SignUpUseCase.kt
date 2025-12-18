package com.example.documind.domain.useCases.auth

import com.example.documind.domain.Repository.AuthRepository
import jakarta.inject.Inject

class SignUpUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String) =
        repository.signUp(email, password)
}