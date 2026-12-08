package com.example.data.helpers

import com.example.data.helpers.fireBaseService.FirestoreApiException

sealed class ApiResult<out R> {

    data class Success<out T>(val data: T) : ApiResult<T>()

    sealed class Error : ApiResult<Nothing>() {

        data class FirestoreError(val exception: FirestoreApiException) : Error()
        data object Unknown : Error()
        data object Timeout : Error()
    }
}
