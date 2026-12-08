package components.nutriSportDialogs

import enums.Countries
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Stable
class CountryPickerState(
    initialCountry: Countries,
    private val allCountries: List<Countries> = Countries.entries.toList()
) {
    var searchQuery by mutableStateOf("")
        private set

    var selectedCountry by mutableStateOf(initialCountry)
        private set

    val filteredCountries by derivedStateOf {
        if (searchQuery.isBlank()) {
            allCountries
        } else {
            allCountries.filterByCountry(searchQuery)
        }
    }

    fun updateSearchQuery(query: String) {
        searchQuery = query
    }

    fun selectCountry(country: Countries) {
        selectedCountry = country
    }
}

@Composable
fun rememberCountryPickerState(
    initialCountry: Countries
): CountryPickerState {
    return remember(initialCountry) {
        CountryPickerState(initialCountry)
    }
}

fun List<Countries>.filterByCountry(query: String): List<Countries> {
    val cleanQuery = query.trim().lowercase().removePrefix("+")
    return filter { country ->
        country.name.lowercase().contains(cleanQuery) ||
                country.dialCode.toString().contains(cleanQuery)
    }
}