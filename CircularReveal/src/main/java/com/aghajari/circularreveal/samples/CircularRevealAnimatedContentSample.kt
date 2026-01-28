package com.aghajari.circularreveal.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aghajari.circularreveal.CircularRevealAnimatedContent
import com.aghajari.circularreveal.CircularRevealAnimatedContentSystemUi
import com.aghajari.circularreveal.CircularRevealShape
import kotlin.random.Random

@Preview
@Composable
internal fun CircularRevealAnimatedContentSample() {
    var color by remember { mutableStateOf(Color.Red) }
    var tapPosition by remember { mutableStateOf(Offset.Zero) }
    Box(modifier = Modifier.pointerInput(Unit) {
        detectTapGestures { offset ->
            tapPosition = offset
            color = Color(
                Random.nextFloat(),
                Random.nextFloat(),
                Random.nextFloat(),
            )
        }
    }) {
        CircularRevealAnimatedContent(
            targetState = color,
            enterCircularRevealShape = CircularRevealShape(center = tapPosition),
            exitCircularRevealShape = null,
        ) { color ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(color)
            )
        }
    }
}

@Preview
@Composable
internal fun CircularRevealAnimatedContentSampleTheme() {
    var darkState by remember { mutableStateOf(false) }
    var tapPosition by remember { mutableStateOf(Offset.Zero) }
    CircularRevealAnimatedContentSystemUi(
        targetState = darkState,
        enterCircularRevealShape = CircularRevealShape(center = tapPosition),
        exitCircularRevealShape = null,
        isAppearanceLightStatusBars = { isDarkTheme -> isDarkTheme.not() },
        isAppearanceLightNavigationBars = { isDarkTheme -> isDarkTheme.not() },
    ) { isDarkTheme ->
        Box(modifier = Modifier.pointerInput(Unit) {
            detectTapGestures { offset ->
                if (transition.isRunning.not()) {
                    tapPosition = offset
                    darkState = darkState.not()
                }
            }
        }) {
            MaterialTheme(
                colorScheme = if (isDarkTheme) {
                    darkColorScheme()
                } else {
                    lightColorScheme()
                },
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Hello World",
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
        }
    }
}