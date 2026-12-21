package com.siqqeha7.lezved.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.siqqeha7.lezved.core.config.GameConfig
import com.siqqeha7.lezved.data.sample.SampleData
import com.siqqeha7.lezved.domain.model.GamePhase
import com.siqqeha7.lezved.domain.model.RoundEnding
import com.siqqeha7.lezved.domain.model.RoundResult
import com.siqqeha7.lezved.domain.model.TapVerdict
import com.siqqeha7.lezved.domain.repository.ProgressRepository
import com.siqqeha7.lezved.domain.repository.SettingsRepository
import com.siqqeha7.lezved.domain.usecase.ApplyDriftUseCase
import com.siqqeha7.lezved.domain.usecase.GenerateSequenceUseCase
import com.siqqeha7.lezved.domain.usecase.JudgeTapUseCase
import com.siqqeha7.lezved.domain.usecase.ScoreTapUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.random.Random

class GameViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val generateSequence: GenerateSequenceUseCase,
    private val judgeTap: JudgeTapUseCase,
    private val applyDrift: ApplyDriftUseCase,
    private val scoreTap: ScoreTapUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val roundEvents = Channel<RoundResult>(Channel.BUFFERED)
    val events: Flow<RoundResult> = roundEvents.receiveAsFlow()

    private var demoJob: Job? = null
    private var idleJob: Job? = null
    private var endJob: Job? = null

    private var session = -1
    private var random: Random = Random(0)
    private var sequence: List<Int> = emptyList()
    private var anchorMs = 0L
    private var lanternsLit = 0
    private var bestChainInRound = 0
    private var sequencesCleared = 0
    private var unlockedRoomIndex = -1
    private var sequencePerfect = true
    private var finished = false

    fun enterRoom(newSession: Int) {
        if (session == newSession) return
        session = newSession
        startRound()
    }

    fun onLanternTap(index: Int) {
        val state = _uiState.value
        if (finished || state.paused || state.phase != GamePhase.Recall) return
        val expected = sequence.getOrNull(state.step) ?: return
        armIdleWatch()
        if (index != expected) {
            registerWrongLantern(index)
            return
        }
        val elapsed = nowMs() - anchorMs
        val offset = judgeTap.offsetToNearestBeat(elapsed, state.beatMs)
        val verdict = judgeTap(offset, settingsRepository.settings.value.tempoAssist)
        registerCorrectLantern(index, verdict)
    }

    fun onReplaySequence() {
        val state = _uiState.value
        if (finished || state.paused || state.phase != GamePhase.Recall) return
        _uiState.update { it.copy(chain = 0, step = 0, litLanterns = emptySet()) }
        playDemo(flourish = false)
    }

    fun pause() {
        demoJob?.cancel()
        idleJob?.cancel()
        endJob?.cancel()
        _uiState.update { it.copy(paused = true, demoLantern = -1) }
    }

    fun resume() {
        if (finished) return
        if (!_uiState.value.paused) return
        _uiState.update { it.copy(paused = false, step = 0, litLanterns = emptySet()) }
        armIdleWatch()
        playDemo(flourish = false)
    }

    override fun onCleared() {
        demoJob?.cancel()
        idleJob?.cancel()
        endJob?.cancel()
        super.onCleared()
    }

    private fun startRound() {
        demoJob?.cancel()
        idleJob?.cancel()
        endJob?.cancel()
        var pending = roundEvents.tryReceive()
        while (pending.isSuccess) {
            pending = roundEvents.tryReceive()
        }
        finished = false
        lanternsLit = 0
        bestChainInRound = 0
        sequencesCleared = 0
        unlockedRoomIndex = -1
        sequencePerfect = true

        val progress = progressRepository.progress.value
        val roomIndex = (progress.unlockedRooms - 1).coerceIn(0, GameConfig.ROOM_COUNT - 1)
        val room = SampleData.room(roomIndex)
        val seed = roomIndex * GameConfig.SEED_ROOM_PRIME xor (session + 1) * GameConfig.SEED_ATTEMPT_PRIME
        random = Random(seed)

        _uiState.value = GameUiState(
            roomIndex = roomIndex,
            roomNameRes = room.nameRes,
            lanternCount = room.lanternCount,
            sequenceLength = GameConfig.START_SEQUENCE_LENGTH,
            beatMs = room.beatMs,
            beatRingVisible = settingsRepository.settings.value.beatRing,
            seed = seed
        )
        buildSequence()
        armIdleWatch()
        playDemo(flourish = false)
    }

    private fun buildSequence() {
        val state = _uiState.value
        sequence = generateSequence(random, state.lanternCount, state.sequenceLength)
    }

    private fun playDemo(flourish: Boolean) {
        demoJob?.cancel()
        demoJob = viewModelScope.launch {
            if (flourish) {
                val all = (0 until _uiState.value.lanternCount).toSet()
                _uiState.update { it.copy(phase = GamePhase.Demo, litLanterns = all, demoLantern = -1) }
                delay(GameConfig.CLEARED_FLOURISH_MS)
            }
            _uiState.update {
                it.copy(
                    phase = GamePhase.Demo,
                    step = 0,
                    demoLantern = -1,
                    litLanterns = emptySet(),
                    lastVerdict = null,
                    lastVerdictLantern = -1
                )
            }
            val beat = _uiState.value.beatMs
            delay(beat * GameConfig.DEMO_LEAD_BEATS)
            for (lantern in sequence) {
                _uiState.update { it.copy(demoLantern = lantern) }
                delay(GameConfig.DEMO_FLASH_MS)
                _uiState.update { it.copy(demoLantern = -1) }
                val gap = beat - GameConfig.DEMO_FLASH_MS
                if (gap > 0L) delay(gap)
            }
            beginRecall()
        }
    }

    private fun beginRecall() {
        anchorMs = nowMs()
        _uiState.update { it.copy(phase = GamePhase.Recall, step = 0, litLanterns = emptySet()) }
    }

    private fun armIdleWatch() {
        idleJob?.cancel()
        idleJob = viewModelScope.launch {
            while (isActive && !finished) {
                delay(GameConfig.IDLE_CANDLE_MS)
                if (_uiState.value.phase != GamePhase.Recall || _uiState.value.paused) continue
                val remaining = _uiState.value.candles - 1
                _uiState.update { it.copy(candles = remaining, favour = 0, multiplierText = format(0)) }
                if (remaining <= 0) {
                    endRound(RoundEnding.CandlesSpent)
                    return@launch
                }
            }
        }
    }

    private fun registerWrongLantern(index: Int) {
        demoJob?.cancel()
        idleJob?.cancel()
        _uiState.update {
            it.copy(
                lastVerdict = TapVerdict.Wrong,
                lastVerdictLantern = index,
                verdictTick = it.verdictTick + 1,
                litLanterns = emptySet()
            )
        }
        endRound(RoundEnding.WrongLantern)
    }

    private fun registerCorrectLantern(index: Int, verdict: TapVerdict) {
        val state = _uiState.value
        val outcome = scoreTap(verdict, state.favour)
        val candles = if (verdict == TapVerdict.Miss) state.candles - 1 else state.candles
        val driftedBeat = applyDrift(state.beatMs, verdict, random)
        if (driftedBeat != state.beatMs) anchorMs = nowMs()
        if (verdict != TapVerdict.Perfect) sequencePerfect = false
        lanternsLit += 1

        _uiState.update {
            it.copy(
                step = it.step + 1,
                litLanterns = it.litLanterns + index,
                lastVerdict = verdict,
                lastVerdictLantern = index,
                verdictTick = it.verdictTick + 1,
                score = it.score + outcome.points,
                favour = outcome.favour,
                multiplierText = format(outcome.favour),
                candles = candles,
                beatMs = driftedBeat,
                driftTick = if (driftedBeat != it.beatMs) it.driftTick + 1 else it.driftTick,
                encoreReady = outcome.favour >= GameConfig.FAVOUR_MAX
            )
        }

        if (candles <= 0) {
            endRound(RoundEnding.CandlesSpent)
            return
        }
        if (_uiState.value.step >= sequence.size) onSequenceCleared()
    }

    private fun onSequenceCleared() {
        sequencesCleared += 1
        val state = _uiState.value
        var score = state.score
        var candles = state.candles
        var favour = state.favour
        var chain = state.chain

        if (sequencePerfect) {
            chain += 1
            if (chain > bestChainInRound) bestChainInRound = chain
            if (state.encoreReady) {
                score += GameConfig.ENCORE_SCORE
                candles = minOf(GameConfig.CANDLES_MAX, candles + 1)
                favour = 0
            }
        } else {
            chain = 0
        }

        var roomIndex = state.roomIndex
        var lanternCount = state.lanternCount
        var roomNameRes = state.roomNameRes
        var beatMs = state.beatMs
        var unlockTick = state.unlockTick
        var cleared = false

        if (chain >= GameConfig.CHAIN_TO_UNLOCK) {
            chain = 0
            if (roomIndex + 1 < GameConfig.ROOM_COUNT) {
                roomIndex += 1
                unlockedRoomIndex = roomIndex
                progressRepository.unlockRoom(roomIndex)
                val room = SampleData.room(roomIndex)
                lanternCount = room.lanternCount
                roomNameRes = room.nameRes
                beatMs = room.beatMs
                unlockTick += 1
            } else {
                cleared = true
            }
        }

        val nextLength = minOf(
            lanternCount + GameConfig.SEQUENCE_BONUS_CAP,
            state.sequenceLength + 1
        )

        _uiState.update {
            it.copy(
                roomIndex = roomIndex,
                roomNameRes = roomNameRes,
                lanternCount = lanternCount,
                beatMs = beatMs,
                sequenceLength = nextLength,
                score = score,
                candles = candles,
                favour = favour,
                multiplierText = format(favour),
                encoreReady = favour >= GameConfig.FAVOUR_MAX,
                chain = chain,
                unlockTick = unlockTick
            )
        }

        if (cleared) {
            endRound(RoundEnding.PalaceCleared)
            return
        }
        sequencePerfect = true
        buildSequence()
        playDemo(flourish = true)
    }

    private fun endRound(ending: RoundEnding) {
        if (finished) return
        finished = true
        demoJob?.cancel()
        idleJob?.cancel()
        val state = _uiState.value
        _uiState.update {
            it.copy(
                phase = GamePhase.Over,
                litLanterns = emptySet(),
                demoLantern = -1,
                encoreReady = false
            )
        }
        val best = progressRepository.progress.value.bestScore
        val newBest = state.score > best
        progressRepository.recordRound(state.score, bestChainInRound, lanternsLit)
        val result = RoundResult(
            score = state.score,
            bestChain = bestChainInRound,
            lanternsLit = lanternsLit,
            roomIndex = state.roomIndex,
            sequenceReached = sequencesCleared + 1,
            ending = ending,
            newBest = newBest,
            unlockedRoomIndex = unlockedRoomIndex
        )
        endJob = viewModelScope.launch {
            delay(GameConfig.WRONG_LANTERN_DARK_MS)
            roundEvents.send(result)
        }
    }

    private fun format(favour: Int): String =
        String.format(Locale.US, "%.2f", scoreTap.multiplier(favour))

    private fun nowMs(): Long = System.nanoTime() / 1_000_000L
}
