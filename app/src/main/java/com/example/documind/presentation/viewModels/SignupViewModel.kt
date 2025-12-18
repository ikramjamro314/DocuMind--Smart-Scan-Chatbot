package com.example.documind.presentation.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.example.documind.domain.useCases.user.SaveProfileUseCase
import com.example.documind.domain.useCases.auth.SignUpUseCase
import com.example.documind.domain.useCases.user.UpdateLoginStateUseCase
import com.example.documind.presentation.UiEvents.SignupUiEvents
import com.example.documind.presentation.navigateTo
import com.example.documind.presentation.navigations.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class SignupViewModel @Inject constructor(
    private val signUpUseCase: SignUpUseCase,
    private val saveProfileUseCase: SaveProfileUseCase,
    private val updateLoginStateUseCase: UpdateLoginStateUseCase,
) : ViewModel() {
    private val _signupUiStates = MutableStateFlow(SignupUiStates())
    val signupUiStates = _signupUiStates.asStateFlow()
    private val _signupUiEvents = MutableSharedFlow<SignupUiEvents>(replay =0)
    val signupUiEvents = _signupUiEvents.asSharedFlow()

    fun showToast(message: String) {
        viewModelScope.launch {
            _signupUiEvents.emit(SignupUiEvents.ShowToast(message))
        }
    }

    fun onNameChange(name: String) {
        _signupUiStates.value = _signupUiStates.value.copy(name = name)
    }
    fun onEmailChange(email: String) {
        _signupUiStates.value = _signupUiStates.value.copy(email = email)
    }
    fun onPasswordChange(password: String) {
        _signupUiStates.value = _signupUiStates.value.copy(password = password)
    }
    fun resetSignupForm(){
        _signupUiStates.value = SignupUiStates()
    }

    fun signUp(nv: NavController) {
        val name = _signupUiStates.value.name
        val email = _signupUiStates.value.email
        val password = _signupUiStates.value.password

        if (name.isEmpty() or email.isEmpty() or password.isEmpty()) {
            showToast("All Fields are Required!")
            return
        }

        if (!email.contains("@")) {
            showToast("Please enter a valid Email!")
            return
        }

        if (password.length < 6) {
            showToast("Password must be greater than 6!")
            return
        }

        _signupUiStates.value = _signupUiStates.value.copy(isLoading = true)
        viewModelScope.launch {
            signUpUseCase.invoke(email, password).onSuccess {
                val user = it.copy(name = name)
                saveProfileUseCase.invoke(user).onSuccess{
                    showToast("Profile Saved Successful!")
                }.onFailure{
                    showToast(it.message?:"Unknown Error")
                }
                showToast("Sign Up Successful!")
                updateLoginStateUseCase.invoke(isLogin = true, id = it.id)
                navigateTo(
                    nv,
                    route = Routes.HomeScreen.route,
                    popUpRoute = Routes.SignUpScreen.route
                )
                resetSignupForm()
                _signupUiStates.value = _signupUiStates.value.copy(isLoading = false)
            }.onFailure {
                _signupUiStates.value = _signupUiStates.value.copy(isLoading = false)
                showToast(it.message ?: "Unknown Error!")
            }
        }
    }
}

data class SignupUiStates(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
)