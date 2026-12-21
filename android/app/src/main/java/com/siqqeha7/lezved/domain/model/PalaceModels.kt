package com.siqqeha7.lezved.domain.model

data class Room(
    val index: Int,
    val nameRes: Int,
    val effectRes: Int,
    val lanternCount: Int,
    val beatMs: Long
)

enum class GamePhase { Demo, Recall, Over }

enum class TapVerdict { Perfect, Good, Miss, Wrong }

enum class RoundEnding { WrongLantern, CandlesSpent, PalaceCleared }

data class Progress(
    val bestScore: Int = 0,
    val bestChain: Int = 0,
    val lanternsLit: Int = 0,
    val unlockedRooms: Int = 1
)

data class GameSettings(
    val tempoAssist: Boolean = false,
    val beatRing: Boolean = true
)

data class RoundResult(
    val score: Int = 0,
    val bestChain: Int = 0,
    val lanternsLit: Int = 0,
    val roomIndex: Int = 0,
    val sequenceReached: Int = 0,
    val ending: RoundEnding = RoundEnding.WrongLantern,
    val newBest: Boolean = false,
    val unlockedRoomIndex: Int = -1
)

data class ScoreOutcome(
    val points: Int,
    val favour: Int,
    val chainKept: Boolean
)
