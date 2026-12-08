package com.example.home.domain.enums

enum class CustomDrawerState {
    Opened,
    Closed
}

fun CustomDrawerState.isOpened(): Boolean = this == CustomDrawerState.Opened

fun CustomDrawerState.toggle(): CustomDrawerState = if (isOpened()) {
    CustomDrawerState.Closed
} else {
    CustomDrawerState.Opened
}
