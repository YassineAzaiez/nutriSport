package com.example.profile.ui

import enums.Countries
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.Result
import com.example.domain.entities.CustomerEntity
import com.example.domain.entities.PhoneNumberEntity
import com.example.profile.domain.repository.ProfileRepository
import com.example.profile.ui.uiState.ProfileUiAction
import com.example.profile.ui.uiState.ProfileUiEvent
import com.example.profile.ui.uiState.ProfileUiState
import components.nutriSportForm.NutriSportFromState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import nutrisport.feature.profile.generated.resources.Res as ProfileRes
import nutrisport.feature.profile.generated.resources.error_failed_to_update_profile
import nutrisport.feature.profile.generated.resources.profile_updated_successfully
import resource.UiText

class ProfileViewModel(
    private val profileRepository: ProfileRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<ProfileUiEvent>()
    val uiEvent: SharedFlow<ProfileUiEvent> = _uiEvent.asSharedFlow()

    init {
        observeUser()
    }

    private fun observeUser() {
        profileRepository.user
            .onEach { user ->
                if (user != null) {
                    val isInitialLoad = _uiState.value.user == null
                    val names = user.fullName.split(" ", limit = 2)
                    val firstName = names.getOrNull(0) ?: ""
                    val lastName = names.getOrNull(1) ?: ""

                    val matchingCountry = Countries.entries.find {
                        it.dialCode == user.phoneNumber.dialCode
                    } ?: Countries.Serbia

                    _uiState.value = if (isInitialLoad) {
                        _uiState.value.copy(
                            user = user,
                            formState = NutriSportFromState(
                                firstName = firstName,
                                lastName = lastName,
                                email = user.email,
                                city = user.city,
                                postalCode = if (user.postalCode == 0) null else user.postalCode,
                                address = user.address,
                                phoneNumber = user.phoneNumber.number,
                            ),
                            selectedCountry = matchingCountry,
                        )
                    } else {
                        _uiState.value.copy(user = user)
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    fun onAction(action: ProfileUiAction) {
        when (action) {
            is ProfileUiAction.OnFormChange -> {
                _uiState.value = _uiState.value.copy(formState = action.formState)
            }

            is ProfileUiAction.OnCountrySelect -> {
                _uiState.value = _uiState.value.copy(
                    selectedCountry = action.country,
                    isCountryPickerOpen = false,
                )
            }

            is ProfileUiAction.OnCountryPickerToggle -> {
                _uiState.value = _uiState.value.copy(isCountryPickerOpen = action.isOpen)
            }

            is ProfileUiAction.OnUpdateClick -> {
                updateProfile()
            }
        }
    }

    private fun updateProfile() {
        val currentState = _uiState.value
        val validatedForm = currentState.formState.validate()

        if (!validatedForm.isValid) {
            _uiState.value = currentState.copy(formState = validatedForm)
            return
        }

        val currentCustomer = currentState.user ?: CustomerEntity()
        val updatedCustomer = currentCustomer.copy(
            fullName = "${validatedForm.firstName.trim()} ${validatedForm.lastName.trim()}".trim(),
            city = validatedForm.city ?: "",
            postalCode = validatedForm.postalCode ?: 0,
            address = validatedForm.address ?: "",
            phoneNumber = PhoneNumberEntity(
                dialCode = currentState.selectedCountry.dialCode,
                number = validatedForm.phoneNumber ?: "",
            ),
        )

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            when (val result = profileRepository.updateUser(updatedCustomer)) {
                is Result.Success -> {
                    _uiEvent.emit(
                        ProfileUiEvent.ShowSuccess(
                            UiText.Resource(ProfileRes.string.profile_updated_successfully)
                        )
                    )
                }

                is Result.Error -> {
                    val msg = (result as? Result.Error.Unknown)?.message
                    if (!msg.isNullOrBlank()) {
                        _uiEvent.emit(ProfileUiEvent.ShowError(UiText.DynamicString(msg)))
                    } else {
                        _uiEvent.emit(
                            ProfileUiEvent.ShowError(
                                UiText.Resource(ProfileRes.string.error_failed_to_update_profile)
                            )
                        )
                    }
                }
            }

            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }
}
