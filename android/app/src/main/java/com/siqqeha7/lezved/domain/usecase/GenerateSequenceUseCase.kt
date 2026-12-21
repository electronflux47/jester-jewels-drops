package com.siqqeha7.lezved.domain.usecase

import com.siqqeha7.lezved.core.config.GameConfig
import kotlin.random.Random

class GenerateSequenceUseCase {

    operator fun invoke(random: Random, lanternCount: Int, length: Int): List<Int> {
        if (lanternCount <= 0 || length <= 0) return emptyList()
        var attempt = 0
        while (attempt < GameConfig.SEQUENCE_REGEN_ATTEMPTS) {
            val candidate = List(length) { random.nextInt(lanternCount) }
            if (isReadable(candidate, lanternCount)) return candidate
            attempt += 1
        }
        return fallback(lanternCount, length)
    }

    fun isReadable(sequence: List<Int>, lanternCount: Int): Boolean {
        if (sequence.any { it < 0 || it >= lanternCount }) return false
        var run = 1
        for (i in 1 until sequence.size) {
            run = if (sequence[i] == sequence[i - 1]) run + 1 else 1
            if (run >= 3) return false
        }
        return true
    }

    fun fallback(lanternCount: Int, length: Int): List<Int> =
        List(length) { it % lanternCount }
}
