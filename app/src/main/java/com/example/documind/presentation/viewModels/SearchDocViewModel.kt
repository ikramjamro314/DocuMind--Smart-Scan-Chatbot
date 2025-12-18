package com.example.documind.presentation.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.documind.domain.useCases.home.DeleteDocUseCase
import com.example.documind.domain.useCases.home.GetAllDocUseCase
import com.example.documind.domain.useCases.user.GetUserDataUserCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchDocViewModel @Inject constructor(
    private val getAllDocUseCase: GetAllDocUseCase,
    private val deleteDocUseCase: DeleteDocUseCase,
    private val getUserDataUserCase: GetUserDataUserCase,
): ViewModel() {

  private val userState = getUserDataUserCase.invoke()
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

    val searchQuery = MutableStateFlow("")


    val filteredDocs = combine(docs, searchQuery) { list, query ->
        if (query.isBlank()) {
            list
        } else {
            val q = query.lowercase()
            list.filter { doc ->
                doc.title.lowercase().contains(q) ||
                        doc.txt.lowercase().contains(q)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun deleteDoc(id:Int){
        viewModelScope.launch {
            deleteDocUseCase.invoke(id)
        }
    }

}