package com.example.data.mappers

import com.example.data.helpers.ApiResult
import com.example.data.helpers.fireBaseService.FirestoreApiException
import com.example.data.helpers.fireBaseService.FirestoreExceptionCode
import com.example.domain.Result
import kotlinx.coroutines.TimeoutCancellationException

fun Throwable.toDomainError(): Result.Error = when (this) {
    is TimeoutCancellationException -> Result.Error.Timeout
    is FirestoreApiException -> when (code) {
        FirestoreExceptionCode.NOT_FOUND -> Result.Error.NotFound
        FirestoreExceptionCode.PERMISSION_DENIED -> Result.Error.PermissionDenied
        FirestoreExceptionCode.UNAVAILABLE -> Result.Error.Network
        else -> Result.Error.Unknown(message)
    }
    else -> Result.Error.Unknown(message)
}

fun <T> ApiResult<T>.toDomainResult(): Result<T> {
    return when (this) {
        is ApiResult.Success -> Result.Success(data)
        is ApiResult.Error.FirestoreError -> exception.toDomainError()
        is ApiResult.Error.Timeout -> Result.Error.Timeout
        is ApiResult.Error.Unknown -> Result.Error.Unknown()
    }
}
