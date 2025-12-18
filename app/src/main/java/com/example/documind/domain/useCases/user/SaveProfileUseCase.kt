package com.example.documind.domain.useCases.user

import com.example.documind.domain.Model.UserData
import com.example.documind.domain.Repository.UserRepository
import jakarta.inject.Inject

class SaveProfileUseCase @Inject constructor(
    private val repository: UserRepository
) {
    suspend operator fun invoke(user: UserData) = repository.saveProfile(user)
}