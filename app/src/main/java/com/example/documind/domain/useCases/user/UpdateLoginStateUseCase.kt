package com.example.documind.domain.useCases.user

import com.example.documind.domain.Repository.UserRepository
import jakarta.inject.Inject

class UpdateLoginStateUseCase @Inject constructor(
    private val repository: UserRepository
) {
    suspend operator fun invoke(isLogin: Boolean , id: String) = repository.login(isLogin = isLogin, profileId = id)
}