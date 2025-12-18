package com.example.documind.domain.useCases.home

import android.app.Activity
import android.content.IntentSender
import com.example.documind.domain.Repository.AuthRepository
import com.example.documind.domain.Repository.HomeRepository
import jakarta.inject.Inject

class GetDocCountUseCase @Inject constructor(
    private val repository: HomeRepository
) {
    operator fun invoke(profileId:String) = repository.getCount(profileId)
}