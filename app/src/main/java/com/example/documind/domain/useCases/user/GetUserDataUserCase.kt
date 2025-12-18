package com.example.documind.domain.useCases.user

import com.example.documind.domain.Model.UserData
import com.example.documind.domain.Repository.UserRepository
import jakarta.inject.Inject

class GetUserDataUserCase @Inject constructor(
    private val repository: UserRepository
) {
     operator fun invoke() = repository.getLoggedInUser()
}