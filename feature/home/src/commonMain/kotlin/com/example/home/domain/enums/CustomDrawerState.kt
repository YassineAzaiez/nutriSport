package com.example.home.domain.enums

enum class CustomDrawerState {
    Opened,
    Closed
}

fun CustomDrawerState.isOpened(): Boolean {
    return this == CustomDrawerState.Opened
}

fun CustomDrawerState.toggle(): CustomDrawerState {
    return if (isOpened()) CustomDrawerState.Closed
    else CustomDrawerState.Opened
}