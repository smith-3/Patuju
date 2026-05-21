package com.stellaridea.patujupdf.ui.caseuses.common

import androidx.compose.animation.core.EaseInCubic
import androidx.compose.animation.core.EaseInOutExpo
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.stellaridea.patujupdf.R
import kotlinx.coroutines.delay


@Composable
fun MyProgressBar() {
    val colors = listOf(
        Color(0xFFE91E36),
        Color.Black,
        Color(0xFFFF9800)
    )
    val currentColorIndex = remember { mutableStateOf(0) }
    val backgroundColor = colors[currentColorIndex.value]

    val transition = rememberInfiniteTransition()

    val rotationState by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, delayMillis = 10, easing = EaseInOutExpo), // Usar rotationTime
            repeatMode = RepeatMode.Restart
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .rotate(rotationState),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier
            .padding(12.dp)
            .size(200.dp)){

        }
        Image(
            painter = painterResource(id = R.drawable.logo_transparent), // Reemplaza 'your_logo' con el nombre de tu recurso de imagen
            contentDescription = "Logo",
            modifier = Modifier
                .size(100.dp),
            contentScale = ContentScale.Crop
        )
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            currentColorIndex.value = (currentColorIndex.value + 1) % colors.size
        }
    }

}
