package com.siqqeha7.lezved.presentation.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.siqqeha7.lezved.R
import com.siqqeha7.lezved.core.di.AppViewModelFactory
import com.siqqeha7.lezved.core.theme.Ember
import com.siqqeha7.lezved.core.theme.Gold
import com.siqqeha7.lezved.core.theme.GoldLit
import com.siqqeha7.lezved.core.theme.SurfaceDark
import com.siqqeha7.lezved.core.theme.TextMuted
import com.siqqeha7.lezved.core.theme.TextSecondary
import com.siqqeha7.lezved.core.ui.ScreenBackground
import kotlin.math.sin

private val SplashOverlay = listOf(
    Color(0xF20B0B0F),
    Color(0xE60B0B0F),
    Color(0xF21E1A14),
    Color(0xF50B0B0F)
)

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val splashViewModel: SplashViewModel = viewModel(factory = AppViewModelFactory)
    val state by splashViewModel.uiState.collectAsStateWithLifecycle()
    var handedOff by remember { mutableStateOf(false) }

    LaunchedEffect(state.finished) {
        if (state.finished && !handedOff) {
            handedOff = true
            onFinished()
        }
    }

    SplashContent()
}

@Composable
private fun SplashContent() {
    val transition = rememberInfiniteTransition(label = "splash")
    val breath by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )
    val ringAlpha by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ringAlpha"
    )
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift"
    )
    val entrance by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(
            dampingRatio = 0.62f,
            stiffness = Spring.StiffnessLow
        ),
        label = "entrance"
    )

    ScreenBackground(overlay = SplashOverlay) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val columns = 6
            for (i in 0 until columns) {
                val x = size.width * (0.14f + 0.145f * i)
                val phase = (drift + i * 0.17f) % 1f
                val y = size.height * (0.92f - phase * 0.62f)
                val radius = 2.dp.toPx() + (i % 3) * 1.1f
                drawCircle(
                    color = Ember.copy(alpha = 0.22f * (1f - phase)),
                    radius = radius,
                    center = Offset(x + sin(phase * 6.2f + i) * 10f, y)
                )
            }
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color.Transparent, Color(0x33D4AF37)),
                    startY = size.height * 0.82f,
                    endY = size.height * 0.84f
                ),
                topLeft = Offset(0f, size.height * 0.82f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(232.dp)) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Ember.copy(alpha = 0.20f), Color.Transparent),
                            radius = size.minDimension / 2f
                        ),
                        radius = size.minDimension / 2f
                    )
                }
                Surface(
                    modifier = Modifier
                        .size(196.dp)
                        .graphicsLayer {
                            scaleX = breath
                            scaleY = breath
                            alpha = ringAlpha
                        },
                    shape = CircleShape,
                    color = Color.Transparent,
                    border = BorderStroke(2.dp, Gold.copy(alpha = 0.70f))
                ) {}
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = stringResource(R.string.cd_logo),
                    modifier = Modifier
                        .size(148.dp)
                        .graphicsLayer {
                            scaleX = 0.82f + 0.18f * entrance
                            scaleY = 0.82f + 0.18f * entrance
                            alpha = entrance
                        },
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = stringResource(R.string.splash_title),
                style = MaterialTheme.typography.displaySmall,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 3.sp,
                color = GoldLit,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.splash_subtitle),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 12.sp,
                letterSpacing = 2.4.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(44.dp))

            LinearProgressIndicator(
                modifier = Modifier
                    .width(168.dp)
                    .height(4.dp),
                color = Gold,
                trackColor = SurfaceDark,
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.splash_loading),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                letterSpacing = 4.sp,
                color = TextMuted
            )
        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 56.dp)
                .width(220.dp)
                .height(1.dp),
            shape = RoundedCornerShape(1.dp),
            color = Gold.copy(alpha = 0.35f)
        ) {}
    }
}
