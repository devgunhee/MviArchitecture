package com.devgunhee.mviarchitecture.ui.screen

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.runningFold
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


/**
 * State Reduce 및 SideEffect 관리 기능을 포함한 ViewModel
 *
 * Example usage:
 * ```
 *
 * // State
 * data class CounterState(
 *     val count: Int = 0
 * )
 *
 * // SideEffect
 * sealed interface SideEffect {
 *     data class ShowSnackbar(val message: String) : SideEffect
 * }
 *
 * // ViewModel
 * class CounterViewModel(
 *     val repository: Repository
 * ) : StateReducerViewModel<CounterState, SideEffect>(initialState = CounterState()) {
 *
 *     // State를 변경하려고 시도하는 Intent 발생
 *     fun increment() {
 *         viewModelScope.launch {
 *
 *             // suspend 발생하는 로직은 reduceState 스코프 범위 밖에 선언.
 *             val result = repository.incrementValue()
 *
 *             // State 변경
 *             reduceState {
 *                 copy(
 *                     count = count + result
 *                 )
 *             }
 *         }
 *     }
 * }
 *
 * // Compose
 * @Composable
 * fun CounterScreen(
 *     viewModel: CounterViewModel = viewModel()
 * ) {
 *     val state by viewModel.state.collectAsState()
 *
 *     // render UI (with state)..
 *
 *     viewModel.collectSideEffect { sideEffect ->
 *         when (sideEffect) {
 *             is SideEffect.ShowSnackbar -> {
 *                 // consume SideEffect ..
 *             }
 *         }
 *     }
 * }
 *
 * ```
 *
 */

abstract class StateReducerViewModel<State, SideEffect>(
    initialState: State,
    stateSharingStarted: SharingStarted = SharingStarted.Eagerly
) : ViewModel() {

    open val isDebug = true

    private val reduceChannel = Channel<State.() -> State>()

    private val _sideEffectChannel = Channel<SideEffect>(
        capacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
        onUndeliveredElement = {
            if (isDebug) Log.d("StateReducer", "onUndeliveredElement $it")
        }
    )

    private val sideEffectFlow = _sideEffectChannel.receiveAsFlow()

    protected suspend fun sendSideEffect(sideEffect: SideEffect) {
        _sideEffectChannel.send(sideEffect)
    }

    protected suspend fun reduceState(reduce: State.() -> State) {
        reduceChannel.send(reduce)
    }

    val state: StateFlow<State> = reduceChannel.receiveAsFlow()
        .runningFold(initialState, ::reduce)
        .onEach { if (isDebug) Log.d("StateReducer", "state > $it") }
        .stateIn(viewModelScope, stateSharingStarted, initialState)

    private fun reduce(currentState: State, reduce: State.() -> State) = currentState.reduce()

    @SuppressLint("ComposableNaming")
    @Composable
    fun collectSideEffect(
        lifecycleState: Lifecycle.State = Lifecycle.State.STARTED,
        consumeSideEffect: (suspend (sideEffect: SideEffect) -> Unit)
    ) {
        val sideEffectFlow = sideEffectFlow
        val lifecycleOwner = LocalLifecycleOwner.current

        val sideEffectConsumer by rememberUpdatedState(consumeSideEffect)

        LaunchedEffect(sideEffectFlow, lifecycleOwner) {
            lifecycleOwner.lifecycle.repeatOnLifecycle(lifecycleState) {
                sideEffectFlow.collect {
                    launch {
                        if (isDebug) Log.d("StateReducer", "consumeSideEffect $it")
                        sideEffectConsumer(it)
                    }
                }
            }
        }
    }
}