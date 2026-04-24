package club.knifelf.bluetooth.debuger.ui.mvi

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Abstract base ViewModel that implements the MVI (Model-View-Intent) pattern.
 * This class provides a template for handling intents, managing state, and emitting effects.
 *
 * @param S The type of state this ViewModel manages
 * @param E The type of effects this ViewModel can emit
 */
abstract class MviViewModel<S, E> : ViewModel() {
    
    // StateFlow for managing mutable state
    private val _state = MutableStateFlow<S>(initialState())
    
    /**
     * Public read-only state flow that observers can collect from.
     */
    val state: StateFlow<S> = _state.asStateFlow()
    
    // SharedFlow for one-time effects
    private val _effect = MutableSharedFlow<E>()
    
    /**
     * Public read-only effect flow that observers can collect from.
     */
    val effect: SharedFlow<E> = _effect.asSharedFlow()
    
    /**
     * Current state value. Subclasses can read the current state synchronously.
     */
    protected val currentState: S
        get() = _state.value
    
    /**
     * Subclasses must implement this to provide the initial state.
     */
    abstract fun initialState(): S
    
    /**
     * Main method for handling intents. Subclasses should override this
     * to implement their specific intent handling logic.
     */
    abstract suspend fun handleIntent(intent: Intent)
    
    /**
     * Update the state. This is the primary way for subclasses to emit new states.
     *
     * @param newState The new state to emit
     */
    protected fun setState(newState: S) {
        _state.value = newState
    }
    
    /**
     * Update the state based on the current state.
     * Useful for incremental state updates.
     *
     * @param reducer A function that takes the current state and returns a new state
     */
    protected fun updateState(reducer: (S) -> S) {
        _state.value = reducer(currentState)
    }
    
    /**
     * Emit a side effect that should be handled by the UI layer.
     *
     * @param effect The effect to emit
     */
    protected suspend fun emitEffect(effect: E) {
        _effect.emit(effect)
    }
    
    /**
     * Public method for the UI to dispatch intents to this ViewModel.
     * Should be called by the UI layer when a user action occurs.
     *
     * @param intent The intent to process
     */
    open suspend fun processIntent(intent: Intent) {
        handleIntent(intent)
    }
}
