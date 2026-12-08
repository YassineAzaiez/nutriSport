package com.example.cart.ui.checkout

import ContentWithMessageBar
import MessageBarPosition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import components.NutriSportTopAppBar
import components.nutriSportDialogs.CountryPickerDialog
import components.nutriSportForm.ProfileForm
import kotlinx.coroutines.flow.collectLatest
import nutrisport.core.systemdesign.generated.resources.Res
import nutrisport.core.systemdesign.generated.resources.checkout_title
import nutrisport.core.systemdesign.generated.resources.pay_on_delivery
import nutrisport.core.systemdesign.generated.resources.pay_with_paypal
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import rememberMessageBarState
import resource.Resource
import theme.NutriSportTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    viewModel: CheckoutViewModel,
    onGoBack: () -> Unit,
    modifier: Modifier = Modifier,
    onOrderSuccess: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val messageBarState = rememberMessageBarState()
    val currentOnOrderSuccess by rememberUpdatedState(onOrderSuccess)

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is CheckoutUiEvent.ShowSuccess -> {
                    messageBarState.addSuccess(event.message.asString())
                }

                is CheckoutUiEvent.ShowError -> {
                    messageBarState.addError(event.message.asString())
                }

                is CheckoutUiEvent.OrderPlaced -> {
                    currentOnOrderSuccess()
                }
            }
        }
    }

    ContentWithMessageBar(
        messageBarState = messageBarState,
        position = MessageBarPosition.TOP,
        modifier = modifier,
        successContainerColor = NutriSportTheme.extraColors.brandYellow,
        successContentColor = MaterialTheme.colorScheme.secondary,
        errorContainerColor = MaterialTheme.colorScheme.error,
        errorContentColor = MaterialTheme.colorScheme.onSecondary
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.surface,
            topBar = {
                NutriSportTopAppBar(
                    title = stringResource(Res.string.checkout_title).uppercase(),
                    onGoBack = onGoBack,
                    actions = {
                        Text(
                            text = "$${formatPrice(state.totalPrice)}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(end = 16.dp)
                        )
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                ProfileForm(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    data = state.formState,
                    onDataChange = viewModel::onFormChange,
                    country = state.selectedCountry,
                    onCountrySelect = { viewModel.onCountryPickerToggle(true) }
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Pay with PayPal
                    Button(
                        onClick = viewModel::onPayWithPayPal,
                        enabled = state.formState.isValid && !state.isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NutriSportTheme.extraColors.brandYellow,
                            contentColor = Color.Black,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(Resource.Image.PaypalLogo),
                                contentDescription = "PayPal",
                                modifier = Modifier.size(20.dp),
                                tint = Color.Unspecified
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(Res.string.pay_with_paypal),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Pay on Delivery
                    Button(
                        onClick = viewModel::onPayOnDelivery,
                        enabled = state.formState.isValid && !state.isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(Resource.Icon.ShoppingCart),
                                contentDescription = "Pay on Delivery",
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(Res.string.pay_on_delivery),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (state.isCountryPickerOpen) {
                CountryPickerDialog(
                    country = state.selectedCountry,
                    onDismiss = { viewModel.onCountryPickerToggle(false) },
                    onConfirmClick = viewModel::onCountrySelect
                )
            }
        }
    }
}

private fun formatPrice(price: Double): String {
    val integerPart = price.toLong()
    val decimalPart = ((price - integerPart) * 100).toLong()
    val decimalStr = if (decimalPart < 10) "0$decimalPart" else decimalPart.toString()
    return if (decimalPart == 0L) "$integerPart.0" else "$integerPart.$decimalStr"
}
