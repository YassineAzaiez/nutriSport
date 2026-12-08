package com.example.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.domain.repository.AuthentificationRepository
import com.example.auth.ui.screens.uiState.AuthUiEvent
import com.example.auth.ui.screens.uiState.AuthUiState
import com.example.domain.Result
import com.example.domain.entities.AuthUser
import com.mmk.kmpauth.core.auth.KMPAuthUser
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import nutrisport.feature.auth.generated.resources.error_network_unavailable
import nutrisport.feature.auth.generated.resources.error_sign_in_canceled
import nutrisport.feature.auth.generated.resources.error_unknown
import nutrisport.feature.auth.generated.resources.sign_in_successful
import resource.UiText

import nutrisport.feature.auth.generated.resources.Res as AuthRes


class AuthViewModel(
    private val authentificationRepository: AuthentificationRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<AuthUiEvent>()
    val uiEvent: SharedFlow<AuthUiEvent> = _uiEvent.asSharedFlow()

    val isLoggedIn: StateFlow<Boolean?> = authentificationRepository.isUserLoggedIn
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun onLoadingStarted(isLoading: Boolean) {
        _uiState.value = _uiState.value.copy(isLoading = isLoading)
    }

    fun onGoogleSignInResult(result: kotlin.Result<KMPAuthUser>) {

        viewModelScope.launch {
            result.onSuccess { kmpUser ->
                createCustomer(kmpUser.toAuthUser())
            }.onFailure { error ->
                onLoadingStarted(false)
                val errorResource = when {
                    error.message?.contains("A network error") == true ->
                        AuthRes.string.error_network_unavailable

                    error.message?.contains("Idtoken is null") == true ->
                        AuthRes.string.error_sign_in_canceled

                    else ->
                        AuthRes.string.error_unknown
                }
                _uiEvent.emit(AuthUiEvent.ShowError(UiText.Resource(errorResource)))
            }
        }
    }


    private fun createCustomer(user: AuthUser) {
        viewModelScope.launch {
            onLoadingStarted(true)
            when (val result = authentificationRepository.loginCustomer(user)) {
                is Result.Success -> {
                    _uiEvent.emit(
                        AuthUiEvent.ShowSuccess(
                            UiText.Resource(AuthRes.string.sign_in_successful)
                        )
                    )

                }

                is Result.Error -> {
                    val errorMessage = (result as? Result.Error.Unknown)?.message ?: "Sign in failed"
                    _uiEvent.emit(
                        AuthUiEvent.ShowError(
                            UiText.DynamicString(errorMessage)
                        )
                    )
                }
            }

            onLoadingStarted(false)
        }
    }

    fun logOut() {
        viewModelScope.launch {
            authentificationRepository.signOut()
        }
    }
}
