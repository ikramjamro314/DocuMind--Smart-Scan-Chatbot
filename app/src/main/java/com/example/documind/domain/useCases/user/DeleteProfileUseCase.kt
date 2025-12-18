package com.example.documind.domain.useCases.user

import com.example.documind.domain.Repository.UserRepository
import jakarta.inject.Inject

class DeleteProfileUseCase @Inject constructor(
    private val repository: UserRepository
) {
    suspend operator fun invoke(id: String) = repository.deleteUser(id)
}