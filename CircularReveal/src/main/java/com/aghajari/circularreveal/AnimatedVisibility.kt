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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A container that animates the appearance and disappearance of its content with a circular reveal effect.
 *
 * This composable combines [AnimatedVisibility] with a circular reveal animation, similar to
 * [android.view.ViewAnimationUtils.createCircularReveal] but for Jetpack Compose. The content
 * is clipped to a circular shape that expands when appearing and contracts when disappearing.
 *
 * The circular reveal animation can be combined with other enter/exit transitions like [fadeIn]
 * and [fadeOut] for a more polished effect.
 *
 * @param visible Whether the content should be visible.
 * @param modifier The modifier to be applied to the container.
 * @param x The x-coordinate of the circle's center in [Dp]. If [Dp.Unspecified], the center of the
 * content will be used.
 * @param y The y-coordinate of the circle's center in [Dp]. If [Dp.Unspecified], the center of the
 * content will be used.
 * @param startRadius The initial radius of the circle in [Dp]. Defaults to 0.dp, creating a reveal
 * effect from a point.
 * @param endRadius The final radius of the circle in [Dp]. Defaults to [Dp.Infinity], which expands
 * to cover the entire content.
 * @param animationSpec The animation specification for the circular reveal. Defaults to [spring].
 * @param enter The [EnterTransition] to use when the content appears. Defaults to [fadeIn] with
 * initialAlpha = 1f to avoid additional fade effects.
 * @param exit The [ExitTransition] to use when the content disappears. Defaults to [fadeOut] with
 * targetAlpha = 1f to avoid additional fade effects.
 * @param label A label for the animation used in debugging and tooling.
 * @param content The content to show or hide with the circular reveal animation.
 *
 * @sample com.aghajari.circularreveal.samples.CircularRevealAnimatedVisibilitySample
 *
 * @see AnimatedVisibility
 * @see CircularRevealShape
 */
@Composable
fun CircularRevealAnimatedVisibility(
    visible: Boolean,
    modifier: Modifier = Modifier,
    x: Dp = Dp.Unspecified,
    y: Dp = Dp.Unspecified,
    startRadius: Dp = 0.dp,
    endRadius: Dp = Dp.Infinity,
    animationSpec: FiniteAnimationSpec<Float> = spring(),
    enter: EnterTransition = fadeIn(initialAlpha = 1f),
    exit: ExitTransition = fadeOut(targetAlpha = 1f),
    label: String = "CircularRevealAnimatedVisibility",
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = enter,
        exit = exit,
        label = label,
    ) {
        Box(
            modifier = Modifier.circularRevealAnimatedVisibility(
                scope = this,
                x = x,
                y = y,
                startRadius = startRadius,
                endRadius = endRadius,
                animationSpec = animationSpec,
            )
        ) {
            content.invoke(this@AnimatedVisibility)
        }
    }
}

/**
 * A container that animates the appearance and disappearance of its content with a circular reveal effect
 * using a pre-configured [CircularRevealShape].
 *
 * This overload allows you to provide a custom [CircularRevealShape] instance, which is useful
 * when you need to share the same shape configuration across multiple composables or when you
 * need to access the shape's properties (such as [CircularRevealShape.bounds]).
 *
 * @param visible Whether the content should be visible.
 * @param circularRevealShape The [CircularRevealShape] that defines the circular clipping behavior.
 * @param modifier The modifier to be applied to the container.
 * @param animationSpec The animation specification for the circular reveal. Defaults to [spring].
 * @param enter The [EnterTransition] to use when the content appears. Defaults to [fadeIn] with
 * initialAlpha = 1f to avoid additional fade effects.
 * @param exit The [ExitTransition] to use when the content disappears. Defaults to [fadeOut] with
 * targetAlpha = 1f to avoid additional fade effects.
 * @param label A label for the animation used in debugging and tooling.
 * @param content The content to show or hide with the circular reveal animation.
 *
 * @sample com.aghajari.circularreveal.samples.CircularRevealAnimatedVisibilitySampleWithShape
 *
 * @see AnimatedVisibility
 * @see CircularRevealShape
 */
@Composable
fun CircularRevealAnimatedVisibility(
    visible: Boolean,
    circularRevealShape: CircularRevealShape,
    modifier: Modifier = Modifier,
    animationSpec: FiniteAnimationSpec<Float> = spring(),
    enter: EnterTransition = fadeIn(initialAlpha = 1f),
    exit: ExitTransition = fadeOut(targetAlpha = 1f),
    label: String = "CircularRevealAnimatedVisibility",
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = enter,
        exit = exit,
        label = label,
    ) {
        Box(
            modifier = Modifier.circularRevealAnimatedVisibility(
                scope = this,
                circularRevealShape = circularRevealShape,
                animationSpec = animationSpec,
            )
        ) {
            content.invoke(this@AnimatedVisibility)
        }
    }
}

