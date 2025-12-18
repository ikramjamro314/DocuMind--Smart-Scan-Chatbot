package com.example.documind.presentation.viewModels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.documind.domain.useCases.home.DeleteDocUseCase
import com.example.documind.domain.useCases.home.GetAllDocUseCase
import com.example.documind.domain.useCases.home.GetDocCountUseCase
import com.example.documind.domain.useCases.user.GetUserDataUserCase
import com.example.documind.presentation.USER_NODE
import com.example.documind.presentation.UiEvents.HomeUiEvents
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.security.PrivateKey
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(
    private val getUserDataUserCase: GetUserDataUserCase,
    private val getAllDocUseCase: GetAllDocUseCase,
    private val deleteDocUseCase: DeleteDocUseCase
) : ViewModel() {
    val userState = getUserDataUserCase.invoke()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)

    val docs = userState
        .filterNotNull()
        .flatMapLatest { user ->
            getAllDocUseCase(user.id)
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            emptyList()
        )

    private val _homeUiEvents = MutableSharedFlow<HomeUiEvents>(replay =0)
    val homeUiEvents = _homeUiEvents.asSharedFlow()
    fun showToast(message: String) {
        viewModelScope.launch {
            _homeUiEvents.emit(HomeUiEvents.ShowToast(message))
        }
    }

    fun deleteDoc(id:Int){
        viewModelScope.launch {
            deleteDocUseCase.invoke(id)
            showToast("Document Deleted!")
        }
    }

    }

data class UserUiStates(
    val isLoading: Boolean = false,
)