package com.example.auth.ui.screens

import ContentWithMessageBar
import MessageBarPosition
import MessageBarState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.auth.ui.AuthViewModel
import com.example.auth.ui.components.GoogleButton
import com.example.auth.ui.screens.uiState.AuthUiEvent
import com.example.auth.ui.screens.uiState.AuthUiState
import com.mmk.kmpauth.core.SignInState
import com.mmk.kmpauth.google.rememberGoogleAuthState
import kotlinx.coroutines.flow.collectLatest
import nutrisport.core.systemdesign.generated.resources.Res as SharedRes
import nutrisport.core.systemdesign.generated.resources.app_name
import nutrisport.feature.auth.generated.resources.Res as AuthRes
import nutrisport.feature.auth.generated.resources.sign_in_text
import org.jetbrains.compose.resources.stringResource
import rememberMessageBarState
import theme.NutriSportTheme

@Composable
fun AuthScreen(viewModel: AuthViewModel, modifier: Modifier = Modifier) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val messageBarState = rememberMessageBarState()
    val googleSignIn = rememberGoogleAuthState(onResult = viewModel::onGoogleSignInResult)
    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is AuthUiEvent.ShowSuccess -> {
                }

                is AuthUiEvent.ShowError -> {
                    messageBarState.addError(event.message.asString())
                }
            }
        }
    }
    AuthContent(
        modifier = modifier,
        uiState = uiState,
        messageBarState = messageBarState,
        googleSignIn = googleSignIn
    )
}

@Composable
private fun AuthContent(
    modifier: Modifier = Modifier,
    uiState: AuthUiState,
    messageBarState: MessageBarState,
    googleSignIn: SignInState
) {
    ContentWithMessageBar(
        modifier = modifier,
        messageBarState = messageBarState,
        position = MessageBarPosition.TOP,
        successContainerColor = NutriSportTheme.extraColors.brandYellow,
        successContentColor = MaterialTheme.colorScheme.secondary,
        errorContainerColor = MaterialTheme.colorScheme.error,
        errorContentColor = MaterialTheme.colorScheme.onSecondary
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(SharedRes.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(AuthRes.string.sign_in_text),
                    modifier = Modifier.alpha(0.5f),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            GoogleButton(
                modifier = Modifier.fillMaxWidth(),
                loading = uiState.isLoading
            ) {
                googleSignIn.launch()
            }
        }
    }
}
