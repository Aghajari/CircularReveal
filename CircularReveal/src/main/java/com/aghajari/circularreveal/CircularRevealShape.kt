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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isFinite
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.util.lerp
import kotlin.math.hypot

/**
 * A [Shape] that creates a circular reveal effect, similar to [android.view.ViewAnimationUtils.createCircularReveal]
 * but designed for Jetpack Compose.
 *
 * This shape clips content to a circular area that can be animated from a start radius to an end radius,
 * creating a circular reveal or hide animation effect. The circle is centered at the specified coordinates
 * and expands or contracts based on the animation fraction.
 *
 * @param x The x-coordinate of the circle's center in [Dp]. If [Dp.Unspecified], the center of the
 * content will be used.
 * @param y The y-coordinate of the circle's center in [Dp]. If [Dp.Unspecified], the center of the
 * content will be used.
 * @param startRadius The initial radius of the circle in [Dp]. Defaults to 0.dp for a reveal effect.
 * If [Dp.Infinity], the circle will start at maximum size.
 * @param endRadius The final radius of the circle in [Dp]. Defaults to [Dp.Infinity], which means
 * the circle will expand to cover the entire content. The actual radius is calculated to reach
 * the farthest corner from the center point.
 *
 * @see CircularRevealAnimatedVisibility
 * @see CircularRevealAnimatedContent
 */
class CircularRevealShape(
    private val x: Dp = Dp.Unspecified,
    private val y: Dp = Dp.Unspecified,
    private val startRadius: Dp = 0.dp,
    private val endRadius: Dp = Dp.Infinity,
) : Shape {

    private val path = Path()
    
    /**
     * The current animation fraction state. This is set internally by the animation system
     * and controls the interpolation between [startRadius] and [endRadius].
     */
    internal var fraction: State<Float>? = null

    private val boundsState = mutableStateOf(Rect.Zero)

    /**
     * The current size of the content being clipped. This is set during the shape's outline creation.
     */
    var size: Size? = null
        private set

    /**
     * The current bounds of the circular clip region. This represents the bounding rectangle
     * of the circle at the current animation fraction.
     */
    val bounds: Rect
        get() = boundsState.value

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        if (this === FILL) {
            return Outline.Rectangle(size.toRect())
        }

        this.size = size
        boundsState.value = with(density) {
            val x = if (x.isSpecified) x.toPx() else size.center.x
            val y = if (y.isSpecified) y.toPx() else size.center.y

            val endRadius = if (endRadius.isFinite) {
                endRadius.toPx()
            } else {
                val maxX = maxOf(x, size.width - x)
                val maxY = maxOf(y, size.height - y)
                hypot(maxX, maxY)
            }

            val startRadius = if (startRadius.isFinite) {
                minOf(startRadius.toPx(), endRadius)
            } else {
                endRadius
            }
            Rect(
                center = Offset(x = x, y = y),
                radius = lerp(
                    start = startRadius,
                    stop = endRadius,
                    fraction = fraction?.value ?: 0f,
                ),
            )
        }

        path.apply {
            reset()
            addOval(oval = bounds)
        }
        return Outline.Generic(path = path)
    }

    companion object {
        /**
         * A special [CircularRevealShape] instance that always fills the entire content area
         * without any clipping. This is useful as a default value when no circular reveal
         * effect is desired.
         */
        val FILL = CircularRevealShape(
            startRadius = Dp.Infinity,
            endRadius = Dp.Infinity,
        )
    }
}

/**
 * Creates a [CircularRevealShape] with the center specified as an [Offset] in pixels.
 *
 * This factory function is useful when you have the center point in pixel coordinates,
 * such as from touch events or layout coordinates.
 *
 * @param center The center point of the circular reveal in pixel coordinates.
 * @param startRadius The initial radius of the circle. Defaults to 0.dp for a reveal effect.
 * @param endRadius The final radius of the circle. Defaults to [Dp.Infinity] to cover the entire content.
 * @param density The [Density] to use for converting the pixel offset to Dp. Defaults to [LocalDensity].
 *
 * @see CircularRevealShape
 */
@Composable
fun CircularRevealShape(
    center: Offset,
    startRadius: Dp = 0.dp,
    endRadius: Dp = Dp.Infinity,
    density: Density = LocalDensity.current,
) = remember(center, density, startRadius, endRadius) {
    with(density) {
        CircularRevealShape(
            x = center.x.toDp(),
            y = center.y.toDp(),
            startRadius = startRadius,
            endRadius = endRadius,
        )
    }
}

/**
 * Creates a [CircularRevealShape] with the center specified as a [DpOffset].
 *
 * This factory function is useful when you have the center point in Dp coordinates.
 *
 * @param center The center point of the circular reveal in Dp coordinates.
 * @param startRadius The initial radius of the circle. Defaults to 0.dp for a reveal effect.
 * @param endRadius The final radius of the circle. Defaults to [Dp.Infinity] to cover the entire content.
 *
 * @see CircularRevealShape
 */
@Composable
fun CircularRevealShape(
    center: DpOffset,
    startRadius: Dp = 0.dp,
    endRadius: Dp = Dp.Infinity,
) = remember(center, startRadius, endRadius) {
    CircularRevealShape(
        x = center.x,
        y = center.y,
        startRadius = startRadius,
        endRadius = endRadius,
    )
}