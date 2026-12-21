package com.siqqeha7.lezved.presentation.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.repeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.siqqeha7.lezved.R
import com.siqqeha7.lezved.core.theme.Amber
import com.siqqeha7.lezved.core.theme.Crimson
import com.siqqeha7.lezved.core.theme.Ember
import com.siqqeha7.lezved.core.theme.Gold
import com.siqqeha7.lezved.core.theme.GoldFaint
import com.siqqeha7.lezved.core.theme.GoldHairline
import com.siqqeha7.lezved.core.theme.GoldLit
import com.siqqeha7.lezved.core.theme.Inert
import com.siqqeha7.lezved.domain.model.GamePhase
import com.siqqeha7.lezved.domain.model.TapVerdict
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun LanternHall(
    state: GameUiState,
    onLanternTap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val available = if (maxWidth < maxHeight) maxWidth else maxHeight
        val raw = available - 32.dp
        val boardMax = when {
            raw > 380.dp -> 380.dp
            raw < 240.dp -> 240.dp
            else -> raw
        }
        val frame = 12.dp
        val inner = boardMax - frame * 2
        val lanternSize = when {
            state.lanternCount <= 5 -> 92.dp
            state.lanternCount <= 7 -> 80.dp
            else -> 72.dp
        }
        val radius = inner / 2 - lanternSize / 2 - 8.dp
        val radiusPx = with(LocalDensity.current) { radius.toPx() }

        Surface(
            modifier = Modifier.size(boardMax),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xB3141418),
            border = BorderStroke(2.dp, GoldFaint),
            shadowElevation = 12.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                if (state.beatRingVisible) {
                    BeatRing(
                        diameter = inner - 10.dp,
                        beatMs = state.beatMs,
                        active = state.phase == GamePhase.Recall && !state.paused,
                        phaseKey = state.step + state.verdictTick + state.driftTick
                    )
                }
                for (index in 0 until state.lanternCount) {
                    val angle = (-90f + index * 360f / state.lanternCount) * PI.toFloat() / 180f
                    val dx = (cos(angle) * radiusPx).roundToInt()
                    val dy = (sin(angle) * radiusPx).roundToInt()
                    Lantern(
                        index = index,
                        size = lanternSize,
                        lit = state.litLanterns.contains(index) || state.demoLantern == index,
                        verdict = if (state.lastVerdictLantern == index) state.lastVerdict else null,
                        verdictTick = state.verdictTick,
                        enabled = state.phase == GamePhase.Recall && !state.paused,
                        onTap = onLanternTap,
                        modifier = Modifier.offset { IntOffset(dx, dy) }
                    )
                }
            }
        }
    }
}

@Composable
private fun Lantern(
    index: Int,
    size: Dp,
    lit: Boolean,
    verdict: TapVerdict?,
    verdictTick: Int,
    enabled: Boolean,
    onTap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val glow = remember { Animatable(0f) }
    val shake = remember { Animatable(0f) }

    LaunchedEffect(lit) {
        if (lit) {
            glow.animateTo(0.55f, tween(110, easing = LinearOutSlowInEasing))
            glow.animateTo(0.26f, tween(420, easing = LinearEasing))
        } else {
            glow.animateTo(0f, tween(240, easing = LinearEasing))
        }
    }

    LaunchedEffect(verdictTick, verdict) {
        if (verdict == TapVerdict.Miss || verdict == TapVerdict.Wrong) {
            shake.animateTo(
                targetValue = 1f,
                animationSpec = repeatable(
                    iterations = 4,
                    animation = tween(90, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
            shake.snapTo(0f)
        } else {
            shake.snapTo(0f)
        }
    }

    val ringColor = when (verdict) {
        TapVerdict.Perfect -> GoldLit
        TapVerdict.Good -> Amber
        TapVerdict.Miss -> Crimson
        TapVerdict.Wrong -> Crimson
        else -> if (lit) GoldLit else GoldHairline
    }
    val description = stringResource(R.string.cd_lantern, index + 1)
    val stateText = stringResource(if (lit) R.string.state_lit else R.string.state_dark)

    Box(
        modifier = modifier
            .size(size)
            .offset { IntOffset((shake.value * 10f).roundToInt() - 5, 0) }
            .clickable(enabled = enabled) { onTap(index) }
            .semantics {
                contentDescription = description
                stateDescription = stateText
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val outer = this.size.minDimension / 2f
            if (glow.value > 0.01f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Ember.copy(alpha = glow.value),
                            Color.Transparent
                        ),
                        radius = outer * 1.45f
                    ),
                    radius = outer * 1.45f
                )
            }
            drawCircle(
                color = ringColor.copy(alpha = if (lit || verdict != null) 0.9f else 0.35f),
                radius = outer - 2f,
                style = Stroke(width = if (lit || verdict != null) 4f else 2f)
            )
            if (verdict == TapVerdict.Perfect) {
                val spokes = 6
                for (i in 0 until spokes) {
                    val a = (i * 360f / spokes) * PI.toFloat() / 180f
                    val start = Offset(
                        center.x + cos(a) * outer * 0.9f,
                        center.y + sin(a) * outer * 0.9f
                    )
                    val end = Offset(
                        center.x + cos(a) * outer * 1.25f,
                        center.y + sin(a) * outer * 1.25f
                    )
                    drawLine(color = GoldLit.copy(alpha = 0.7f), start = start, end = end, strokeWidth = 3f)
                }
            }
        }
        Image(
            painter = painterResource(R.drawable.sprite_2),
            contentDescription = null,
            modifier = Modifier
                .size(size * 0.72f)
                .alpha(if (lit) 1f else 0.55f),
            contentScale = ContentScale.Fit,
            colorFilter = if (lit) null else ColorFilter.tint(Inert, androidx.compose.ui.graphics.BlendMode.Modulate)
        )
    }
}

@Composable
private fun BeatRing(
    diameter: Dp,
    beatMs: Long,
    active: Boolean,
    phaseKey: Int
) {
    val sweep = remember { Animatable(0f) }

    LaunchedEffect(active, beatMs, phaseKey) {
        sweep.snapTo(0f)
        if (active) {
            sweep.animateTo(
                targetValue = 1f,
                animationSpec = repeatable(
                    iterations = 3,
                    animation = tween(beatMs.toInt(), easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                )
            )
            sweep.snapTo(0f)
        }
    }

    Canvas(modifier = Modifier.size(diameter)) {
        val stroke = Stroke(width = 4f)
        val inset = 2f
        val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
        drawArc(
            color = GoldHairline,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = stroke
        )
        if (active) {
            drawArc(
                color = Ember,
                startAngle = -90f + sweep.value * 360f,
                sweepAngle = 26f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = 6f)
            )
        }
        drawArc(
            color = Gold.copy(alpha = 0.25f),
            startAngle = -94f,
            sweepAngle = 8f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = 10f)
        )
    }
}
