package com.devgunhee.mviarchitecture.ui.screen.example

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.roundToInt

@Composable
fun ExampleScreen(
    viewModel: ExampleViewModel = viewModel(),
    navigateToDetail: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    viewModel.collectSideEffect { sideEffect ->
        when (sideEffect) {
            is ExampleSideEffect.NavigateToDetail -> {
                navigateToDetail()
            }

            is ExampleSideEffect.ShowSnackbar -> {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(sideEffect.message)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        content = { paddingValues ->
            ExampleScreen(
                modifier = Modifier.padding(paddingValues),
                isRadioButtonEnabled = state.isRadioButtonEnabled,
                onToggleRadioButton = viewModel::toggleRadioButton,
                navigateDetail = viewModel::navigateToDetail
            )
        }
    )
}

@Composable
private fun ExampleScreen(
    modifier: Modifier = Modifier,
    isRadioButtonEnabled: Boolean,
    onToggleRadioButton: () -> Unit,
    navigateDetail: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = Color.White)
    ) {
        RadioButton(
            modifier = Modifier.padding(20.dp),
            isRadioButtonEnabled = isRadioButtonEnabled,
            onToggleRadioButton = onToggleRadioButton
        )

        NavigationButton(
            modifier = Modifier.padding(horizontal = 20.dp),
            navigateDetail = navigateDetail
        )
    }
}

@Composable
private fun RadioButton(
    modifier: Modifier = Modifier,
    isRadioButtonEnabled: Boolean,
    onToggleRadioButton: () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text = "라디오 버튼 상태 변경 api 호출"
        )

        Spacer(modifier = Modifier.width(16.dp))

        ToggleButton(
            isChecked = isRadioButtonEnabled,
            onCheckedChanged = { onToggleRadioButton() }
        )
    }
}

@Composable
private fun NavigationButton(
    modifier: Modifier = Modifier,
    navigateDetail: () -> Unit,
) {
    Row(
        modifier = modifier
            .background(color = Color.LightGray, shape = RoundedCornerShape(size = 8.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .height(24.dp)
            .clickable(interactionSource = null, indication = null, onClick = navigateDetail),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text = "5초후 Detail 화면으로 이동 버튼",
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ToggleButton(
    isChecked: Boolean,
    onCheckedChanged: (Boolean) -> Unit,
    width: Dp = 44.dp,
    height: Dp = 24.dp,
    padding: Dp = 2.dp,
    durationMillis: Int = 200
) {
    val density = LocalDensity.current
    val minBound = with(density) { 0.dp.toPx() }
    val maxBound = with(density) { width.toPx() - height.toPx() }

    val state by animateFloatAsState(
        targetValue = if (isChecked) maxBound else minBound,
        animationSpec = tween(durationMillis = durationMillis, easing = FastOutSlowInEasing),
    )

    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .background(
                color = if (isChecked) Color.Gray else Color.LightGray,
                shape = RoundedCornerShape(size = 15.dp),
            )
            .padding(padding)
            .clickable(interactionSource = null, indication = null) { onCheckedChanged(!isChecked) }
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(state.roundToInt(), 0) }
                .size(height - padding * 2)
                .background(
                    color = Color.White,
                    shape = CircleShape
                )

        )
    }
}

@Preview
@Composable
fun ExampleScreenPreview() {
    ExampleScreen(
        isRadioButtonEnabled = true,
        onToggleRadioButton = {},
        navigateDetail = {}
    )
}