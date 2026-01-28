# CircularReveal

A Jetpack Compose library that provides circular reveal animations, similar to `ViewAnimationUtils.createCircularReveal()` but designed for modern declarative UI.

<img src="./circular_reveal_demo.gif" height="200"/>

## Features

- 🎨 **Circular Reveal Animations** - Smooth circular reveal/hide effects for Compose UI
- 🌓 **Theme Switching** - Perfect for animated theme transitions
- 📱 **System UI Integration** - Status bar and navigation bar appearance management
- 🔧 **Customizable** - Full control over animation specs, center points, and radii

## Quick Start

### Basic Visibility Animation

```kotlin
var visible by remember { mutableStateOf(false) }

Button(onClick = { visible = !visible }) {
    Text("Toggle")
}

CircularRevealAnimatedVisibility(visible = visible) {
    Card(modifier = Modifier.padding(16.dp)) {
        Text("This content reveals with a circular animation!")
    }
}
```

### Custom Center Point

```kotlin
CircularRevealAnimatedVisibility(
    visible = visible,
    x = 100.dp,
    y = 100.dp,
    startRadius = 0.dp,
    endRadius = Dp.Infinity,
) {
    YourContent()
}
```

### Theme Switching with Circular Reveal

```kotlin
var isDarkTheme by remember { mutableStateOf(false) }
var clickPosition by remember { mutableStateOf(Offset.Zero) }

Box(modifier = Modifier.fillMaxSize()) {
    CircularRevealAnimatedContent(
        targetState = isDarkTheme,
        enterCircularRevealShape = CircularRevealShape(clickPosition),
        enterAnimationSpec = tween(durationMillis = 600)
    ) { darkTheme ->
        MaterialTheme(
            colorScheme = if (darkTheme) darkColorScheme() else lightColorScheme()
        ) {
            Surface(modifier = Modifier.fillMaxSize()) {
                AppContent()
            }
        }
    }

    IconButton(
        onClick = { isDarkTheme = !isDarkTheme },
        modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(16.dp)
            .onGloballyPositioned { coordinates ->
                clickPosition = coordinates.positionInRoot() + 
                    Offset(coordinates.size.width / 2f, coordinates.size.height / 2f)
            }
    ) {
        Icon(
            imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
            contentDescription = "Toggle theme"
        )
    }
}
```

## API Reference

### CircularRevealAnimatedVisibility

A container that shows/hides content with a circular reveal animation.

```kotlin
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
    content: @Composable AnimatedVisibilityScope.() -> Unit
)
```

**Parameters:**
- `visible` - Whether the content should be visible
- `x`, `y` - Center point of the circular reveal (defaults to content center)
- `startRadius` - Initial radius (0.dp for reveal from point)
- `endRadius` - Final radius (Dp.Infinity to cover entire content)
- `animationSpec` - Animation specification for the reveal
- `enter`/`exit` - Additional enter/exit transitions

### CircularRevealAnimatedContent

Animates between different content states with circular reveal.

```kotlin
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
    content: @Composable AnimatedContentScope.(targetState: S) -> Unit
)
```

**Parameters:**
- `targetState` - The state to animate to
- `enterCircularRevealShape` - Shape for entering content
- `exitCircularRevealShape` - Shape for exiting content (null = no clipping)
- `enterAnimationSpec`/`exitAnimationSpec` - Animation specs for reveal

### CircularRevealAnimatedContentSystemUi

Advanced version with system UI management.

```kotlin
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
    content: @Composable AnimatedContentScope.(targetState: S) -> Unit
)
```

**Additional Parameters:**
- `isAppearanceLightStatusBars` - Function to determine status bar appearance for each state
- `isAppearanceLightNavigationBars` - Function to determine navigation bar appearance
- `statusBarVisibilityThreshold` - Distance threshold for status bar updates
- `navigationBarVisibilityThreshold` - Distance threshold for navigation bar updates

### CircularRevealShape

The core shape that defines the circular clipping behavior.

```kotlin
class CircularRevealShape(
    private val x: Dp = Dp.Unspecified,
    private val y: Dp = Dp.Unspecified,
    private val startRadius: Dp = 0.dp,
    private val endRadius: Dp = Dp.Infinity
) : Shape
```

### Modifier Extension

Apply circular reveal to any content within AnimatedVisibilityScope:

```kotlin
fun Modifier.circularRevealAnimatedVisibility(
    scope: AnimatedVisibilityScope,
    x: Dp = Dp.Unspecified,
    y: Dp = Dp.Unspecified,
    startRadius: Dp = 0.dp,
    endRadius: Dp = Dp.Infinity,
    animationSpec: FiniteAnimationSpec<Float> = spring(),
    label: String = "CircularRevealAnimatedVisibilityItem"
): Modifier
```

## Reveal from Touch Position

```kotlin
var visible by remember { mutableStateOf(false) }
var touchPosition by remember { mutableStateOf(Offset.Zero) }

Box(
    modifier = Modifier
        .fillMaxSize()
        .pointerInput(Unit) {
            detectTapGestures { offset ->
                touchPosition = offset
                visible = !visible
            }
        }
) {
    CircularRevealAnimatedVisibility(
        visible = visible,
        circularRevealShape = CircularRevealShape(touchPosition),
        animationSpec = tween(durationMillis = 500)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Text(
                "Tap anywhere to toggle!",
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
```

### Theme Switch with System UI

```kotlin
var isDarkTheme by remember { mutableStateOf(false) }
val shape = remember { CircularRevealShape(x = 200.dp, y = 50.dp) }

CircularRevealAnimatedContentSystemUi(
    targetState = isDarkTheme,
    enterCircularRevealShape = shape,
    enterAnimationSpec = tween(durationMillis = 800),
    isAppearanceLightStatusBars = { !it },
    isAppearanceLightNavigationBars = { !it }
) { darkTheme ->
    MaterialTheme(
        colorScheme = if (darkTheme) darkColorScheme() else lightColorScheme()
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column {
                TopAppBar(
                    title = { Text("My App") },
                    actions = {
                        IconButton(onClick = { isDarkTheme = !isDarkTheme }) {
                            Icon(
                                if (darkTheme) Icons.Default.LightMode 
                                else Icons.Default.DarkMode,
                                contentDescription = "Toggle theme"
                            )
                        }
                    }
                )
                AppContent()
            }
        }
    }
}
```

## License

```
Copyright 2026 Amir Hossein Aghajari

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```