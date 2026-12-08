package com.example.home.ui.home.homeState

import resource.UiText

data class SectionState<T>(
    val data: List<T> = emptyList(),
    val isLoading: Boolean = false,
    val error: UiText? = null,
)