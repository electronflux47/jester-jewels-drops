package com.siqqeha7.lezved.presentation.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.repeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siqqeha7.lezved.R
import com.siqqeha7.lezved.core.config.GameConfig
import com.siqqeha7.lezved.core.theme.Crimson
import com.siqqeha7.lezved.core.theme.Ember
import com.siqqeha7.lezved.core.theme.Gold
import com.siqqeha7.lezved.core.theme.GoldLit
import com.siqqeha7.lezved.core.theme.Inert
import com.siqqeha7.lezved.core.theme.TextSecondary
import com.siqqeha7.lezved.core.ui.GlassPlate
import com.siqqeha7.lezved.domain.model.GamePhase

@Composable
fun JesterPlate(
    state: GameUiState,
    modifier: Modifier = Modifier
) {
    val pulse = remember { Animatable(1f) }
    LaunchedEffect(state.demoLantern) {
        if (state.demoLantern >= 0) {
            pulse.animateTo(
                targetValue = 1.05f,
                animationSpec = repeatable(
                    iterations = 2,
                    animation = tween(160, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
        }
        pulse.snapTo(1f)
    }

    val phaseText = when {
        state.encoreReady -> stringResource(R.string.game_phase_encore)
        state.phase == GamePhase.Demo -> stringResource(R.string.game_phase_demo)
        state.phase == GamePhase.Recall -> stringResource(R.string.game_phase_recall)
        else -> stringResource(R.string.game_phase_over)
    }

    GlassPlate(
        modifier = modifier
            .fillMaxWidth()
            .height(104.dp)
            .graphicsLayer {
                scaleX = pulse.value
                scaleY = pulse.value
            },
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Image(
                painter = painterResource(R.drawable.sprite_1),
                contentDescription = stringResource(R.string.cd_jester),
                modifier = Modifier
                    .size(84.dp)
                    .graphicsLayer { alpha = if (state.phase == GamePhase.Recall) 0.7f else 1f },
                contentScale = ContentScale.Fit
            )
            Text(
                text = phaseText,
                style = MaterialTheme.typography.titleMedium,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.8.sp,
                color = if (state.encoreReady) Ember else GoldLit
            )
        }
    }
}

@Composable
fun SequencePips(
    total: Int,
    done: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (index in 0 until total) {
            val color = when {
                index < done -> GoldLit
                index == done -> Ember
                else -> Inert
            }
            Box(
                modifier = Modifier
                    .size(if (index == done) 12.dp else 10.dp)
                    .background(color = color, shape = CircleShape)
            )
        }
    }
}

@Composable
fun TempoMeter(
    beatMs: Long,
    driftTick: Int,
    modifier: Modifier = Modifier
) {
    val span = (GameConfig.MAX_BEAT_MS - GameConfig.MIN_BEAT_MS).toFloat()
    val raw = (GameConfig.MAX_BEAT_MS - beatMs).toFloat() / span
    val fraction by animateFloatAsState(
        targetValue = raw.coerceIn(0f, 1f),
        animationSpec = tween(260, easing = LinearEasing),
        label = "tempoFill"
    )
    val flash = remember { Animatable(0f) }
    LaunchedEffect(driftTick) {
        if (driftTick > 0) {
            flash.animateTo(1f, tween(70, easing = LinearEasing))
            flash.animateTo(0f, tween(140, easing = LinearEasing))
        }
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(color = Inert, shape = RoundedCornerShape(3.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0.04f, 1f))
                    .fillMaxHeight()
                    .background(
                        brush = Brush.horizontalGradient(
                            listOf(
                                Color(0xFF7FD4A0),
                                Gold,
                                Crimson
                            )
                        ),
                        shape = RoundedCornerShape(3.dp)
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        color = Crimson.copy(alpha = 0.55f * flash.value),
                        shape = RoundedCornerShape(3.dp)
                    )
            )
        }
        Text(
            text = stringResource(R.string.game_tempo, beatMs.toInt()),
            style = MaterialTheme.typography.labelSmall,
            fontSize = 11.sp,
            color = TextSecondary
        )
    }
}

