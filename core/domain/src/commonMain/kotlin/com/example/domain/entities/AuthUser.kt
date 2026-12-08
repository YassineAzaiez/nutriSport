package com.example.domain.entities

/** The account returned by a sign-in provider, before a customer record exists. */
data class AuthUser(
    val uid: String,
    val displayName: String? = null,
    val email: String? = null,
)
