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

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.runtime.asFloatState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Applies a circular reveal animation effect to content within an [AnimatedVisibilityScope].
 *
 * This modifier clips the content to a circular shape that animates from [startRadius] to [endRadius]
 * as the content enters or exits. The circle is centered at the specified coordinates ([x], [y]).
 *
 * This modifier should be used within an [AnimatedVisibility] composable and requires an
 * [AnimatedVisibilityScope] to coordinate the animation with the visibility transition.
 *
 * @param scope The [AnimatedVisibilityScope] from the parent [AnimatedVisibility] composable.
 * This provides access to the transition state for coordinating the circular reveal animation.
 * @param x The x-coordinate of the circle's center in [Dp]. If [Dp.Unspecified], the center of the
 * content will be used.
 * @param y The y-coordinate of the circle's center in [Dp]. If [Dp.Unspecified], the center of the
 * content will be used.
 * @param startRadius The initial radius of the circle in [Dp]. Defaults to 0.dp, creating a reveal
 * effect from a point.
 * @param endRadius The final radius of the circle in [Dp]. Defaults to [Dp.Infinity], which expands
 * to cover the entire content.
 * @param animationSpec The animation specification for the circular reveal. Defaults to [spring].
 * @param label A label for the animation used in debugging and tooling.
 *
 * @sample com.aghajari.circularreveal.samples.CircularRevealModifierSample
 *
 * @see CircularRevealAnimatedVisibility
 * @see AnimatedVisibilityScope
 */
fun Modifier.circularRevealAnimatedVisibility(
    scope: AnimatedVisibilityScope,
    x: Dp = Dp.Unspecified,
    y: Dp = Dp.Unspecified,
    startRadius: Dp = 0.dp,
    endRadius: Dp = Dp.Infinity,
    animationSpec: FiniteAnimationSpec<Float> = spring(),
    label: String = "CircularRevealAnimatedVisibilityItem",
) = composed {
    with(LocalDensity.current) {
        circularRevealAnimatedVisibility(
            scope = scope,
            animationSpec = animationSpec,
            label = label,
            circularRevealShape = remember(x, y, startRadius, endRadius) {
                CircularRevealShape(
                    x = x,
                    y = y,
                    startRadius = startRadius,
                    endRadius = endRadius,
                )
            },
        )
    }
}

/**
 * Applies a circular reveal animation effect to content within an [AnimatedVisibilityScope]
 * using a pre-configured [CircularRevealShape].
 *
 * This overload allows you to provide a custom [CircularRevealShape] instance, which is useful
 * when you need to share the same shape configuration across multiple composables or when you
 * need to access the shape's properties (such as [CircularRevealShape.bounds]).
 *
 * This modifier should be used within an [AnimatedVisibility] composable and requires an
 * [AnimatedVisibilityScope] to coordinate the animation with the visibility transition.
 *
 * @param scope The [AnimatedVisibilityScope] from the parent [AnimatedVisibility] composable.
 * This provides access to the transition state for coordinating the circular reveal animation.
 * @param circularRevealShape The [CircularRevealShape] that defines the circular clipping behavior.
 * @param animationSpec The animation specification for the circular reveal. Defaults to [spring].
 * @param label A label for the animation used in debugging and tooling.
 *
 * @sample com.aghajari.circularreveal.samples.CircularRevealModifierShapeSample
 *
 * @see CircularRevealAnimatedVisibility
 * @see CircularRevealShape
 * @see AnimatedVisibilityScope
 */
fun Modifier.circularRevealAnimatedVisibility(
    scope: AnimatedVisibilityScope,
    circularRevealShape: CircularRevealShape,
    animationSpec: FiniteAnimationSpec<Float> = spring(),
    label: String = "CircularRevealAnimatedVisibilityItem",
) = composed {
    val fraction = scope.transition.animateFloat(
        transitionSpec = { animationSpec },
        targetValueByState = { state ->
            when (state) {
                EnterExitState.PreEnter -> 0f
                EnterExitState.Visible -> 1f
                EnterExitState.PostExit -> 0f
            }
        },
        label = label,
    )
    remember(circularRevealShape, fraction) {
        circularRevealShape.fraction = fraction.asFloatState()
    }
    clip(shape = circularRevealShape)
}