/**
 * A container that animates the appearance and disappearance of its content with a circular reveal effect
 * using a [MutableTransitionState] and a pre-configured [CircularRevealShape].
 *
 * This overload allows you to observe and control the visibility state externally using
 * [MutableTransitionState], which provides access to the current and target visibility states.
 * This is useful when you need to trigger actions based on the animation state or when you
 * need to initialize the visibility state before composition.
 *
 * @param visibleState The [MutableTransitionState] that controls and tracks the visibility.
 * @param circularRevealShape The [CircularRevealShape] that defines the circular clipping behavior.
 * @param modifier The modifier to be applied to the container.
 * @param animationSpec The animation specification for the circular reveal. Defaults to [spring].
 * @param enter The [EnterTransition] to use when the content appears. Defaults to [fadeIn] with
 * initialAlpha = 1f to avoid additional fade effects.
 * @param exit The [ExitTransition] to use when the content disappears. Defaults to [fadeOut] with
 * targetAlpha = 1f to avoid additional fade effects.
 * @param label A label for the animation used in debugging and tooling.
 * @param content The content to show or hide with the circular reveal animation.
 *
 * @sample com.aghajari.circularreveal.samples.CircularRevealAnimatedVisibilitySampleWithVisibleStateAndShape
 *
 * @see AnimatedVisibility
 * @see MutableTransitionState
 * @see CircularRevealShape
 */
@Composable
fun CircularRevealAnimatedVisibility(
    visibleState: MutableTransitionState<Boolean>,
    circularRevealShape: CircularRevealShape,
    modifier: Modifier = Modifier,
    animationSpec: FiniteAnimationSpec<Float> = spring(),
    enter: EnterTransition = fadeIn(initialAlpha = 1f),
    exit: ExitTransition = fadeOut(targetAlpha = 1f),
    label: String = "CircularRevealAnimatedVisibility",
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
    AnimatedVisibility(
        visibleState = visibleState,
        modifier = modifier,
        enter = enter,
        exit = exit,
        label = label,
    ) {
        Box(
            modifier = Modifier.circularRevealAnimatedVisibility(
                scope = this,
                circularRevealShape = circularRevealShape,
                animationSpec = animationSpec,
            )
        ) {
            content.invoke(this@AnimatedVisibility)
        }
    }
}

/**
 * A container that animates the appearance and disappearance of its content with a circular reveal effect
 * using a [MutableTransitionState].
 *
 * This overload allows you to observe and control the visibility state externally using
 * [MutableTransitionState], which provides access to the current and target visibility states.
 * This is useful when you need to trigger actions based on the animation state or when you
 * need to initialize the visibility state before composition.
 *
 * @param visibleState The [MutableTransitionState] that controls and tracks the visibility.
 * @param modifier The modifier to be applied to the container.
 * @param x The x-coordinate of the circle's center in [Dp]. If [Dp.Unspecified], the center of the
 * content will be used.
 * @param y The y-coordinate of the circle's center in [Dp]. If [Dp.Unspecified], the center of the
 * content will be used.
 * @param startRadius The initial radius of the circle in [Dp]. Defaults to 0.dp, creating a reveal
 * effect from a point.
 * @param endRadius The final radius of the circle in [Dp]. Defaults to [Dp.Infinity], which expands
 * to cover the entire content.
 * @param animationSpec The animation specification for the circular reveal. Defaults to [spring].
 * @param enter The [EnterTransition] to use when the content appears. Defaults to [fadeIn] with
 * initialAlpha = 1f to avoid additional fade effects.
 * @param exit The [ExitTransition] to use when the content disappears. Defaults to [fadeOut] with
 * targetAlpha = 1f to avoid additional fade effects.
 * @param label A label for the animation used in debugging and tooling.
 * @param content The content to show or hide with the circular reveal animation.
 *
 * @sample com.aghajari.circularreveal.samples.CircularRevealAnimatedVisibilitySampleWithVisibleState
 *
 * @see AnimatedVisibility
 * @see MutableTransitionState
 * @see CircularRevealShape
 */
@Composable
fun CircularRevealAnimatedVisibility(
    visibleState: MutableTransitionState<Boolean>,
    modifier: Modifier = Modifier,
    x: Dp = Dp.Unspecified,
    y: Dp = Dp.Unspecified,
    startRadius: Dp = 0.dp,
    endRadius: Dp = Dp.Infinity,
    animationSpec: FiniteAnimationSpec<Float> = spring(),
    enter: EnterTransition = fadeIn(initialAlpha = 1f),
    exit: ExitTransition = fadeOut(targetAlpha = 1f),
    label: String = "CircularRevealAnimatedVisibility",
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
    AnimatedVisibility(
        visibleState = visibleState,
        modifier = modifier,
        enter = enter,
        exit = exit,
        label = label,
    ) {
        Box(
            modifier = Modifier.circularRevealAnimatedVisibility(
                scope = this,
                x = x,
                y = y,
                startRadius = startRadius,
                endRadius = endRadius,
                animationSpec = animationSpec,
            )
        ) {
            content.invoke(this@AnimatedVisibility)
        }
    }
}