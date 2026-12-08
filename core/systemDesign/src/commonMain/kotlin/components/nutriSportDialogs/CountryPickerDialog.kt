package components.nutriSportDialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import components.CustomTextField
import components.ErrorCard
import enums.Countries
import nutrisport.core.systemdesign.generated.resources.Res
import nutrisport.core.systemdesign.generated.resources.cancel_text
import nutrisport.core.systemdesign.generated.resources.confirm_text
import nutrisport.core.systemdesign.generated.resources.dial_code_not_found_text
import nutrisport.core.systemdesign.generated.resources.select_country_text
import org.jetbrains.compose.resources.stringResource
import theme.FontSize

@Composable
fun CountryPickerDialog(
    country: Countries,
    onDismiss: () -> Unit,
    onConfirmClick: (Countries) -> Unit,
    state: CountryPickerState = rememberCountryPickerState(initialCountry = country)
) {
    AlertDialog(
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = stringResource(Res.string.select_country_text),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .height(300.dp)
                    .fillMaxWidth()
            ) {
                CustomTextField(
                    value = state.searchQuery,
                    onValueChange = { query ->
                        state.updateSearchQuery(query)
                    },
                    placeholder = "Dial Code"
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (state.filteredCountries.isNotEmpty()) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(
                            items = state.filteredCountries,
                            key = { it.ordinal }
                        ) { country ->
                            CountryPickerContent(
                                country = country,
                                isSelected = state.selectedCountry == country,
                                onSelect = { state.selectCountry(country) }
                            )
                        }
                    }
                } else {
                    ErrorCard(
                        modifier = Modifier.fillMaxSize(),
                        message = stringResource(Res.string.dial_code_not_found_text)
                    )
                }
            }
        },
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { onConfirmClick(state.selectedCountry) },
                colors = ButtonDefaults.textButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = stringResource(Res.string.confirm_text),
                    fontSize = FontSize.REGULAR,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                )
            ) {
                Text(
                    text = stringResource(Res.string.cancel_text),
                    fontSize = FontSize.REGULAR,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    )
}
