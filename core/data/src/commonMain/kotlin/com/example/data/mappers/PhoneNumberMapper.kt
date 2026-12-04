package com.example.data.mappers

import com.example.domain.entities.PhoneNumberEntity
import com.example.data.models.PhoneNumberModel

fun PhoneNumberModel.toEntity(): PhoneNumberEntity {
    return PhoneNumberEntity(
        dialCode = dialCode,
        number = number
    )
}

fun PhoneNumberEntity.toModel(): PhoneNumberModel? {
    return if (dialCode == 0 && number.isEmpty()) null else PhoneNumberModel(
        dialCode = dialCode,
        number = number
    )
}
