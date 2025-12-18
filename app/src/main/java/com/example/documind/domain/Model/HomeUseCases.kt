package com.example.documind.domain.Model

import com.example.documind.domain.useCases.auth.ForgetPasswordUseCase
import com.example.documind.domain.useCases.auth.GoogleSignInIntentUseCase
import com.example.documind.domain.useCases.auth.GoogleSignInUseCase
import com.example.documind.domain.useCases.auth.LoginUseCase
import com.example.documind.domain.useCases.auth.SignOutUseCase
import com.example.documind.domain.useCases.auth.SignUpUseCase
import com.example.documind.domain.useCases.home.ChatUseCase
import com.example.documind.domain.useCases.home.DeleteDocUseCase
import com.example.documind.domain.useCases.home.ExtractPagesUseCase
import com.example.documind.domain.useCases.home.ExtractTextUseCase
import com.example.documind.domain.useCases.home.GetAllDocUseCase
import com.example.documind.domain.useCases.home.GetDocCountUseCase
import com.example.documind.domain.useCases.home.ScanDocumentUseCase

data class HomeUseCases(
    val scanDoc: ScanDocumentUseCase,
    val extractText: ExtractTextUseCase,
    val handleChat: ChatUseCase,
    val deleteDoc: DeleteDocUseCase,
    val getAllDoc: GetAllDocUseCase,
    val getDocCount : GetDocCountUseCase,
    val extractPages: ExtractPagesUseCase
)

