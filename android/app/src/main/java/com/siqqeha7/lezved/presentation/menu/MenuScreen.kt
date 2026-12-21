package com.siqqeha7.lezved.presentation.menu

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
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
import com.siqqeha7.lezved.core.theme.Crimson
import com.siqqeha7.lezved.core.theme.Ember
import com.siqqeha7.lezved.core.theme.Gold
import com.siqqeha7.lezved.core.theme.GoldHairline
import com.siqqeha7.lezved.core.theme.GoldLit
import com.siqqeha7.lezved.core.theme.TextMuted
import com.siqqeha7.lezved.core.theme.TextSecondary
import com.siqqeha7.lezved.core.ui.OptionChip
import com.siqqeha7.lezved.core.ui.PrimaryButton
import com.siqqeha7.lezved.core.ui.ScreenBackground
import com.siqqeha7.lezved.core.ui.SecondaryButton
import com.siqqeha7.lezved.core.ui.StatCard
import com.siqqeha7.lezved.presentation.dialog.RulesDialog

private val MenuOverlay = listOf(
    Color(0x330B0B0F),
    Color(0x800B0B0F),
    Color(0xF0141418)
)

@Composable
fun MenuScreen(
    onPlay: () -> Unit,
    onRooms: () -> Unit
) {
    val menuViewModel: MenuViewModel = viewModel(factory = AppViewModelFactory)
    val state by menuViewModel.uiState.collectAsStateWithLifecycle()
    var showRules by remember { mutableStateOf(false) }

    MenuContent(
        state = state,
        onPlay = onPlay,
        onRooms = onRooms,
        onRules = { showRules = true },
        onToggleTempo = { menuViewModel.toggleTempoAssist() },
        onToggleBeatRing = { menuViewModel.toggleBeatRing() }
    )

    if (showRules) {
        RulesDialog(onDismiss = { showRules = false })
    }
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    onPlay: () -> Unit,
    onRooms: () -> Unit,
    onRules: () -> Unit,
    onToggleTempo: () -> Unit,
    onToggleBeatRing: () -> Unit
) {
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        appeared = true
    }
    val reveal by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.75f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "menuReveal"
    )

    ScreenBackground(overlay = MenuOverlay) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 22.dp, top = 18.dp)
                        .size(58.dp),
                    contentScale = ContentScale.Fit
                )
                Image(
                    painter = painterResource(R.drawable.sprite_3),
                    contentDescription = stringResource(R.string.cd_crest),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 22.dp, top = 22.dp)
                        .size(50.dp)
                        .graphicsLayer { alpha = 0.35f + 0.65f * reveal },
                    contentScale = ContentScale.Fit
                )
                Image(
                    painter = painterResource(R.drawable.sprite_1),
                    contentDescription = stringResource(R.string.cd_jester),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 20.dp, bottom = 6.dp)
                        .size(200.dp)
                        .graphicsLayer {
                            alpha = reveal
                            translationY = (1f - reveal) * 36f
                        },
                    contentScale = ContentScale.Fit
                )
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = reveal
                        translationY = (1f - reveal) * 48f
                    },
                shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
                color = Color(0xE61C1C24),
                border = BorderStroke(1.dp, GoldHairline),
                shadowElevation = 20.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .width(46.dp)
                            .height(4.dp)
                            .background(
                                brush = Brush.horizontalGradient(listOf(Gold, GoldLit, Gold)),
                                shape = RoundedCornerShape(2.dp)
                            )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stringResource(R.string.menu_title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.6.sp,
                        color = GoldLit,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = stringResource(R.string.menu_tagline),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 11.sp,
                        letterSpacing = 1.2.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (state.visibleStats >= 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (state.bestScore > 0) {
                                StatCard(
                                    label = stringResource(R.string.stat_best),
                                    value = state.bestScore.toString(),
                                    accent = Gold,
                                    modifier = Modifier.weight(1f),
                                    highlighted = true
                                )
                            }
                            if (state.bestChain > 0) {
                                StatCard(
                                    label = stringResource(R.string.stat_chain),
                                    value = state.bestChain.toString(),
                                    accent = Ember,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (state.unlockedRooms > 1) {
                                StatCard(
                                    label = stringResource(R.string.stat_halls),
                                    value = stringResource(
                                        R.string.halls_value,
                                        state.unlockedRooms,
                                        state.roomCount
                                    ),
                                    accent = Crimson,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.menu_empty_hint),
                            style = MaterialTheme.typography.bodyLarge,
                            fontSize = 14.sp,
                            color = TextMuted,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OptionChip(
                            label = stringResource(R.string.chip_tempo),
                            checked = state.tempoAssist,
                            stateLabel = stringResource(
                                if (state.tempoAssist) R.string.state_on else R.string.state_off
                            ),
                            onToggle = onToggleTempo,
                            modifier = Modifier.weight(1f)
                        )
                        OptionChip(
                            label = stringResource(R.string.chip_beat),
                            checked = state.beatRing,
                            stateLabel = stringResource(
                                if (state.beatRing) R.string.state_on else R.string.state_off
                            ),
                            onToggle = onToggleBeatRing,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    PrimaryButton(
                        text = stringResource(R.string.cta_play),
                        onClick = onPlay,
                        modifier = Modifier.fillMaxWidth(),
                        iconRes = R.drawable.ic_play
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SecondaryButton(
                            text = stringResource(R.string.cta_rooms),
                            onClick = onRooms,
                            modifier = Modifier.weight(1f)
                        )
                        SecondaryButton(
                            text = stringResource(R.string.cta_rules),
                            onClick = onRules,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}
