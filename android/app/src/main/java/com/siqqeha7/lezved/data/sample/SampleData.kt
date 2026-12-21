package com.siqqeha7.lezved.data.sample

import com.siqqeha7.lezved.R
import com.siqqeha7.lezved.core.config.GameConfig
import com.siqqeha7.lezved.domain.model.Room

object SampleData {

    val rooms: List<Room> = listOf(
        Room(0, R.string.room_1_name, R.string.room_1_effect, 4, GameConfig.BASE_BEAT_MS),
        Room(1, R.string.room_2_name, R.string.room_2_effect, 5, GameConfig.BASE_BEAT_MS - GameConfig.ROOM_BEAT_STEP_MS),
        Room(2, R.string.room_3_name, R.string.room_3_effect, 6, GameConfig.BASE_BEAT_MS - GameConfig.ROOM_BEAT_STEP_MS * 2),
        Room(3, R.string.room_4_name, R.string.room_4_effect, 7, GameConfig.BASE_BEAT_MS - GameConfig.ROOM_BEAT_STEP_MS * 3),
        Room(4, R.string.room_5_name, R.string.room_5_effect, 8, GameConfig.BASE_BEAT_MS - GameConfig.ROOM_BEAT_STEP_MS * 4)
    )

    fun room(index: Int): Room = rooms[index.coerceIn(0, rooms.size - 1)]
}
