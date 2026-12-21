package com.siqqeha7.lezved.core.config

object GameConfig {
    const val LOADER_DURATION_MS = 8000L

    const val ROOM_COUNT = 5
    const val BASE_BEAT_MS = 600L
    const val ROOM_BEAT_STEP_MS = 40L
    const val MIN_BEAT_MS = 380L
    const val MAX_BEAT_MS = 780L
    const val DRIFT_STEP_MS = 35L

    const val PERFECT_WINDOW_MS = 90L
    const val GOOD_WINDOW_MS = 180L
    const val ASSIST_PERFECT_WINDOW_MS = 130L
    const val ASSIST_GOOD_WINDOW_MS = 240L

    const val DEMO_LEAD_BEATS = 2
    const val DEMO_FLASH_MS = 320L
    const val WRONG_LANTERN_DARK_MS = 900L
    const val CLEARED_FLOURISH_MS = 700L

    const val START_SEQUENCE_LENGTH = 3
    const val SEQUENCE_BONUS_CAP = 3
    const val SEQUENCE_REGEN_ATTEMPTS = 20

    const val CANDLES_MAX = 3
    const val FAVOUR_MAX = 8
    const val CHAIN_TO_UNLOCK = 3

    const val PERFECT_SCORE = 100
    const val GOOD_SCORE = 40
    const val ENCORE_SCORE = 500

    const val SEED_ROOM_PRIME = 7919L
    const val SEED_ATTEMPT_PRIME = 104729L

    const val IDLE_CANDLE_MS = 14000L
}
