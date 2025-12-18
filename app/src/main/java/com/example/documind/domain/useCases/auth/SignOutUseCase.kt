package com.example.documind.domain.useCases.auth

import com.example.documind.domain.Repository.AuthRepository
import jakarta.inject.Inject

class SignOutUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke() = repository.signOut()
}