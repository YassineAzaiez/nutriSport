package components.nutriSportForm

import enums.Countries
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import components.AlertTextField
import components.CustomTextField

@Composable
fun ProfileForm(
    modifier: Modifier = Modifier,
    data: NutriSportFromState,
    onDataChange: (NutriSportFromState) -> Unit,
    country: Countries,
    onCountrySelect: () -> Unit,
) {


    Column(
        modifier = modifier
            .verticalScroll(state = rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CustomTextField(
            modifier = Modifier.fillMaxWidth(),
            value = data.firstName,
            onValueChange = { onDataChange(data.copy(firstName = it)) },
            placeholder = "First Name",
            error = data.showFirstNameError
        )
        CustomTextField(
            modifier = Modifier.fillMaxWidth(),
            value = data.lastName,
            onValueChange = { onDataChange(data.copy(lastName = it)) },
            placeholder = "Last Name",
            error = data.showLastNameError
        )
        CustomTextField(
            modifier = Modifier.fillMaxWidth(),
            value = data.email,
            onValueChange = {},
            placeholder = "Email",
            enabled = false
        )
        CustomTextField(
            modifier = Modifier.fillMaxWidth(),
            value = data.city ?: "",
            onValueChange = { onDataChange(data.copy(city = it)) },
            placeholder = "City",
            error = data.showCityError
        )
        CustomTextField(
            modifier = Modifier.fillMaxWidth(),
            value = data.postalCode?.toString() ?: "",
            onValueChange = { onDataChange(data.copy(postalCode = it.toIntOrNull())) },
            placeholder = "Postal Code",
            error = data.showPostalCodeError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        CustomTextField(
            modifier = Modifier.fillMaxWidth(),
            value = data.address ?: "",
            onValueChange = { onDataChange(data.copy(address = it)) },
            placeholder = "Address",
            error = data.showAddressError
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AlertTextField(
                text = "+${country.dialCode}",
                icon = country.flag,
                onClick = onCountrySelect
            )
            Spacer(modifier = Modifier.width(12.dp))
            CustomTextField(
                value = data.phoneNumber ?: "",
                onValueChange = { onDataChange(data.copy(phoneNumber = it)) },
                placeholder = "Phone Number",
                error = data.showPhoneNumberError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                )
            )
        }
    }
}