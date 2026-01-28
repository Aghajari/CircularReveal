package com.aghajari.circularreveal.samples

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.aghajari.circularreveal.CircularRevealShape
import com.aghajari.circularreveal.circularRevealAnimatedVisibility

@Composable
internal fun CircularRevealModifierSample() {
    var visible by remember { mutableStateOf(true) }
    Box(modifier = Modifier.clickable { visible = !visible }) {
        AnimatedVisibility(
            visible = visible,
            modifier = Modifier.align(Alignment.Center),
            enter = fadeIn(initialAlpha = 1f),
            exit = fadeOut(targetAlpha = 1f),
        ) {
            Box(
                Modifier
                    .circularRevealAnimatedVisibility(scope = this)
                    .background(Color.Red)
                    .height(100.dp)
                    .fillMaxWidth(),
            )
        }
    }
}

@Composable
internal fun CircularRevealModifierShapeSample() {
    var tapPosition by remember { mutableStateOf(Offset.Zero) }
    var visible by remember { mutableStateOf(true) }
    Box(modifier = Modifier.pointerInput(Unit) {
        detectTapGestures { offset ->
            tapPosition = offset
            visible = !visible
        }
    }) {
        AnimatedVisibility(
            visible = visible,
            modifier = Modifier.align(Alignment.Center),
            enter = fadeIn(initialAlpha = 1f),
            exit = fadeOut(targetAlpha = 1f),
        ) {
            Box(
                Modifier
                    .circularRevealAnimatedVisibility(
                        scope = this,
                        circularRevealShape = CircularRevealShape(
                            center = tapPosition,
                        ),
                    )
                    .background(Color.Red)
                    .height(100.dp)
                    .fillMaxWidth(),
            )
        }
    }
}