package com.aghajari.circularreveal.samples

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aghajari.circularreveal.CircularRevealAnimatedVisibility
import com.aghajari.circularreveal.CircularRevealShape

@Composable
internal fun CircularRevealAnimatedVisibilitySample() {
    var visible by remember { mutableStateOf(true) }
    Box(modifier = Modifier.clickable { visible = !visible }) {
        CircularRevealAnimatedVisibility(
            visible = visible,
        ) { // Content that needs to appear/disappear goes here:
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(Color.Red)
            )
        }
    }
}

@Composable
internal fun CircularRevealAnimatedVisibilitySampleWithShape() {
    var tapPosition by remember { mutableStateOf(Offset.Zero) }
    var visible by remember { mutableStateOf(true) }
    Box(modifier = Modifier.pointerInput(Unit) {
        detectTapGestures { offset ->
            tapPosition = offset
            visible = !visible
        }
    }) {
        CircularRevealAnimatedVisibility(
            visible = visible,
            circularRevealShape = CircularRevealShape(center = tapPosition),
        ) { // Content that needs to appear/disappear goes here:
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(Color.Red)
            )
        }
    }
}

@Composable
internal fun CircularRevealAnimatedVisibilitySampleWithVisibleState() {
    var visible by remember { mutableStateOf(true) }
    val colors = remember { listOf(Color(0xff2a9d8f), Color(0xffe9c46a), Color(0xfff4a261)) }
    Column {
        repeat(3) {
            CircularRevealAnimatedVisibility(
                visibleState =
                    remember {
                        // This sets up the initial state of the AnimatedVisibility to false to
                        // guarantee an initial enter transition. In contrast, initializing this
                        // as
                        // `MutableTransitionState(visible)` would result in no initial enter
                        // transition.
                        MutableTransitionState(initialState = false)
                    }
                        .apply {
                            // This changes the target state of the visible state. If it's different
                            // than
                            // the initial state, an enter/exit transition will be triggered.
                            targetState = visible
                        },
            ) { // Content that needs to appear/disappear goes here:
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .background(colors[it])
                )
            }
        }
    }
}

@Preview
@Composable
internal fun CircularRevealAnimatedVisibilitySampleWithVisibleStateAndShape() {
    var tapPosition by remember { mutableStateOf(Offset.Zero) }
    var visible by remember { mutableStateOf(true) }
    Box(modifier = Modifier.pointerInput(Unit) {
        detectTapGestures { offset ->
            tapPosition = offset
            visible = !visible
        }
    }) {
        CircularRevealAnimatedVisibility(
            visibleState =
                remember {
                    // This sets up the initial state of the AnimatedVisibility to false to
                    // guarantee an initial enter transition. In contrast, initializing this
                    // as
                    // `MutableTransitionState(visible)` would result in no initial enter
                    // transition.
                    MutableTransitionState(initialState = false)
                }
                    .apply {
                        // This changes the target state of the visible state. If it's different
                        // than
                        // the initial state, an enter/exit transition will be triggered.
                        targetState = visible
                    },
            circularRevealShape = CircularRevealShape(center = tapPosition),
        ) { // Content that needs to appear/disappear goes here:
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(color = Color.Red)
            )
        }
    }
}