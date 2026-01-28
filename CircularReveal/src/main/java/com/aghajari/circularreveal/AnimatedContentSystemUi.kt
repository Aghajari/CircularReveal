/*
 * Copyright 2026 Amir Hossein Aghajari
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.aghajari.circularreveal

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowInsetsControllerCompat

/**
 * A container that animates between different content states with a circular reveal effect
 * and automatically updates the system UI (status bar and navigation bar) appearance.
 *
 * This composable extends [CircularRevealAnimatedContent] with system UI management.
 * It intelligently updates the status bar and navigation bar appearance (light/dark) based on
 * which content is visible during the circular reveal animation. This is particularly useful
 * for theme switching, where you can create a circular reveal effect that expands from a specific
 * point (like a theme toggle button) to reveal the new theme.
 *
 * @param S The type of the state that is being animated.
 * @param targetState The target state for the content.
 * @param modifier The modifier to be applied to the container.
 * @param enterCircularRevealShape The [CircularRevealShape] for the entering content.
 * @param enterAnimationSpec The animation specification for the entering circular reveal.
 * @param exitCircularRevealShape The [CircularRevealShape] for the exiting content.
 * @param exitAnimationSpec The animation specification for the exiting circular reveal.
 * @param contentAlignment The alignment of the content within the container.
 * @param contentKey A function to determine the key for each state.
 * @param isAppearanceLightStatusBars Function to determine if status bars should be light for a state.
 * @param isAppearanceLightNavigationBars Function to determine if navigation bars should be light.
 * @param statusBarVisibilityThreshold Threshold for status bar appearance change.
 * @param navigationBarVisibilityThreshold Threshold for navigation bar appearance change.
 * @param transitionSpec The transition specification for the content change.
 * @param label A label for the animation used in debugging.
 * @param content The content to display for each state.
 *
 * @sample com.aghajari.circularreveal.samples.CircularRevealAnimatedContentSampleTheme
 *
 * @see CircularRevealAnimatedContent
 */
@Composable
fun <S> CircularRevealAnimatedContentSystemUi(
    targetState: S,
    modifier: Modifier = Modifier,
    enterCircularRevealShape: CircularRevealShape = remember { CircularRevealShape() },
    enterAnimationSpec: FiniteAnimationSpec<Float> = tween(),
    exitCircularRevealShape: CircularRevealShape? = null,
    exitAnimationSpec: FiniteAnimationSpec<Float> = enterAnimationSpec,
    contentAlignment: Alignment = Alignment.TopStart,
    contentKey: (targetState: S) -> Any? = { it },
    isAppearanceLightStatusBars: ((targetState: S) -> Boolean)? = null,
    isAppearanceLightNavigationBars: ((targetState: S) -> Boolean)? = isAppearanceLightStatusBars,
    statusBarVisibilityThreshold: Dp = 56.dp,
    navigationBarVisibilityThreshold: Dp = 56.dp,
    transitionSpec: AnimatedContentTransitionScope<S>.() -> ContentTransform = {
        fadeIn(initialAlpha = 1f).togetherWith(fadeOut(targetAlpha = 1f))
    },
    label: String = "CircularRevealAnimatedContentSystemUi",
    content: @Composable AnimatedContentScope.(targetState: S) -> Unit,
) {
    val window = LocalActivity.current?.window
    val controller = remember(window) {
        if (window != null) {
            WindowInsetsControllerCompat(window, window.decorView)
        } else {
            null
        }
    }
    var isLightStatusBars by remember { mutableStateOf<Boolean?>(null) }
    var isLightNavigationBars by remember { mutableStateOf<Boolean?>(null) }
    val prevState = remember { mutableStateOf(targetState) }
    val insets = WindowInsets.systemBars
    val density = LocalDensity.current

    LaunchedEffect(isLightStatusBars, controller) {
        isLightStatusBars?.let { controller?.isAppearanceLightStatusBars = it }
    }
    LaunchedEffect(isLightNavigationBars, controller, targetState) {
        isLightNavigationBars?.let { controller?.isAppearanceLightNavigationBars = it }
    }
    LaunchedEffect(enterCircularRevealShape.bounds, enterCircularRevealShape.size) {
        enterCircularRevealShape.size?.let { size ->
            with(density) {
                val rect = enterCircularRevealShape.bounds
                if (isAppearanceLightStatusBars != null) {
                    val touchesStatusBar = rect.top <= (insets.getTop(this) +
                            statusBarVisibilityThreshold.toPx())
                    isLightStatusBars = isAppearanceLightStatusBars(
                        if (touchesStatusBar) targetState else prevState.value,
                    )
                }
                if (isAppearanceLightNavigationBars != null) {
                    val touchesNavigationBar = rect.bottom >= (size.height -
                            insets.getBottom(this) +
                            navigationBarVisibilityThreshold.toPx())
                    isLightNavigationBars = isAppearanceLightNavigationBars(
                        if (touchesNavigationBar) targetState else prevState.value,
                    )
                }
            }
        }
    }

    CircularRevealAnimatedContent(
        modifier = modifier,
        targetState = targetState,
        enterCircularRevealShape = enterCircularRevealShape,
        enterAnimationSpec = enterAnimationSpec,
        exitCircularRevealShape = exitCircularRevealShape,
        exitAnimationSpec = exitAnimationSpec,
        label = label,
        contentAlignment = contentAlignment,
        contentKey = contentKey,
        transitionSpec = transitionSpec,
    ) { state ->
        if (transition.isRunning.not() &&
            transition.currentState == transition.targetState
        ) {
            prevState.value = targetState
        }

        content(state)
    }
}