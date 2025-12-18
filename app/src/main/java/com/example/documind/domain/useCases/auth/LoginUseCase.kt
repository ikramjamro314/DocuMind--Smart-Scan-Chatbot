package com.example.documind.domain.useCases.auth

import com.example.documind.domain.Model.UserData
import com.example.documind.domain.Repository.AuthRepository
import jakarta.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<UserData> = repository.logIn(email,password)
}