package com.example.adminpanel.ui.manageProduct

import ContentWithMessageBar
import MessageBarPosition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.adminpanel.ui.manageProduct.components.AddProductScreenContent
import com.example.adminpanel.ui.manageProduct.uiState.ManageProductUiAction
import com.example.adminpanel.ui.manageProduct.uiState.ManageProductUiEvent
import com.example.adminpanel.utils.PhotoPicker
import components.NutriSportTopAppBar
import kotlinx.coroutines.flow.collectLatest
import nutrisport.feature.adminpanel.generated.resources.Res
import nutrisport.feature.adminpanel.generated.resources.add_product_title
import nutrisport.feature.adminpanel.generated.resources.delete
import nutrisport.feature.adminpanel.generated.resources.delete_product_description
import nutrisport.feature.adminpanel.generated.resources.edit_product_title
import nutrisport.feature.adminpanel.generated.resources.more_options
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import rememberMessageBarState
import resource.Resource
import theme.NutriSportTheme

@Composable
fun ManageProductScreen(viewModel: ManageProductViewModel, onGoBack: () -> Unit, modifier: Modifier = Modifier) {
    val imagePicker = remember { PhotoPicker() }
    imagePicker.InitializePhotoPicker(
        onImageSelect = { file ->
            viewModel.onAction(ManageProductUiAction.OnImageSelected(file))
        }
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val messageBarState = rememberMessageBarState()
    var showMenu by remember { mutableStateOf(false) }
    val currentOnGoBack by rememberUpdatedState(onGoBack)

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is ManageProductUiEvent.ShowSuccess -> {
                    messageBarState.addSuccess(event.message.asString())
                }

                is ManageProductUiEvent.ShowError -> {
                    messageBarState.addError(event.message.asString())
                }

                is ManageProductUiEvent.NavigateBack -> {
                    currentOnGoBack()
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = {
            NutriSportTopAppBar(
                title = if (uiState.state.isEditMode) {
                    stringResource(Res.string.edit_product_title)
                } else {
                    stringResource(
                        Res.string.add_product_title
                    )
                },
                onGoBack = onGoBack,
                actions = {
                    if (uiState.state.isEditMode) {
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(
                                    painter = painterResource(Resource.Icon.VerticalMenu),
                                    contentDescription = stringResource(Res.string.more_options),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                DropdownMenuItem(
                                    contentPadding = PaddingValues(vertical = 8.dp),
                                    text = { Text(stringResource(Res.string.delete)) },
                                    leadingIcon = {
                                        Icon(
                                            painter = painterResource(Resource.Icon.Delete),
                                            contentDescription = stringResource(Res.string.delete_product_description),
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    onClick = {
                                        showMenu = false
                                        viewModel.onAction(ManageProductUiAction.OnDeleteProduct)
                                    }
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        ContentWithMessageBar(
            messageBarState = messageBarState,
            position = MessageBarPosition.TOP,
            modifier = Modifier.padding(innerPadding),
            successContainerColor = NutriSportTheme.extraColors.brandYellow,
            successContentColor = MaterialTheme.colorScheme.secondary,
            errorContainerColor = MaterialTheme.colorScheme.error,
            errorContentColor = MaterialTheme.colorScheme.onSecondary
        ) {
            AddProductScreenContent(
                modifier = Modifier,
                state = uiState.state,
                isSaving = uiState.isLoading,
                onStateChange = { newState ->
                    viewModel.onAction(ManageProductUiAction.OnStateChange(newState))
                },
                onPickImage = {
                    imagePicker.open()
                },
                onDeleteImage = {
                    viewModel.onAction(ManageProductUiAction.OnDeleteThumbnail)
                },
                onSubmit = {
                    viewModel.onAction(ManageProductUiAction.OnSubmit)
                }
            )
        }
    }
}
