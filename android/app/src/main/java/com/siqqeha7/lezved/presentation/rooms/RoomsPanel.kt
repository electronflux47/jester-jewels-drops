package com.siqqeha7.lezved.presentation.rooms

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.siqqeha7.lezved.R
import com.siqqeha7.lezved.core.di.AppViewModelFactory
import com.siqqeha7.lezved.core.theme.Ember
import com.siqqeha7.lezved.core.theme.GoldHairline
import com.siqqeha7.lezved.core.theme.GoldLit
import com.siqqeha7.lezved.core.theme.GoldWhisper
import com.siqqeha7.lezved.core.theme.TextMuted
import com.siqqeha7.lezved.core.theme.TextSecondary
import com.siqqeha7.lezved.core.ui.ScreenBackground
import com.siqqeha7.lezved.core.ui.SecondaryButton
import com.siqqeha7.lezved.domain.model.Room

private val RoomsOverlay = listOf(
    Color(0xE60B0B0F),
    Color(0xCC141418),
    Color(0xF21E1A14)
)

@Composable
fun RoomsPanel(onMenu: () -> Unit) {
    val roomsViewModel: RoomsViewModel = viewModel(factory = AppViewModelFactory)
    val state by roomsViewModel.uiState.collectAsStateWithLifecycle()

    RoomsContent(state = state, onMenu = onMenu)
}

@Composable
private fun RoomsContent(state: RoomsUiState, onMenu: () -> Unit) {
    ScreenBackground(overlay = RoomsOverlay) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SecondaryButton(
                    text = stringResource(R.string.cta_menu),
                    onClick = onMenu,
                    modifier = Modifier.width(120.dp)
                )
                Text(
                    text = stringResource(R.string.rooms_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = GoldLit
                )
                Text(
                    text = stringResource(
                        R.string.rooms_progress,
                        state.unlockedRooms,
                        state.rooms.size
                    ),
                    modifier = Modifier.width(120.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    textAlign = androidx.compose.ui.text.style.TextAlign.End
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                state.rooms.forEach { room ->
                    RoomPlate(
                        room = room,
                        unlocked = room.index < state.unlockedRooms,
                        isNext = room.index == state.unlockedRooms,
                        isCurrent = room.index == state.unlockedRooms - 1,
                        chainToUnlock = state.chainToUnlock,
                        previousRoom = if (room.index > 0) state.rooms[room.index - 1] else room,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun RoomPlate(
    room: Room,
    unlocked: Boolean,
    isNext: Boolean,
    isCurrent: Boolean,
    chainToUnlock: Int,
    previousRoom: Room,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = if (unlocked) Color(0xE61E1A14) else Color(0xCC141418),
        border = BorderStroke(
            if (unlocked) 1.5.dp else 1.dp,
            if (unlocked) GoldHairline else GoldWhisper
        ),
        shadowElevation = if (unlocked) 10.dp else 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isCurrent) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .fillMaxHeight(0.6f)
                        .background(Ember, RoundedCornerShape(2.dp))
                )
            }
            Image(
                painter = painterResource(R.drawable.sprite_5),
                contentDescription = stringResource(R.string.cd_door),
                modifier = Modifier
                    .padding(start = if (isCurrent) 10.dp else 0.dp)
                    .size(if (unlocked) 46.dp else 32.dp),
                contentScale = ContentScale.Fit,
                colorFilter = if (unlocked) null else ColorFilter.tint(TextMuted)
            )
            Column(modifier = Modifier.padding(start = 14.dp)) {
                Text(
                    text = stringResource(room.nameRes),
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (unlocked) GoldLit else TextMuted
                )
                Text(
                    text = stringResource(
                        R.string.room_meta,
                        room.lanternCount,
                        room.beatMs.toInt()
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = TextSecondary
                )
                Text(
                    text = when {
                        unlocked -> stringResource(room.effectRes)
                        isNext -> stringResource(
                            R.string.room_unlock_hint,
                            chainToUnlock,
                            stringResource(previousRoom.nameRes)
                        )
                        else -> stringResource(R.string.room_sealed)
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    fontSize = 13.sp,
                    color = if (unlocked) TextSecondary else TextMuted
                )
                if (isCurrent) {
                    Text(
                        text = stringResource(R.string.room_current),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = Ember
                    )
                }
            }
        }
    }
}
