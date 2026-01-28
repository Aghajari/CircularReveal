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

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * A container that animates between different content states with a circular reveal effect.
 *
 * This composable is similar to [AnimatedContent] but adds a circular reveal animation when
 * transitioning between different states.
 *
 * The circular reveal can be configured separately for entering and exiting content:
 * - [enterCircularRevealShape] defines the reveal animation for the new content
 * - [exitCircularRevealShape] defines the reveal animation for the old content (optional)
 *
 * @param S The type of the state that is being animated.
 * @param targetState The target state for the content. When this changes, the content will
 * animate from the current state to the new target state.
 * @param modifier The modifier to be applied to the container.
 * @param enterCircularRevealShape The [CircularRevealShape] for the entering content. This defines
 * how the new content reveals itself. Defaults to a centered circular reveal.
 * @param enterAnimationSpec The animation specification for the entering circular reveal.
 * Defaults to [tween].
 * @param exitCircularRevealShape The [CircularRevealShape] for the exiting content. If null,
 * the exiting content will not be clipped (uses [CircularRevealShape.FILL]). This is useful
 * when you only want the entering content to have a reveal effect.
 * @param exitAnimationSpec The animation specification for the exiting circular reveal.
 * Defaults to [enterAnimationSpec].
 * @param contentAlignment The alignment of the content within the container.
 * @param contentKey A function to determine the key for each state. This is used to identify
 * when the state has changed and a new animation should start.
 * @param transitionSpec The transition specification for the content change. Defaults to
 * [fadeIn] and [fadeOut] with alpha = 1f to avoid additional fade effects beyond the circular reveal.
 * @param label A label for the animation used in debugging and tooling.
 * @param content The content to display for each state. This lambda receives the current state
 * as a parameter.
 *
 * @sample com.aghajari.circularreveal.samples.CircularRevealAnimatedContentSample
 *
 * @see AnimatedContent
 * @see CircularRevealShape
 * @see CircularRevealAnimatedContentSystemUi
 */
@Composable
fun <S> CircularRevealAnimatedContent(
    targetState: S,
    modifier: Modifier = Modifier,
    enterCircularRevealShape: CircularRevealShape = remember { CircularRevealShape() },
    enterAnimationSpec: FiniteAnimationSpec<Float> = tween(),
    exitCircularRevealShape: CircularRevealShape? = null,
    exitAnimationSpec: FiniteAnimationSpec<Float> = enterAnimationSpec,
    contentAlignment: Alignment = Alignment.TopStart,
    contentKey: (targetState: S) -> Any? = { it },
    transitionSpec: AnimatedContentTransitionScope<S>.() -> ContentTransform = {
        fadeIn(initialAlpha = 1f).togetherWith(fadeOut(targetAlpha = 1f))
    },
    label: String = "CircularRevealAnimatedContent",
    content: @Composable AnimatedContentScope.(targetState: S) -> Unit,
) {
    AnimatedContent(
        targetState = targetState,
        modifier = modifier,
        transitionSpec = transitionSpec,
        contentAlignment = contentAlignment,
        label = label,
        contentKey = contentKey,
    ) { state ->
        Box(
            modifier = Modifier.circularRevealAnimatedVisibility(
                scope = this,
                animationSpec = exitAnimationSpec,
                circularRevealShape = if (state == targetState) {
                    enterCircularRevealShape
                } else {
                    exitCircularRevealShape
                } ?: CircularRevealShape.FILL,
            )
        ) {
            content.invoke(this@AnimatedContent, state)
        }
    }
}