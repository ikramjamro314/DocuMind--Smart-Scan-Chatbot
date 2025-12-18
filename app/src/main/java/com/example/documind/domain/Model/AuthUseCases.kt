package com.example.documind.domain.Model

import com.example.documind.domain.useCases.auth.ForgetPasswordUseCase
import com.example.documind.domain.useCases.auth.GoogleSignInIntentUseCase
import com.example.documind.domain.useCases.auth.GoogleSignInUseCase
import com.example.documind.domain.useCases.auth.LoginUseCase
import com.example.documind.domain.useCases.auth.SignOutUseCase
import com.example.documind.domain.useCases.auth.SignUpUseCase

data class AuthUseCases(
    val login: LoginUseCase,
    val googleSignIn: GoogleSignInUseCase,
    val googleSignInIntent: GoogleSignInIntentUseCase,
    val signOut: SignOutUseCase,
    val forgetPassword: ForgetPasswordUseCase,
    val signUp: SignUpUseCase
)

