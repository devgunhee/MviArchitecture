package com.devgunhee.mviarchitecture.ui.screen.example

import androidx.lifecycle.viewModelScope
import com.devgunhee.mviarchitecture.ui.screen.StateReducerViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

class ExampleViewModel : StateReducerViewModel<ExampleState, ExampleSideEffect>(initialState = ExampleState()) {

    // 라디오 버튼 상태 변경 서버 api
    // true : 변경 완료, false : 변경 실패
    private suspend fun requestApi(): Boolean = Random.nextBoolean()

    // State를 변경하려고 시도하는 Intent 발생,
    // 다만, 서버 api를 조회하여 해당 결과가 성공인 경우에만 상태를 변경,
    // 해당 결과가 실패인 경우에는 상태 변경하지 않고 스낵바 호출
    fun toggleRadioButton() {
        viewModelScope.launch {

            // 서버 api 호출
            val apiResult = requestApi()

            when (apiResult) {

                // api 결과 성공
                true -> {
                    reduceState {
                        copy(
                            isRadioButtonEnabled = !isRadioButtonEnabled
                        )
                    }
                }

                // api 결과 실패
                false -> {
                    sendSideEffect(ExampleSideEffect.ShowSnackbar("상태 변경 실패."))
                }
            }
        }
    }

    fun navigateToDetail() {
        viewModelScope.launch {
            sendSideEffect(ExampleSideEffect.ShowSnackbar("Detail 화면 이동 5초전 .."))
            delay(1000)

            sendSideEffect(ExampleSideEffect.ShowSnackbar("Detail 화면 이동 4초전 .."))
            delay(1000)

            sendSideEffect(ExampleSideEffect.ShowSnackbar("Detail 화면 이동 3초전 .."))
            delay(1000)

            sendSideEffect(ExampleSideEffect.ShowSnackbar("Detail 화면 이동 2초전 .."))
            delay(1000)

            sendSideEffect(ExampleSideEffect.ShowSnackbar("Detail 화면 이동 1초전 .."))
            delay(1000)

            sendSideEffect(ExampleSideEffect.NavigateToDetail)
        }
    }
}

data class ExampleState(
    val isRadioButtonEnabled: Boolean = false
)

sealed interface ExampleSideEffect {
    data object NavigateToDetail : ExampleSideEffect
    data class ShowSnackbar(val message: String) : ExampleSideEffect
}