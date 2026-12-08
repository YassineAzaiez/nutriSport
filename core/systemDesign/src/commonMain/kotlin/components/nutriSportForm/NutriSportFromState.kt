package components.nutriSportForm

import androidx.compose.runtime.Immutable

@Immutable
data class NutriSportFromState(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val city: String? = null,
    val postalCode: Int? = null,
    val address: String? = null,
    val phoneNumber: String? = null,
    val isFormValidated: Boolean = false
) {

    private val isFirstNameValid: Boolean get() = firstName.length in 3..50
    private val isLastNameValid: Boolean get() = lastName.length in 3..50
    private val isCityValid: Boolean get() = (city?.length ?: 0) in 3..50
    private val isAddressValid: Boolean get() = (address?.length ?: 0) in 3..50

    private val isPostalCodeValid: Boolean
        get() = postalCode != null && postalCode.toString().length in 3..8

    private val isPhoneNumberValid: Boolean
        get() = (phoneNumber?.length ?: 0) in 5..30

    val isValid: Boolean
        get() = isFirstNameValid && isLastNameValid && isCityValid &&
            isPostalCodeValid && isAddressValid && isPhoneNumberValid

    val showFirstNameError: Boolean get() = isFormValidated && !isFirstNameValid
    val showLastNameError: Boolean get() = isFormValidated && !isLastNameValid
    val showCityError: Boolean get() = isFormValidated && !isCityValid
    val showPostalCodeError: Boolean get() = isFormValidated && !isPostalCodeValid
    val showAddressError: Boolean get() = isFormValidated && !isAddressValid
    val showPhoneNumberError: Boolean get() = isFormValidated && !isPhoneNumberValid

    fun validate(): NutriSportFromState = copy(isFormValidated = true)
}
