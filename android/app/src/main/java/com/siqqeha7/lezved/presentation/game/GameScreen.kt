package com.siqqeha7.lezved.presentation.game

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.siqqeha7.lezved.R
import com.siqqeha7.lezved.core.config.GameConfig
import com.siqqeha7.lezved.core.di.AppViewModelFactory
import com.siqqeha7.lezved.core.theme.BgDeep
import com.siqqeha7.lezved.core.theme.Ember
import com.siqqeha7.lezved.core.theme.GoldFaint
import com.siqqeha7.lezved.core.theme.GoldLit
import com.siqqeha7.lezved.core.theme.TextMuted
import com.siqqeha7.lezved.core.theme.TextSecondary
import com.siqqeha7.lezved.core.ui.ScreenBackground
import com.siqqeha7.lezved.core.ui.SecondaryButton
import com.siqqeha7.lezved.domain.model.GamePhase
import com.siqqeha7.lezved.domain.model.RoundResult
import com.siqqeha7.lezved.presentation.dialog.PauseDialog
import com.siqqeha7.lezved.presentation.dialog.RulesDialog

private val GameOverlay = listOf(
    Color(0xCC0B0B0F),
    Color(0xB3141418),
    Color(0xE61E1A14)
)

@Composable
fun GameScreen(
    session: Int,
    onLeave: () -> Unit,
    onGameOver: (RoundResult) -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(factory = AppViewModelFactory)
    val state by gameViewModel.uiState.collectAsStateWithLifecycle()
    var showPause by remember { mutableStateOf(false) }
    var showRules by remember { mutableStateOf(false) }

    LaunchedEffect(session) {
        gameViewModel.enterRoom(session)
    }

    LaunchedEffect(Unit) {
        gameViewModel.events.collect { result ->
            onGameOver(result)
        }
    }

    DisposableEffect(Unit) {
        onDispose { gameViewModel.pause() }
    }

    GameContent(
        state = state,
        onLanternTap = { index -> gameViewModel.onLanternTap(index) },
        onReplay = { gameViewModel.onReplaySequence() },
        onPause = {
            gameViewModel.pause()
            showPause = true
        },
        onLeave = onLeave
    )

    if (showPause) {
        PauseDialog(
            roomNumber = state.roomIndex + 1,
            score = state.score,
            onResume = {
                showPause = false
                gameViewModel.resume()
            },
            onRules = {
                showPause = false
                showRules = true
            },
            onMenu = onLeave
        )
    }

    if (showRules) {
        RulesDialog(
            onDismiss = {
                showRules = false
                gameViewModel.resume()
            }
        )
    }
}

@Composable
private fun GameContent(
    state: GameUiState,
    onLanternTap: (Int) -> Unit,
    onReplay: () -> Unit,
    onPause: () -> Unit,
    onLeave: () -> Unit
) {
    val darkness by animateFloatAsState(
        targetValue = if (state.phase == GamePhase.Over) 0.86f else 0f,
        animationSpec = tween(
            durationMillis = GameConfig.WRONG_LANTERN_DARK_MS.toInt(),
            easing = LinearEasing
        ),
        label = "hallDarkens"
    )

    ScreenBackground(overlay = GameOverlay) {
        RoomEffectLayer(
            roomIndex = state.roomIndex,
            seed = state.seed,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            GameHeader(
                state = state,
                onPause = onPause,
                onLeave = onLeave
            )

            Spacer(modifier = Modifier.height(10.dp))

            JesterPlate(
                state = state,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            LanternHall(
                state = state,
                onLanternTap = onLanternTap,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )

            GameControls(
                state = state,
                onReplay = onReplay
            )
        }

        if (darkness > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BgDeep.copy(alpha = darkness))
            )
        }
    }
}

@Composable
private fun GameHeader(
    state: GameUiState,
    onPause: () -> Unit,
    onLeave: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xA60B0B0F),
        shadowElevation = 6.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                HeaderIcon(
                    iconRes = R.drawable.icon_home,
                    description = stringResource(R.string.cd_leave),
                    onClick = onLeave
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(
                            R.string.game_room_label,
                            state.roomIndex + 1,
                            GameConfig.ROOM_COUNT
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = TextMuted
                    )
                    if (state.roomNameRes != 0) {
                        Text(
                            text = stringResource(state.roomNameRes),
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldLit,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                HeaderIcon(
                    iconRes = R.drawable.icon_pause,
                    description = stringResource(R.string.cd_pause),
                    onClick = onPause
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(GoldFaint)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.game_score, state.score),
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    style = MaterialTheme.typography.bodyLarge,
                    fontSize = 16.sp,
                    color = GoldLit
                )
                Text(
                    text = stringResource(R.string.game_multiplier, state.multiplierText),
                    style = MaterialTheme.typography.bodyLarge,
                    fontSize = 16.sp,
                    color = Ember
                )
            }
        }
    }
}

@Composable
private fun HeaderIcon(
    iconRes: Int,
    description: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = description,
            modifier = Modifier.size(28.dp),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
private fun GameControls(
    state: GameUiState,
    onReplay: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        color = Color(0xF21C1C24),
        border = BorderStroke(1.dp, GoldFaint),
        shadowElevation = 18.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SequencePips(
                total = state.sequenceLength,
                done = state.step
            )
            Text(
                text = stringResource(R.string.game_hint),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 11.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            TempoMeter(
                beatMs = state.beatMs,
                driftTick = state.driftTick,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FavourMeter(
                    favour = state.favour,
                    encoreReady = state.encoreReady
                )
                CandleRow(candles = state.candles)
            }
            SecondaryButton(
                text = stringResource(R.string.cta_go),
                onClick = onReplay,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.phase == GamePhase.Recall && !state.paused,
                height = 50.dp,
                disabledState = stringResource(R.string.state_disabled)
            )
        }
    }
}
