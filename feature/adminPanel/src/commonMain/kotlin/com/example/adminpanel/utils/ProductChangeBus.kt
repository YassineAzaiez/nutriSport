package com.example.adminpanel.utils

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

class ProductChangeBus {
    private val channel = Channel<Unit>(Channel.CONFLATED)
    val events: Flow<Unit> = channel.receiveAsFlow()

    fun notifyChanged() {
        channel.trySend(Unit)
    }
}
