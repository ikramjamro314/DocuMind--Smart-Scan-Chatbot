package com.example.documind.domain.useCases.auth

import com.example.documind.domain.Repository.AuthRepository
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import jakarta.inject.Inject

class GoogleSignInUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(account: GoogleSignInAccount) = repository.googleSignIn(account)
}