package com.siqqeha7.lezved.domain.usecase

import com.siqqeha7.lezved.core.config.GameConfig
import com.siqqeha7.lezved.domain.model.ScoreOutcome
import com.siqqeha7.lezved.domain.model.TapVerdict
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

class JudgeTapUseCase {

    operator fun invoke(offsetMs: Long, assist: Boolean): TapVerdict {
        val perfect = if (assist) GameConfig.ASSIST_PERFECT_WINDOW_MS else GameConfig.PERFECT_WINDOW_MS
        val good = if (assist) GameConfig.ASSIST_GOOD_WINDOW_MS else GameConfig.GOOD_WINDOW_MS
        val offset = if (offsetMs < 0L) -offsetMs else offsetMs
        return when {
            offset <= perfect -> TapVerdict.Perfect
            offset <= good -> TapVerdict.Good
            else -> TapVerdict.Miss
        }
    }

    fun offsetToNearestBeat(elapsedMs: Long, beatMs: Long): Long {
        if (beatMs <= 0L) return 0L
        val within = elapsedMs % beatMs
        return if (within <= beatMs - within) within else within - beatMs
    }
}

class ApplyDriftUseCase {

    operator fun invoke(beatMs: Long, verdict: TapVerdict, random: Random): Long {
        if (verdict != TapVerdict.Good && verdict != TapVerdict.Miss) return beatMs
        val direction = if (random.nextBoolean()) 1L else -1L
        val shifted = beatMs + direction * GameConfig.DRIFT_STEP_MS
        return max(GameConfig.MIN_BEAT_MS, min(GameConfig.MAX_BEAT_MS, shifted))
    }
}

class ScoreTapUseCase {

    operator fun invoke(verdict: TapVerdict, favour: Int): ScoreOutcome = when (verdict) {
        TapVerdict.Perfect -> ScoreOutcome(
            points = (GameConfig.PERFECT_SCORE * multiplier(favour)).toInt(),
            favour = min(GameConfig.FAVOUR_MAX, favour + 1),
            chainKept = true
        )
        TapVerdict.Good -> ScoreOutcome(GameConfig.GOOD_SCORE, favour, false)
        else -> ScoreOutcome(0, 0, false)
    }

    fun multiplier(favour: Int): Float = 1f + favour / 4f
}
