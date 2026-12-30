package com.vutheanh.baseandroid.presentation.common

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

/**
 * Owns screen state [State] and one-shot effects [Effect] (snackbars, navigation requests),
 * matching the ViewModel/Container role in docs/contracts.md.
 * Use [Nothing] for [Effect] on screens without effects.
 */
abstract class BaseViewModel<State, Effect>(initialState: State) : ViewModel() {
    private val mutableState = MutableStateFlow(initialState)
    val uiState: StateFlow<State> = mutableState.asStateFlow()

    // A channel delivers each effect once, and buffers it until the UI is collecting.
    private val effectChannel = Channel<Effect>(Channel.BUFFERED)
    val effects: Flow<Effect> = effectChannel.receiveAsFlow()

    init {
        addCloseable { effectChannel.close() }
    }

    protected val currentState: State
        get() = mutableState.value

    protected fun setState(reduce: State.() -> State) {
        mutableState.update(reduce)
    }

    protected fun sendEffect(effect: Effect) {
        effectChannel.trySend(effect)
    }
}
