package com.aghajari.circularrevealanimation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.aghajari.circularreveal.CircularRevealAnimatedContentSystemUi
import com.aghajari.circularreveal.CircularRevealAnimatedVisibility
import com.aghajari.circularreveal.CircularRevealShape
import com.aghajari.circularrevealanimation.ui.theme.AppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { Demo() }
    }
}

@Composable
fun Demo(modifier: Modifier = Modifier) {
    val isSystemInDark = isSystemInDarkTheme()
    var isImageVisible by remember { mutableStateOf(true) }
    var darkThemeState by remember { mutableStateOf(isSystemInDark) }
    var tapPosition by remember { mutableStateOf(Offset.Zero) }

    CircularRevealAnimatedContentSystemUi(
        targetState = darkThemeState,
        enterCircularRevealShape = CircularRevealShape(
            center = tapPosition,
        ),
        enterAnimationSpec = tween(500),
        isAppearanceLightStatusBars = { it.not() },
    ) { isDarkTheme ->
        AppTheme(darkTheme = isDarkTheme) {
            Screen(
                isDarkTheme = isDarkTheme,
                isImageVisible = isImageVisible,
                onButtonClicked = { isImageVisible = isImageVisible.not() },
                modifier = modifier
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            if (transition.isRunning.not()) {
                                tapPosition = offset
                                darkThemeState = darkThemeState.not()
                            }
                        }
                    },
            )
        }
    }
}

@Composable
private fun Screen(
    isDarkTheme: Boolean,
    isImageVisible: Boolean,
    onButtonClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(space = 16.dp),
        ) {

            Text(
                text = "Tap anywhere to change theme",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = "Hello World",
                color = MaterialTheme.colorScheme.onBackground
            )

            Button(onClick = onButtonClicked) {
                Text("Demo Button")
            }

            CircularRevealAnimatedVisibility(
                visible = isImageVisible,
                animationSpec = tween(1000),
            ) {
                Image(
                    painter = painterResource(
                        id = if (isDarkTheme) {
                            R.drawable.night
                        } else {
                            R.drawable.day
                        },
                    ),
                    contentDescription = "Demo Image",
                    modifier = Modifier
                        .fillMaxWidth(0.8f),
                )
            }
        }
    }
}