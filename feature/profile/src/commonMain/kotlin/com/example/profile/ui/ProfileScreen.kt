package com.example.profile.ui

import ContentWithMessageBar
import MessageBarPosition
import MessageBarState
import rememberMessageBarState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.profile.ui.uiState.ProfileUiAction
import com.example.profile.ui.uiState.ProfileUiEvent
import com.example.profile.ui.uiState.ProfileUiState
import components.NutriSportButton
import components.nutriSportDialogs.CountryPickerDialog
import components.nutriSportForm.ProfileForm
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.viewmodel.koinViewModel
import resource.Resource
import theme.NutriSportTheme

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val messageBarState = rememberMessageBarState()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is ProfileUiEvent.ShowSuccess -> {
                    messageBarState.addSuccess(event.message.asString())
                }
                is ProfileUiEvent.ShowError -> {
                    messageBarState.addError(event.message.asString())
                }
            }
        }
    }

    ProfileScreenContent(
        modifier = modifier,
        uiState = uiState,
        messageBarState = messageBarState,
        onAction = viewModel::onAction,
    )
}

@Composable
private fun ProfileScreenContent(
    modifier: Modifier = Modifier,
    uiState: ProfileUiState,
    messageBarState: MessageBarState,
    onAction: (ProfileUiAction) -> Unit,
) {
    ContentWithMessageBar(
        messageBarState = messageBarState,
        position = MessageBarPosition.TOP,
        modifier = modifier,
        successContainerColor = NutriSportTheme.extraColors.brandYellow,
        successContentColor = MaterialTheme.colorScheme.secondary,
        errorContainerColor = MaterialTheme.colorScheme.error,
        errorContentColor = MaterialTheme.colorScheme.onSecondary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            ProfileForm(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                data = uiState.formState,
                onDataChange = { updatedState ->
                    onAction(ProfileUiAction.OnFormChange(updatedState))
                },
                country = uiState.selectedCountry,
                onCountrySelect = {
                    onAction(ProfileUiAction.OnCountryPickerToggle(true))
                }
            )

            NutriSportButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                text = "Update",
                icon = Resource.Icon.Checkmark,
                enabled = !uiState.isLoading,
                onClick = {
                    onAction(ProfileUiAction.OnUpdateClick)
                }
            )

            if (uiState.isCountryPickerOpen) {
                CountryPickerDialog(
                    country = uiState.selectedCountry,
                    onDismiss = {
                        onAction(ProfileUiAction.OnCountryPickerToggle(false))
                    },
                    onConfirmClick = { country ->
                        onAction(ProfileUiAction.OnCountrySelect(country))
                    }
                )
            }
        }
    }
}