@Composable
fun FavourMeter(
    favour: Int,
    encoreReady: Boolean,
    modifier: Modifier = Modifier
) {
    val bell = remember { Animatable(1f) }
    LaunchedEffect(encoreReady) {
        if (encoreReady) {
            bell.animateTo(
                targetValue = 1.12f,
                animationSpec = repeatable(
                    iterations = 6,
                    animation = tween(300, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
        }
        bell.snapTo(1f)
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        for (index in 0 until GameConfig.FAVOUR_MAX) {
            Box(
                modifier = Modifier
                    .width(7.dp)
                    .height(16.dp)
                    .background(
                        color = if (index < favour) GoldLit else Inert,
                        shape = RoundedCornerShape(2.dp)
                    )
            )
        }
        Image(
            painter = painterResource(R.drawable.sprite_4),
            contentDescription = stringResource(R.string.cd_bell),
            modifier = Modifier
                .size(28.dp)
                .graphicsLayer {
                    scaleX = bell.value
                    scaleY = bell.value
                    alpha = if (encoreReady) 1f else 0.4f
                },
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
fun CandleRow(
    candles: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (index in 0 until GameConfig.CANDLES_MAX) {
            val alive = index < candles
            Canvas(modifier = Modifier.size(width = 14.dp, height = 28.dp)) {
                val stemTop = size.height * 0.34f
                drawRoundRect(
                    color = if (alive) Gold else Inert,
                    topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.3f, stemTop),
                    size = androidx.compose.ui.geometry.Size(size.width * 0.4f, size.height - stemTop),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f)
                )
                if (alive) {
                    drawCircle(
                        color = Ember,
                        radius = size.width * 0.3f,
                        center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, stemTop * 0.6f)
                    )
                    drawCircle(
                        color = GoldLit,
                        radius = size.width * 0.14f,
                        center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, stemTop * 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
fun RoomEffectLayer(
    roomIndex: Int,
    seed: Long,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val count = 18
        var state = (seed xor 0x5DEECE66DL) and 0xFFFFFFFFFFFFL
        fun nextUnit(): Float {
            state = (state * 25214903917L + 11L) and 0xFFFFFFFFFFFFL
            return ((state shr 16).toInt() and 0x7FFF) / 32767f
        }
        when (roomIndex) {
            0 -> for (i in 0 until count) {
                drawCircle(
                    color = Ember.copy(alpha = 0.10f + nextUnit() * 0.10f),
                    radius = 2f + nextUnit() * 5f,
                    center = androidx.compose.ui.geometry.Offset(
                        nextUnit() * size.width,
                        nextUnit() * size.height
                    )
                )
            }

            1 -> for (i in 0 until count) {
                val x = nextUnit() * size.width
                val y = nextUnit() * size.height
                drawRoundRect(
                    color = if (i % 2 == 0) Crimson.copy(alpha = 0.14f) else GoldLit.copy(alpha = 0.12f),
                    topLeft = androidx.compose.ui.geometry.Offset(x, y),
                    size = androidx.compose.ui.geometry.Size(5f, 22f + nextUnit() * 26f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f)
                )
            }

            2 -> for (i in 0 until 7) {
                val radius = 40f + nextUnit() * 150f
                drawCircle(
                    color = Gold.copy(alpha = 0.05f),
                    radius = radius,
                    center = androidx.compose.ui.geometry.Offset(
                        nextUnit() * size.width,
                        nextUnit() * size.height
                    ),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f)
                )
            }

            3 -> drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color.Transparent, GoldLit.copy(alpha = 0.10f)),
                    startY = size.height * 0.62f,
                    endY = size.height
                )
            )

            else -> drawRect(
                brush = Brush.verticalGradient(
                    listOf(
                        Color(0x1A7FD4A0),
                        Color(0x1AFF9A3C),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = size.height * 0.46f
                )
            )
        }
    }
}
