package com.example.data.helpers.fireBaseService

enum class FirestoreExceptionCode {
    NOT_FOUND,
    PERMISSION_DENIED,
    UNAVAILABLE,
    UNKNOWN
}

class FirestoreApiException(
    message: String,
    val devDetails: String? = null,
    val dataDetails: String? = null,
    val kFireStoreKey: String? = null,
    val code: FirestoreExceptionCode = FirestoreExceptionCode.UNKNOWN,
    cause: Throwable? = null,
) : Exception(
    buildString {
        append(message)
        kFireStoreKey?.let { append(" [collection: $it]") }
        dataDetails?.let { append(" [data: $it]") }
        devDetails?.let { append(" [cause: $it]") }
    },
    cause,
)
