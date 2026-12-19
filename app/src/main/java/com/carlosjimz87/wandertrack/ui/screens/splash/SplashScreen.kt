package com.carlosjimz87.wandertrack.ui.screens.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.LottieComposition
import com.airbnb.lottie.LottieCompositionFactory
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.common.SetBottomBarColor
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import com.carlosjimz87.wandertrack.ui.screens.splash.viewmodel.SplashViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit,
    minSplashTimeMs: Long = 1000L,
) {
    val viewModel: SplashViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsState()

    val context = LocalContext.current
    val canvasColor = MaterialTheme.colorScheme.background
    context.SetBottomBarColor(canvasColor)

    // Lottie
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.splash_anim))
    val progress by animateLottieCompositionAsState(
        composition,
        iterations = LottieConstants.IterateForever,
        isPlaying = uiState.isPlaying,
        speed = 1.0f,
        restartOnPlay = false
    )

    val scale = remember { Animatable(0f) }
    val alpha = animateFloatAsState(
        targetValue = if (uiState.showLogoAndText) 1f else 0f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "logoAlpha"
    )

    // Lanzar carga + animación
    LaunchedEffect(Unit) {
        // anim scale
        scale.animateTo(
            targetValue = 1.5f,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
        )
        viewModel.start(minSplashTimeMs)
    }

    // Navegar cuando listo
    LaunchedEffect(uiState.readyToNavigate) {
        if (uiState.readyToNavigate) onSplashFinished()
    }

    SplashScreenContent(
        composition = composition,
        progress = progress,
        scale = { scale.value },
        alpha = { alpha.value },
        showLogoAndText = uiState.showLogoAndText,
    )
}

/** Shared visual layer; the route above owns loading, timing and navigation. */
@Composable
private fun SplashScreenContent(
    composition: LottieComposition?,
    progress: Float,
    scale: () -> Float,
    alpha: () -> Float,
    showLogoAndText: Boolean,
) {
    val context = LocalContext.current
    val canvasColor = MaterialTheme.colorScheme.background
    val animationOffset = (-50).dp
    val logoOffset = animationOffset - 90.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasColor),
        contentAlignment = Alignment.Center
    ) {
        LottieAnimation(
            composition,
            progress,
            modifier = Modifier
                .offset(y = animationOffset)
                .size(200.dp)
                .graphicsLayer {
                    scaleX = scale()
                    scaleY = scale()
                }
        )

        if (showLogoAndText) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = context.getString(R.string.app_name),
                modifier = Modifier
                    .size(120.dp)
                    .align(Alignment.Center)
                    .offset(y = logoOffset)
                    .alpha(alpha())
            )
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(top = 260.dp)
                    .alpha(alpha()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = context.getString(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.background
                )
            }
        }
    }
}

/** Preview host for [SplashScreen], frozen after the logo reveal, without a ViewModel. */
@Preview(name = "SplashScreen · logo revealed", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
internal fun SplashScreenPreview() {
    val context = LocalContext.current
    // Load the bundled animation synchronously so a static preview has a visible frame.
    val composition = remember(context) {
        LottieCompositionFactory.fromRawResSync(context, R.raw.splash_anim).value
    }
    WanderTrackTheme {
        SplashScreenContent(
            composition = composition,
            progress = 0.45f,
            scale = { 1.5f },
            alpha = { 1f },
            showLogoAndText = true,
        )
    }
}
