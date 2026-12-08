package com.example.auth.ui

import com.example.domain.entities.AuthUser
import com.mmk.kmpauth.core.auth.KMPAuthUser

// The sign-in button is a UI component, so its user type is converted here, at the edge.
internal fun KMPAuthUser.toAuthUser(): AuthUser =
    AuthUser(uid = uid, displayName = displayName, email = email)
