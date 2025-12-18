package com.example.documind.presentation.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.documind.data.remote.model.ChatMessage
import com.example.documind.domain.useCases.home.ChatUseCase
import com.example.documind.presentation.UiEvents.ChatUiEvents
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel@Inject constructor(
    private val chatUseCase: ChatUseCase
) : ViewModel() {
    private val _chatUiEvents = MutableSharedFlow<ChatUiEvents>(replay = 0)
    val chatUiEvents = _chatUiEvents.asSharedFlow()
    fun showToast(message: String) {
        viewModelScope.launch {
            _chatUiEvents.emit(ChatUiEvents.ShowToast(message))
        }
    }

    private val _chatUiState = MutableStateFlow(ChatUiStates())
    val chatUiState = _chatUiState.asStateFlow()

    fun clearMessages() {
        _chatUiState.value = _chatUiState.value.copy(messages = emptyList())
    }

    fun sendMessage(document: String, userMessage: String) {
        val currentList = _chatUiState.value.messages.toMutableList()

        // Add user message
        currentList.add(ChatMessage(userMessage, isUser = true))
        _chatUiState.value = _chatUiState.value.copy(messages = currentList)

        viewModelScope.launch {
            val aiMessage = ChatMessage("", isUser = false, isLoading = true)
            currentList.add(aiMessage)
            _chatUiState.value = _chatUiState.value.copy(messages = currentList)

            chatUseCase(document, userMessage).onSuccess { aiResponse ->
                val updatedList = currentList.toMutableList()
                val index = updatedList.indexOf(aiMessage)
                if (index != -1) {
                    updatedList[index] = aiMessage.copy(text = aiResponse, isLoading = false)
                }
                _chatUiState.value = _chatUiState.value.copy(messages = updatedList)
            }.onFailure { error ->
                showToast(error.message ?: "Unknown Error")
                // Remove loading AI message on error
                val updatedList = currentList.toMutableList()
                updatedList.remove(aiMessage)
                _chatUiState.value = _chatUiState.value.copy(messages = updatedList)

            }
        }
    }
}

data class ChatUiStates(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false
)