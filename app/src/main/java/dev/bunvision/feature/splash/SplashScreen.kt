package dev.bunvision.feature.splash

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import dev.bunvision.core.design.BunBlack
import dev.bunvision.core.design.BunMotion
import dev.bunvision.core.design.BunWordmark
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onDone: () -> Unit) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        shown = true
        delay(1_150)
        onDone()
    }
    val scale by animateFloatAsState(
        targetValue = if (shown) 1f else 0.88f,
        animationSpec = tween(620, easing = BunMotion.Glide),
        label = "splashScale",
    )
    val alpha by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(520, easing = BunMotion.Glide),
        label = "splashAlpha",
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(BunBlack),
        contentAlignment = Alignment.Center,
    ) {
        BunWordmark(
            markSize = 34.dp,
            fontSize = 30,
            modifier = Modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            },
        )
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .width(44.dp)
                .height(2.dp)
                .background(dev.bunvision.core.design.BunRed)
                .graphicsLayer { this.alpha = alpha * 0.7f }
        )
    }
}
