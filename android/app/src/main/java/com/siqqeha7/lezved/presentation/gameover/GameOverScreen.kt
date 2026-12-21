package com.siqqeha7.lezved.presentation.gameover

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.siqqeha7.lezved.core.theme.Crimson
import com.siqqeha7.lezved.core.theme.Ember
import com.siqqeha7.lezved.core.theme.EmberWash
import com.siqqeha7.lezved.core.theme.Gold
import com.siqqeha7.lezved.core.theme.GoldHairline
import com.siqqeha7.lezved.core.theme.GoldLit
import com.siqqeha7.lezved.core.theme.TextMuted
import com.siqqeha7.lezved.core.theme.TextSecondary
import com.siqqeha7.lezved.core.ui.PrimaryButton
import com.siqqeha7.lezved.core.ui.ScreenBackground
import com.siqqeha7.lezved.core.ui.SecondaryButton
import com.siqqeha7.lezved.core.ui.StatCard
import com.siqqeha7.lezved.data.sample.SampleData
import com.siqqeha7.lezved.domain.model.RoundEnding
import com.siqqeha7.lezved.domain.model.RoundResult

private val GameOverOverlay = listOf(
    Color(0xF20B0B0F),
    Color(0xE61E1A14),
    Color(0xF20B0B0F)
)

@Composable
fun GameOverScreen(
    result: RoundResult,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit,
    onRooms: () -> Unit
) {
    val gameOverViewModel: GameOverViewModel = viewModel(factory = AppViewModelFactory)
    val state by gameOverViewModel.uiState.collectAsStateWithLifecycle()

    GameOverContent(
        result = result,
        state = state,
        onPlayAgain = onPlayAgain,
        onMenu = onMenu,
        onRooms = onRooms
    )
}

@Composable
private fun GameOverContent(
    result: RoundResult,
    state: GameOverUiState,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit,
    onRooms: () -> Unit
) {
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        appeared = true
    }
    val reveal by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.62f,
            stiffness = Spring.StiffnessLow
        ),
        label = "overReveal"
    )

    val titleRes = when (result.ending) {
        RoundEnding.WrongLantern -> R.string.over_title_wrong
        RoundEnding.CandlesSpent -> R.string.over_title_candles
        RoundEnding.PalaceCleared -> R.string.over_title_palace
    }
    val subRes = when (result.ending) {
        RoundEnding.WrongLantern -> R.string.over_sub_wrong
        RoundEnding.CandlesSpent -> R.string.over_sub_candles
        RoundEnding.PalaceCleared -> R.string.over_sub_palace
    }

    ScreenBackground(overlay = GameOverOverlay) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.sprite_3),
                contentDescription = stringResource(R.string.cd_crest),
                modifier = Modifier
                    .size(118.dp)
                    .graphicsLayer {
                        scaleX = 0.7f + 0.3f * reveal
                        scaleY = 0.7f + 0.3f * reveal
                        alpha = reveal
                    },
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.displaySmall,
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.8.sp,
                color = GoldLit,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(subRes, result.roomIndex + 1, result.sequenceReached),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 11.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            ResultStats(result = result, state = state)

            if (result.unlockedRoomIndex >= 0) {
                Spacer(modifier = Modifier.height(16.dp))
                UnlockBanner(roomIndex = result.unlockedRoomIndex, reveal = reveal)
            }

            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = stringResource(R.string.cta_again),
                onClick = onPlayAgain,
                modifier = Modifier.fillMaxWidth(),
                iconRes = R.drawable.ic_refresh
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.cta_menu),
                    onClick = onMenu,
                    modifier = Modifier.weight(1f),
                    iconRes = R.drawable.icon_home
                )
                SecondaryButton(
                    text = stringResource(R.string.cta_rooms),
                    onClick = onRooms,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ResultStats(result: RoundResult, state: GameOverUiState) {
    val topRow = result.score > 0 && result.bestChain > 0
    val bottomRow = result.lanternsLit > 0 && state.bestScore > 0

    if (!topRow && !bottomRow) {
        Text(
            text = stringResource(R.string.menu_empty_hint),
            style = MaterialTheme.typography.bodyLarge,
            fontSize = 14.sp,
            color = TextMuted,
            textAlign = TextAlign.Center
        )
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (topRow) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    label = stringResource(R.string.stat_score),
                    value = result.score.toString(),
                    accent = Gold,
                    modifier = Modifier.weight(1f),
                    highlighted = result.newBest
                )
                StatCard(
                    label = stringResource(R.string.stat_best_chain),
                    value = result.bestChain.toString(),
                    accent = Ember,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (bottomRow) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    label = stringResource(R.string.stat_lanterns),
                    value = result.lanternsLit.toString(),
                    accent = Crimson,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = stringResource(R.string.stat_best),
                    value = state.bestScore.toString(),
                    accent = GoldLit,
                    modifier = Modifier.weight(1f),
                    highlighted = result.newBest
                )
            }
        }
        if (result.newBest) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = EmberWash,
                border = BorderStroke(1.dp, Ember)
            ) {
                Text(
                    text = stringResource(R.string.badge_new_best),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = Ember
                )
            }
        }
    }
}

@Composable
private fun UnlockBanner(roomIndex: Int, reveal: Float) {
    val room = SampleData.room(roomIndex)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = reveal
                translationY = (1f - reveal) * 24f
            },
        shape = RoundedCornerShape(18.dp),
        color = Color(0xE61E1A14),
        border = BorderStroke(1.dp, GoldHairline),
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.sprite_5),
                contentDescription = stringResource(R.string.cd_door),
                modifier = Modifier.size(44.dp),
                contentScale = ContentScale.Fit
            )
            Box(modifier = Modifier.size(width = 12.dp, height = 1.dp))
            Column {
                Text(
                    text = stringResource(R.string.over_unlock, stringResource(room.nameRes)),
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldLit
                )
                Text(
                    text = stringResource(room.effectRes),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = TextSecondary
                )
            }
        }
    }
}
