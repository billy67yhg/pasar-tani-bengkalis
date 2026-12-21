package com.example.pasartani.core.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * Base ViewModel MVI (Model-View-Intent) Architecture:
 * - UiState: State immutability via StateFlow
 * - UiEvent: Aksi / Intent yang dipicu oleh UI (User Interaction)
 * - UiEffect: One-shot side-effects (Navigation, Toast, Snackbar)
 */
abstract class BaseViewModel<State, Event, Effect>(initialState: State) : ViewModel() {

    private val _uiState = MutableStateFlow(initialState)
    val uiState: StateFlow<State> = _uiState.asStateFlow()

    private val _uiEffect = Channel<Effect>(Channel.BUFFERED)
    val uiEffect = _uiEffect.receiveAsFlow()

    protected val currentState: State
        get() = _uiState.value

    abstract fun onEvent(event: Event)

    protected fun setState(reducer: State.() -> State) {
        _uiState.value = currentState.reducer()
    }

    protected fun sendEffect(effect: Effect) {
        viewModelScope.launch {
            _uiEffect.send(effect)
        }
    }
}
