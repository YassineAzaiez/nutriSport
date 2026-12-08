package com.example.data.mappers

import com.example.data.models.PhoneNumberModel
import com.example.domain.entities.PhoneNumberEntity

fun PhoneNumberModel.toEntity(): PhoneNumberEntity = PhoneNumberEntity(
    dialCode = dialCode,
    number = number
)

fun PhoneNumberEntity.toModel(): PhoneNumberModel? = if (dialCode == 0 && number.isEmpty()) {
    null
} else {
    PhoneNumberModel(
        dialCode = dialCode,
        number = number
    )
}
