package com.example.cart.ui

import resource.UiText

sealed interface CartEvent {
    data class ShowError(val message: UiText) : CartEvent
}
